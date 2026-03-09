package com.demo.modules.hotelservice.mq;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.demo.modules.commonapi.client.RoomClient;
import com.demo.modules.commoncore.domain.Result;
import com.demo.modules.hotelservice.config.RabbitMqConfig;
import com.demo.modules.hotelservice.domain.entity.Hotel;
import com.demo.modules.hotelservice.domain.esDoc.HotelDoc;
import com.demo.modules.hotelservice.servicie.HotelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class HotelMqListener {
    private final HotelService hotelService;

    private final ElasticsearchClient client;

    private final RoomClient roomClient;

    /**
     * 监听酒店新增或修改消息
     */
    @RabbitListener(queues = RabbitMqConfig.HOTEL_SYNC_QUEUE)
    public void listenHotelSync(Long hotelId) {
        log.info("接收到酒店同步消息，ID: {}", hotelId);
        try {
            // 1. 获取最新最低价格
            Result result = roomClient.getMinPriceByHotelIds(Collections.singletonList(hotelId));
            double minPrice = 0.0;

            if (result != null && result.getData() != null) {
                Map<?, ?> dataMap = (Map<?, ?>) result.getData();
                for (Map.Entry<?, ?> entry : dataMap.entrySet()) {
                    if (entry.getKey().toString().equals(hotelId.toString())) {
                        minPrice = Double.parseDouble(entry.getValue().toString());
                        break;
                    }
                }
            }
            log.info("从 room-service 获取到的酒店 {} 最新最低价为: {}", hotelId, minPrice);

            // 2. 更新数据库
            boolean updateSuccess= hotelService.update(new LambdaUpdateWrapper<Hotel>()
                    .eq(Hotel::getId, hotelId)
                    .set(Hotel::getLowestPrice, minPrice));

            if (!updateSuccess) {
                log.warn("酒店数据库更新未受影响，ID: {}", hotelId);
            }

            // 3. 准备 ES 文档数据
            Hotel hotel = hotelService.getById(hotelId);
            if (hotel == null) return;

            // 强制设置最新的价格，防止 getById 拿到缓存的旧价格
            hotel.setLowestPrice(minPrice);

            HotelDoc doc = new HotelDoc();
            BeanUtil.copyProperties(hotel, doc, CopyOptions.create().ignoreNullValue());

            if (hotel.getLatitude() != null && hotel.getLongitude() != null) {
                doc.setLocation(hotel.getLatitude() + "," + hotel.getLongitude());
            }

            // 4. 写入 ES
            client.index(i -> i
                    .index("hotel_index")
                    .id(doc.getId().toString())
                    .document(doc));

            log.info("酒店 ES 同步成功: {}, 最新价格: {}", hotelId, minPrice);

        } catch (Exception e) { // 改为捕获通用异常
            log.error("酒店 ES 同步失败，ID: {}", hotelId, e);
            // 抛出异常触发 MQ 重试
            throw new RuntimeException("ES同步失败", e);
        }
    }
    /**
     * 监听酒店删除消息
     */
    @RabbitListener(queues = RabbitMqConfig.HOTEL_DELETE_QUEUE)
    public void listenHotelDelete(Long hotelId) throws IOException {
        log.info("接收到酒店删除消息，ID: {}", hotelId);
        client.delete(d -> d.index("hotel_index").id(hotelId.toString()));
    }
}
