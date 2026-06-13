/**
 *
 */
package com.naiterui.ehp.bs.recommend.service.impl;

import java.io.IOException;

import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.CreateIndexResponse;
import org.elasticsearch.common.xcontent.XContentBuilder;
import org.elasticsearch.common.xcontent.XContentFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

/**
 * @author guoyongxiang
 * @since 1.0.0
 */
@Slf4j
@Service
public class BaseIndexService {


    public static final int INDEX_NUMBER_OF_SHARDS = 5;

    /**
     * 搜索服务注入
     */
    @Autowired
    protected RestHighLevelClient esClient;
    
    void createIndexIfNecessary(String indexName) {
    	try {
			if (!esClient.exists(new GetRequest(indexName, "1"), RequestOptions.DEFAULT)) {
				createIndex(indexName);
			}
		} catch (IOException e) {
			log.error(e.getMessage(), e);
		}
    }

    private void createIndex(String indexName) {
    	try {
			XContentBuilder settings = XContentFactory.jsonBuilder()
			        .startObject()
			        	.startObject("index")
			            	.startObject("analysis")
			            		.startObject("analyzer")
			            			.startObject("pinyin_analyzer")
			            				.field("tokenizer", "my_pinyin")
			            			.endObject()
			            		.endObject()
			            		.startObject("tokenizer")
			                		.startObject("my_pinyin")
			                			.field("type", "pinyin")
			                			.field("keep_separate_first_letter", "true")
			                			.field("keep_full_pinyin", "true")
			                			.field("keep_original", "true")
			                			.field("limit_first_letter_length", "16")
			                			.field("lowercase", "true")
			                			.field("remove_duplicated_term", "true")
			                		.endObject()
			                	.endObject()
			                .endObject()
			            .endObject()
			        .endObject();
			CreateIndexRequest request = new CreateIndexRequest(indexName);
			request.settings(settings);
			
			XContentBuilder mappings = XContentFactory.jsonBuilder()
	                .startObject()
		                .startObject("properties")
		                	.startObject("name")
		                		.field("type", "text")
		                		.startObject("fields")
		                			.startObject("name")
		                				.field("type", "text")
		                				.field("search_analyzer", "pinyin_analyzer")
		                				.field("analyzer", "pinyin_analyzer")
		                			.endObject()
		                			.startObject("primitive")
		                				.field("type", "text")
		                				.field("search_analyzer", "ik_max_word")
		                				.field("analyzer", "ik_max_word")
		                			.endObject()
		                		.endObject()
		                	.endObject()
							.startObject("gb21Name")
								.field("type", "text")
								.startObject("fields")
									.startObject("name")
										.field("type", "text")
										.field("search_analyzer", "pinyin_analyzer")
										.field("analyzer", "pinyin_analyzer")
									.endObject()
									.startObject("primitive")
										.field("type", "text")
										.field("search_analyzer", "ik_max_word")
										.field("analyzer", "ik_max_word")
									.endObject()
								.endObject()
							.endObject()
							.startObject("alias")
								.field("type", "text")
								.startObject("fields")
									.startObject("name")
										.field("type", "text")
										.field("search_analyzer", "pinyin_analyzer")
										.field("analyzer", "pinyin_analyzer")
									.endObject()
									.startObject("primitive")
										.field("type", "text")
										.field("search_analyzer", "ik_max_word")
										.field("analyzer", "ik_max_word")
									.endObject()
								.endObject()
							.endObject()
		                .endObject()
	                .endObject();
			request.mapping(mappings);
			CreateIndexResponse createIndexResponse = esClient.indices().create(request, RequestOptions.DEFAULT);
	        log.info("索引创建成功，indexName={}, acknowledged={}：", indexName, createIndexResponse.isAcknowledged());
		} catch (Throwable e) {
			log.error("索引创建失败：" + e.getMessage(), e);
		}
    }
    
}
