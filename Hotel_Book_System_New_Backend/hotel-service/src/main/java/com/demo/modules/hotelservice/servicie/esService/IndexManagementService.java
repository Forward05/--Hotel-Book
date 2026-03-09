package com.demo.modules.hotelservice.servicie.esService;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Slf4j
@Service
@RequiredArgsConstructor
public class IndexManagementService {

    private final ElasticsearchClient client;
    private static final String HOTEL_INDEX = "hotel_index";

    /**
     * 删除索引（如果存在）
     */
    public boolean deleteIndexIfExists() throws IOException {
        try {
            boolean exists = client.indices().exists(e -> e.index(HOTEL_INDEX)).value();

            if (exists) {
                log.warn("正在删除索引: {}", HOTEL_INDEX);
                DeleteIndexResponse response = client.indices().delete(d -> d.index(HOTEL_INDEX));

                if (response.acknowledged()) {
                    log.info("索引删除成功: {}", HOTEL_INDEX);
                    return true;
                } else {
                    log.error("索引删除失败: {}", HOTEL_INDEX);
                    return false;
                }
            } else {
                log.info("索引不存在: {}", HOTEL_INDEX);
                return true;
            }
        } catch (Exception e) {
            log.error("删除索引异常: {}", HOTEL_INDEX, e);
            throw e;
        }
    }

    /**
     * 创建酒店索引
     */
    public boolean createHotelIndex() throws IOException {
        try {
            // 先检查索引是否已存在（防止重复创建）
            boolean exists = client.indices().exists(e -> e.index(HOTEL_INDEX)).value();
            if (exists) {
                log.warn("索引已存在: {}", HOTEL_INDEX);
                return false;
            }

            // 创建索引请求
            CreateIndexRequest request = CreateIndexRequest.of(b -> b
                    .index(HOTEL_INDEX)
                    .mappings(m -> m
                            .properties("id", p -> p.long_(l -> l))
                            .properties("name", p -> p.text(t -> t
                                    .analyzer("ik_max_word")
                                    .searchAnalyzer("ik_smart")
                                    .copyTo("all")  // 复制到all字段，便于全局搜索
                            ))
                            .properties("city", p -> p.keyword(k -> k))
                            .properties("score", p -> p.double_(d -> d))
                            .properties("starLevel", p -> p.integer(i -> i))
                            .properties("lowestPrice", p -> p.double_(d -> d))
                            .properties("description", p -> p.text(t -> t
                                    .analyzer("ik_max_word")
                                    .searchAnalyzer("ik_smart")
                                    .copyTo("all")
                            ))
                            .properties("businessDistrictName", p -> p.keyword(k -> k))
                            .properties("status", p -> p.integer(i -> i))
                            .properties("phone", p -> p.keyword(k -> k))
                            .properties("location", p -> p.geoPoint(g -> g))
                            .properties("tags", p -> p.keyword(k -> k))
                            .properties("businessDistrictId", p -> p.long_(l -> l))
                            .properties("addressId", p -> p.long_(l -> l))
                            .properties("addressName", p -> p.text(t -> t
                                    .analyzer("ik_max_word")       // 索引时使用最大粒度分词
                                    .searchAnalyzer("ik_smart")    // 搜索时使用智能分词
                                    .fields("keyword", f -> f.keyword(k -> k)) // 保留精确匹配
                            ))
                            // 添加一个all字段，用于全局搜索
                            .properties("all", p -> p.text(t -> t.analyzer("ik_smart")))
                    )
                    .settings(s -> s
                            .analysis(a -> a
                                    .analyzer("ik_smart_analyzer", analyzer -> analyzer
                                            .custom(c -> c.tokenizer("ik_smart")))
                                    .analyzer("ik_max_word_analyzer", analyzer -> analyzer
                                            .custom(c -> c.tokenizer("ik_max_word")))
                            )
                            .numberOfShards(String.valueOf(3))
                            .numberOfReplicas(String.valueOf(1))
                            .maxResultWindow(10000)
                    )
            );

            CreateIndexResponse response = client.indices().create(request);

            if (response.acknowledged()) {
                log.info("索引创建成功: {}", HOTEL_INDEX);
                return true;
            } else {
                log.error("索引创建失败: {}", HOTEL_INDEX);
                return false;
            }

        } catch (Exception e) {
            log.error("创建索引异常: {}", HOTEL_INDEX, e);
            throw e;
        }
    }

    /**
     * 重建索引（删除后重新创建）
     */
    public boolean rebuildHotelIndex() {
        try {
            log.info("开始重建索引: {}", HOTEL_INDEX);

            // 1. 删除索引
            boolean deleted = deleteIndexIfExists();
            if (!deleted) {
                log.error("删除索引失败，停止重建");
                return false;
            }

            // 2. 等待确保删除完成
            Thread.sleep(2000);

            // 3. 创建新索引
            boolean created = createHotelIndex();

            if (created) {
                log.info("索引重建成功: {}", HOTEL_INDEX);
                return true;
            } else {
                log.error("索引重建失败: {}", HOTEL_INDEX);
                return false;
            }

        } catch (Exception e) {
            log.error("重建索引异常: {}", HOTEL_INDEX, e);
            return false;
        }
    }

    /**
     * 获取索引信息
     */
    public void getIndexInfo() throws IOException {
        try {
            // 获取索引设置
            GetIndicesSettingsResponse settings = client.indices()
                    .getSettings(g -> g.index(HOTEL_INDEX));
            log.info("索引设置: {}", settings);

            // 获取索引映射
            GetIndicesSettingsResponse mapping = client.indices()
                    .getSettings(g -> g.index(HOTEL_INDEX));
            log.info("索引映射: {}", mapping);

            // 获取索引统计
            var stats = client.indices().stats(s -> s.index(HOTEL_INDEX));
            log.info("索引统计 - 文档数: {}", stats.indices().get(HOTEL_INDEX).primaries().docs().count());

        } catch (Exception e) {
            log.error("获取索引信息失败", e);
        }
    }

    /**
     * 检查索引是否存在
     */
    public boolean indexExists() throws IOException {
        return client.indices().exists(e -> e.index(HOTEL_INDEX)).value();
    }
}