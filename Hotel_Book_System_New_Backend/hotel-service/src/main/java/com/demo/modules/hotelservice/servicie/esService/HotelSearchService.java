package com.demo.modules.hotelservice.servicie.esService;

import cn.hutool.core.bean.BeanUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.RangeQuery;
import co.elastic.clients.elasticsearch.core.DeleteResponse;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.UpdateResponse;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.elasticsearch._types.SortOrder;
import com.demo.modules.commoncore.utils.PageUtils;
import com.demo.modules.hotelservice.config.RabbitMqConfig;
import com.demo.modules.hotelservice.domain.dto.SearchDTO;
import com.demo.modules.hotelservice.domain.entity.Hotel;
import com.demo.modules.hotelservice.domain.esDoc.HotelDoc;
import com.demo.modules.hotelservice.domain.vo.HotelVO;
import com.demo.modules.hotelservice.servicie.HotelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import co.elastic.clients.elasticsearch._types.DistanceUnit;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HotelSearchService {
    private final ElasticsearchClient client;
    private static final String INDEX_NAME = "hotel_index";

    /**
     * C端门户搜索（面向消费者）
     * 逻辑：支持多维过滤、距离排序，不锁定 hotelId
     */
    public PageUtils searchForConsumer(SearchDTO dto,List<Long> availableIds) throws IOException {
        return executeSearch(dto, null,availableIds);
    }



    public PageUtils executeSearch(SearchDTO dto, Long tenantId,List<Long> availableIds) throws IOException {
        // 1. 构建布尔查询
        BoolQuery.Builder boolQuery = new BoolQuery.Builder();


        if (availableIds != null && !availableIds.isEmpty()) {
            boolQuery.filter(f -> f.ids(i -> i.values(
                    availableIds.stream().map(String::valueOf).toList()
            )));
        } else if (dto.getCheckIn() != null) {
            return new PageUtils(0L, dto.getSize().longValue(), dto.getPage().longValue(), new ArrayList<>());
        }

        // --- 租户隔离（如果是B端，强制过滤 ID） ---
        if (tenantId != null) {
            boolQuery.filter(f -> f.term(t -> t.field("id").value(tenantId)));
        }

        // 1.1 关键字查询
        if (StringUtils.hasText(dto.getKeyword())) {
            // 创建一个嵌套的 bool 查询
            BoolQuery.Builder keywordBoolQuery = new BoolQuery.Builder();

            // 搜索名称（必须匹配）
            keywordBoolQuery.should(s -> s
                    .match(m -> m
                            .field("name")
                            .query(dto.getKeyword())
                            .boost(2.0f)
                    )
            );

            // 搜索地址（必须匹配）
            keywordBoolQuery.should(s -> s
                    .match(m -> m
                            .field("addressName")
                            .query(dto.getKeyword())
                            .boost(1.5f)
                    )
            );

            // 搜索商圈
            keywordBoolQuery.should(s -> s
                    .match(m -> m
                            .field("businessDistrictName")
                            .query(dto.getKeyword())
                            .boost(1.0f)
                    )
            );

            // 搜索描述
            keywordBoolQuery.should(s -> s
                    .match(m -> m
                            .field("description")
                            .query(dto.getKeyword())
                            .boost(0.8f)
                    )
            );

            // 至少匹配一个字段
            keywordBoolQuery.minimumShouldMatch("1");

            // 添加到主查询
            boolQuery.must(m -> m.bool(keywordBoolQuery.build()));
        }
        // 1.2 星级查询
        if (dto.getStarLevel() != null) {
            boolQuery.must(m -> m
                    .term(t -> t
                            .field("starLevel")
                            .value(dto.getStarLevel())
                    )
            );
        }

        // 1.3 价格范围过滤
        if (dto.getMinPrice() != null || dto.getMaxPrice() != null) {
            boolQuery.filter(f -> f.range(r -> r.untyped(u -> u
                    .field("lowestPrice")
                    .gte(dto.getMinPrice() != null ? JsonData.of(dto.getMinPrice()) : null)
                    .lte(dto.getMaxPrice() != null ? JsonData.of(dto.getMaxPrice()) : null)
            )));
        }

        // 1.4 城市过滤
        if (StringUtils.hasText(dto.getCity())) {
            boolQuery.filter(f -> f.term(t -> t.field("city").value(dto.getCity())));
        }
        Query query = Query.of(q -> q.bool(boolQuery.build()));

        // 2.构建排序条件
        SortOptions.Builder sortOptions = new SortOptions.Builder();
        if (dto.getLongitude() != null && dto.getLatitude() != null) {
            sortOptions.geoDistance(g -> g.
                    field("location")
                    .location(l -> l.latlon(ll -> ll
                                    .lat(dto.getLatitude())
                                    .lon(dto.getLongitude())
                            )
                    )
                    .order(SortOrder.Asc)
                    .unit(DistanceUnit.Kilometers)
            );
        } else {
            sortOptions.field(f -> f
                    .field("id")
                    .order(SortOrder.Asc)
            );
        }

        SortOptions sort = sortOptions.build();

        // 3. 构建请求
        SearchRequest.Builder request = new SearchRequest.Builder();
        request.index("hotel_index")
                .from((dto.getPage() - 1) * dto.getSize())
                .size(dto.getSize())
                .query(query)
                .sort(sort);

        SearchRequest search = request.build();

        // 4. 执行搜索
        SearchResponse<HotelDoc> response = client.search(search, HotelDoc.class);

        // 5. 解析结果并封装成已有的 PageUtils
        long total = 0L;
        if (response.hits().total() != null) {
            total = response.hits().total().value();
        }
        List<HotelVO> voList = response.hits().hits().stream()
                .map(hit -> {
                    HotelDoc doc = hit.source();
                    HotelVO vo = new HotelVO();
                    if (doc != null) {
                        BeanUtils.copyProperties(doc, vo);
                        vo.setId(doc.getId().toString());
                        if (StringUtils.hasText(doc.getLocation())) {
                            String[] latLon = doc.getLocation().split(",");
                            vo.setLatitude(Double.parseDouble(latLon[0]));
                            vo.setLongitude(Double.parseDouble(latLon[1]));
                        }
                    }
                    return vo;
                }).toList();
        return new PageUtils(total, dto.getSize().longValue(), dto.getPage().longValue(), voList);
    }


}
