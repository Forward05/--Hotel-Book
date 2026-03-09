package com.demo.modules.hotelservice;

import cn.hutool.core.bean.BeanUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import com.demo.modules.commonapi.client.RoomClient;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.hotelservice.domain.dto.HotelUpdateDTO;
import com.demo.modules.hotelservice.domain.dto.SearchDTO;
import com.demo.modules.hotelservice.domain.entity.Hotel;
import com.demo.modules.hotelservice.domain.entity.HotelAddress;
import com.demo.modules.hotelservice.domain.esDoc.HotelDoc;
import com.demo.modules.hotelservice.domain.vo.HotelVO;
import com.demo.modules.hotelservice.mapper.HotelAddressMapper;
import com.demo.modules.hotelservice.servicie.HotelService;
import com.demo.modules.hotelservice.servicie.esService.HotelSearchService;
import com.demo.modules.hotelservice.servicie.esService.IndexManagementService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@SpringBootTest
class HotelServiceApplicationTests {
    @Autowired
    private HotelService hotelService;

    @Autowired
    private ElasticsearchClient client;

    @Autowired
    private HotelSearchService hotelSearchService;

    @Autowired
    private IndexManagementService indexManagementService;

    @Autowired
    private HotelAddressMapper hotelAddressMapper;


    @Autowired
    private RoomClient roomClient;

    @Test
    void testRebuildIndex() {
        try {
            log.info("=== 开始测试索引重建 ===");

            // 1. 检查当前索引状态
            boolean exists = indexManagementService.indexExists();
            log.info("索引存在状态: {}", exists);

            // 3. 重建索引
            boolean success = indexManagementService.rebuildHotelIndex();
            log.info("索引重建结果: {}", success ? "成功" : "失败");

            // 4. 验证重建结果
            if (success) {
                Thread.sleep(3000);  // 等待索引创建完成
                indexManagementService.getIndexInfo();
            }

            log.info("=== 索引重建测试完成 ===");

        } catch (Exception e) {
            log.error("测试失败", e);
        }
    }

    @Test
    public void testBulkImportWithDebug() throws IOException {
        log.info("开始执行全量同步...");

        List<Hotel> list = hotelService.list();
        if (list == null || list.isEmpty()) {
            log.warn("数据库中没有酒店数据，同步终止");
            return;
        }

        log.info("查询到 {} 条酒店数据", list.size());

        BulkRequest.Builder br = new BulkRequest.Builder();
        int successCount = 0;
        int failCount = 0;

        for (Hotel hotel : list) {
            try {
                HotelDoc doc = new HotelDoc();
                BeanUtil.copyProperties(hotel, doc);

                // 调试：打印原始数据
                log.debug("处理酒店 ID: {}, 名称: {}", hotel.getId(), hotel.getName());

                // 拼接地址 - 添加详细日志
                HotelAddress hotelAddress = hotelAddressMapper.selectById(hotel.getAddressId());
                if (hotelAddress == null) {
                    log.warn("酒店 ID: {} 的地址信息不存在，addressId: {}", hotel.getId(), hotel.getAddressId());
                    doc.setAddressName(null);
                } else {
                    String address = hotelAddress.getCity() + "-" +
                            hotelAddress.getDistrict() + "-" +
                            hotelAddress.getDetail();
                    doc.setAddressName(address);
                    log.debug("酒店 ID: {} 的地址: {}", hotel.getId(), address);
                }

                // 处理地理位置
                if (hotel.getLatitude() != null && hotel.getLongitude() != null) {
                    doc.setLocation(hotel.getLatitude() + "," + hotel.getLongitude());
                }

                // 添加到批量请求
                br.operations(op -> op
                        .index(idx -> idx
                                .index("hotel_index")
                                .id(doc.getId().toString())
                                .document(doc)
                        )
                );
                successCount++;

            } catch (Exception e) {
                log.error("处理酒店 ID: {} 失败", hotel.getId(), e);
                failCount++;
            }
        }

        try {
            log.info("开始执行批量导入，成功处理: {} 条，失败: {} 条", successCount, failCount);
            BulkResponse result = client.bulk(br.build());

            if (result.errors()) {
                log.error("批量导入出现错误:");
                result.items().forEach(item -> {
                    if (item.error() != null) {
                        log.error("文档 {} 错误: {}", item.id(), item.error().reason());
                    }
                });
            } else {
                log.info("全量同步成功！总计 {} 条数据", list.size());
            }

            // 等待索引刷新
            Thread.sleep(2000);

            // 验证数据是否写入
            verifyDataInES();

        } catch (Exception e) {
            log.error("全量同步发生异常", e);
        }
    }

