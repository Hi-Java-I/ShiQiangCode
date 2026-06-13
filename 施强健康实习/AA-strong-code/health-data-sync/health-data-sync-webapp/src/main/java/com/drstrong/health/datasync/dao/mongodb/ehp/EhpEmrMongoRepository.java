package com.drstrong.health.datasync.dao.mongodb.ehp;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.datasync.constants.constant.HaiNanDataConstant;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.math.NumberUtils;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.AggregationUpdate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * TODO
 *
 * @Description
 * @Author wxy
 * @Date 2025/11/14 9:34
 **/
@Slf4j
@Repository
public class EhpEmrMongoRepository extends MongoBaseDao {


    private static final String COLLECTION_NAME = "patient_disease";

    @Autowired
    @Qualifier(HaiNanDataConstant.MongoDBTemplateConstant.MONGO_EMR_TEMPLATE)
    protected MongoTemplate mongoTemplate;

    @Override
    protected MongoTemplate getMongoTemplate() {
        return mongoTemplate;
    }
    public int countInitializedBusiness(String tableName, String field) {
        try {
            // 创建查询条件：patient_profile_id已存在且不为空且不为0且不为空字符串，且指定字段大于0
            Query query = Query.query(
                    Criteria.where("patientProfileId").exists(true).ne(0).ne("")
                            .and(field).gt(0)
            );

            // 查询符合条件的文档数量
            long count = this.queryCount(query, tableName);

            return (int) count;
        } catch (Exception e) {
            log.error("查询表 {} 已初始化业务数据量失败，字段: {}", tableName, field, e);
            return 0;
        }
    }


    public int countUninitializedBusiness(String tableName, String field) {
        try {
            // 创建查询条件：patient_profile_id为0或不存在或为null或为空字符串，且指定字段大于0
            Query query = Query.query(
                    new Criteria().orOperator(
                            Criteria.where("patientProfileId").is(0),
                            Criteria.where("patientProfileId").exists(false),
                            Criteria.where("patientProfileId").is(null),
                            Criteria.where("patientProfileId").is("")
                    ).and(field).gt(0)
            );

            long count = this.queryCount(query, tableName);
            return (int) count;
        } catch (Exception e) {
            log.error("EhpEmrMongoRepository 查询表 {} 未初始化业务数据量失败，字段: {}", tableName, field, e);
            return 0;
        }
    }

    /**
     * 需要版本兼容
     * @param tableName
     * @param field
     * @param batchSize
     * @return
     */
    public int processPatientDataBatch(String tableName, String field, int batchSize) {
        Criteria base = new Criteria()
                .orOperator(
                        Criteria.where("patientProfileId").is(0),
                        Criteria.where("patientProfileId").exists(false),
                        Criteria.where("patientProfileId").is(null),
                        Criteria.where("patientProfileId").is(""))
                .and(field).gt(0);

        /* 1. 只拿 _id ，最多 batchSize 条 */
        List<ObjectId> ids = mongoTemplate
                .find(Query.query(base)
                                .limit(batchSize)
                                .with(Sort.by("_id")),   // 加排序，分页更稳
                        Document.class,
                        tableName)
                .stream()
                .map(d -> d.getObjectId("_id"))
                .collect(Collectors.toList());

        if (CollectionUtil.isEmpty(ids)) {
            return 0;
        }

        /* 2. 聚合管道更新：把同文档 field 的值赋给 patientProfileId */
        AggregationUpdate update = AggregationUpdate.update()
                .set("patientProfileId").toValue("$" + field);

        Query updateQuery = Query.query(Criteria.where("_id").in(ids));
        UpdateResult result = mongoTemplate.updateMulti(updateQuery, update, tableName);

        return Math.toIntExact(result.getModifiedCount());
    }

    public int processPatientDataBatchV2(String tableName, String field, int batchSize) {
        try {
            Criteria base = new Criteria()
                    .orOperator(
                            Criteria.where("patientProfileId").is(0),
                            Criteria.where("patientProfileId").exists(false),
                            Criteria.where("patientProfileId").is(null),
                            Criteria.where("patientProfileId").is(""))
                    .and(field).gt(0);

            // 1. 查询需要更新的文档（包含ID和源字段值）
            Query query = Query.query(base)
                    .limit(batchSize)
                    .with(Sort.by("_id"));

            // 只获取必要字段
            query.fields().include("_id");
            query.fields().include(field);

            List<Document> documents = mongoTemplate.find(query, Document.class, tableName);

            if (CollectionUtil.isEmpty(documents)) {
                log.info("没有找到需要处理的文档: table={}", tableName);
                return 0;
            }

            // 2. 使用批量操作提高性能
            BulkOperations bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.ORDERED, tableName);

            for (Document doc : documents) {
                ObjectId id = doc.getObjectId("_id");
                Object fieldValue = doc.get(field);

                if (fieldValue != null) {
                    // 使用传统Update，避免聚合管道兼容性问题
                    Long longValue = NumberUtils.toLong(fieldValue.toString(), 0L);
                    Update update = new Update().set("patientProfileId", longValue);
                    bulkOps.updateOne(Query.query(Criteria.where("_id").is(id)), update);
                }
            }

            // 3. 执行批量操作
            BulkWriteResult result = bulkOps.execute();
            int modifiedCount = result.getModifiedCount();

            log.info("批量更新完成: table={}, 处理={}条, 成功={}条",
                    tableName, documents.size(), modifiedCount);

            return modifiedCount;

        } catch (Exception e) {
            log.error("处理表 {} 的批次数据时发生异常, field: {}", tableName, field, e);
            return 0;
        }
    }


}