    /**
     * 验证数据是否正确写入ES
     */
    private void verifyDataInES() throws IOException {
        log.info("=== 验证ES中的数据 ===");

        // 1. 查询所有数据
        SearchResponse<HotelDoc> response = client.search(s -> s
                        .index("hotel_index")
                        .query(q -> q.matchAll(m -> m))
                        .size(5),  // 只查前5条
                HotelDoc.class
        );

        long total = response.hits().total() != null ?
                response.hits().total().value() : 0;
        log.info("ES中总文档数: {}", total);

        // 2. 检查前几条数据的addressName
        log.info("前 {} 条数据的addressName字段:", Math.min(5, total));
        response.hits().hits().forEach(hit -> {
            HotelDoc doc = hit.source();
            if (doc != null) {
                log.info("ID: {}, 名称: {}, addressName: {}",
                        doc.getId(), doc.getName(), doc.getAddressName());
            }
        });

        // 3. 测试搜索addressName字段
        log.info("=== 测试addressName搜索 ===");

        // 搜索包含"北京"的地址
        SearchResponse<HotelDoc> addressSearch = client.search(s -> s
                        .index("hotel_index")
                        .query(q -> q
                                .match(m -> m
                                        .field("addressName")
                                        .query("北京")
                                )
                        ),
                HotelDoc.class
        );

        long addressResults = addressSearch.hits().total() != null ?
                addressSearch.hits().total().value() : 0;
        log.info("搜索'北京'在addressName字段中找到 {} 条结果", addressResults);
    }

//    @Test
//    void testAddressNameInSearchResults() throws IOException {
//        log.info("=== 测试地址搜索功能 ===");
//
//        // 1. 搜索包含"北京"的酒店
//        SearchDTO dto = new SearchDTO();
//        dto.setKeyword("北京");
//        dto.setPage(1);
//        dto.setSize(10);
//
//        // 2. 执行搜索
//        PageUtils pageUtils = hotelSearchService.searchForConsumer(dto);
//
//        // 3. 检查结果
//        List<?> results = (List<?>) pageUtils.getList();
//        log.info("搜索到 {} 条结果", results.size());
//
//        // 4. 检查每个结果的addressName字段
//        boolean allHaveAddressName = true;
//        for (Object result : results) {
//            if (result instanceof HotelVO) {
//                HotelVO vo = (HotelVO) result;
//                if (vo.getAddressName() == null) {
//                    log.error("❌ 发现addressName为null: ID={}, Name={}",
//                            vo.getId(), vo.getName());
//                    allHaveAddressName = false;
//                } else {
//                    log.info("✅ ID={}, Name={}, Address={}",
//                            vo.getId(), vo.getName(), vo.getAddressName());
//                }
//            }
//        }
//
//        if (allHaveAddressName) {
//            log.info("✅ 所有结果的addressName字段都有值");
//        } else {
//            log.error("❌ 部分结果的addressName字段为null");
//        }
//
//        // 5. 直接检查ES中的数据作为对比
//        verifyDirectESSearch();
//    }

    /**
     * 直接查询ES验证数据
     */
    private void verifyDirectESSearch() throws IOException {
        log.info("\n=== 直接查询ES验证 ===");

        SearchResponse<HotelDoc> response = client.search(s -> s
                        .index("hotel_index")
                        .query(q -> q.match(m -> m.field("addressName").query("北京")))
                        .size(5),
                HotelDoc.class
        );

        long count = response.hits().total() != null ?
                response.hits().total().value() : 0;

        log.info("直接搜索'北京'找到 {} 条结果", count);

        response.hits().hits().forEach(hit -> {
            HotelDoc doc = hit.source();
            if (doc != null) {
                log.info("ES中的原始数据: ID={}, Name={}, Address={}",
                        doc.getId(), doc.getName(), doc.getAddressName());
            }
        });
    }

//    /**
//     * 测试我的service中es酒店查询
//     */
//    @Test
//    public void testSearchHotel() throws IOException {
//        SearchDTO dto = new SearchDTO();
//        dto.setKeyword("北京");
//        dto.setPage(1);
//        dto.setSize(10);
//        PageUtils pageUtils = hotelSearchService.searchForConsumer(dto);
//        List<?> list = (List<?>) pageUtils.getList();
//        for (Object o : list) {
//            if (o instanceof HotelVO) {
//                HotelVO vo = (HotelVO) o;
//                log.info("酒店ID: {}, 名称: {}, 地址: {}", vo.getId(), vo.getName(), vo.getAddressName());
//            }
//        }
//    }

    @Test
    void checkFieldNames() {
        log.info("=== 检查字段名是否匹配 ===");

        // 获取HotelDoc的所有字段
        java.lang.reflect.Field[] docFields = HotelDoc.class.getDeclaredFields();
        List<String> docFieldNames = Arrays.stream(docFields)
                .map(java.lang.reflect.Field::getName)
                .collect(Collectors.toList());

        log.info("HotelDoc字段: {}", docFieldNames);

        // 获取HotelVO的所有字段
        java.lang.reflect.Field[] voFields = HotelVO.class.getDeclaredFields();
        List<String> voFieldNames = Arrays.stream(voFields)
                .map(java.lang.reflect.Field::getName)
                .collect(Collectors.toList());

        log.info("HotelVO字段: {}", voFieldNames);

        // 检查addressName字段
        if (docFieldNames.contains("addressName") && voFieldNames.contains("addressName")) {
            log.info("✅ 两个类都有addressName字段");

            // 检查字段类型
            try {
                java.lang.reflect.Field docField = HotelDoc.class.getDeclaredField("addressName");
                java.lang.reflect.Field voField = HotelVO.class.getDeclaredField("addressName");

                log.info("HotelDoc.addressName类型: {}", docField.getType().getName());
                log.info("HotelVO.addressName类型: {}", voField.getType().getName());

                if (docField.getType().equals(voField.getType())) {
                    log.info("✅ 字段类型匹配");
                } else {
                    log.error("❌ 字段类型不匹配！");
                }

            } catch (NoSuchFieldException e) {
                log.error("找不到字段: {}", e.getMessage());
            }

        } else {
            log.error("❌ 有一个类缺少addressName字段！");
        }
    }

//    @Test
//    public void testUpdateHotel() {
//        HotelUpdateDTO dto = new HotelUpdateDTO();
//        dto.setId(1L);
//        dto.setDescription("体验感很好的酒店");
//        hotelService.updateHotel(dto);
//    }

    @Test
    public void testDashBoard() {
        Map<String, Object> managerDashboard = hotelService.getManagerDashboard(1L);
        log.info("managerDashboard: {}", managerDashboard);

    }


}
