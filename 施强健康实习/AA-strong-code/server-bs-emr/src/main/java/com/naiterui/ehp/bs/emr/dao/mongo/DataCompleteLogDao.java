package com.naiterui.ehp.bs.emr.dao.mongo;

import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.emr.entity.mongo.DataCompleteLog;
import com.naiterui.ehp.bs.emr.vo.DataCompleteVO;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@Component
public class DataCompleteLogDao extends MongoBaseDao{

    private static final String COLLECTION_NAME = "data_complete_log";

    @Resource
    private MongoTemplate mongoTemplate;


    @Override
    protected MongoTemplate getMongoTemplate() {
        return null;
    }

    public void saveOne(DataCompleteLog dataCompleteLog){
        mongoTemplate.save(dataCompleteLog);
    }

    /**
     * 获取历史数据
     * @param ucPatientId 患者ID
     * @param ucDoctorAssistantId 医生ID
     * @param operationType 操作类型
     * @return
     */
    public List<DataCompleteLog> getHistoryDataCompleteLogs(Long ucPatientId , Long ucDoctorAssistantId ,Integer operationType){
        Criteria criteria = Criteria
                .where("ucPatientId").is(ucPatientId)
                .and("ucDoctorAssistantId").is(ucDoctorAssistantId)
                .and("operationType").is(operationType);
        Query query = new Query(criteria);
       return mongoTemplate.find(query,DataCompleteLog.class);
    }

    public Criteria buildDataCompleteLogQueryAgg(DataAnalyseRequest request, Collection<Long> ucPatientIdList,Date start , Date end){
        Criteria $matchCriteria = Criteria
                .where("ucDoctorAssistantId").is(request.getUcUserId())
                .and("createAt").gte(start).lte(end) ;
        if (ucPatientIdList!=null) {
            $matchCriteria.and("ucPatientId").in(ucPatientIdList);
        }
        return $matchCriteria;
    }
    public TypedAggregation<DataCompleteLog> buildDataCompleteLogAgg(DataAnalyseRequest request, Collection<Long> ucPatientIdList, Date start , Date end, boolean page){
        Criteria $matchCriteria = buildDataCompleteLogQueryAgg(request,ucPatientIdList,start,end);
        GroupOperation $group = Aggregation.group("ucPatientId")
                .sum("realNum").as("sumRealNum")
                .push("operationType").as("operationTypeList")
                .first("ucPatientId").as("ucPatientId");

        MatchOperation $match = Aggregation.match($matchCriteria);

        SortOperation $sort = Aggregation.sort(Sort.by(Sort.Direction.DESC,"sumRealNum"));
        TypedAggregation<DataCompleteLog> agg;
        if (page){
            LimitOperation $limit = Aggregation.limit(request.getPageSize());
            SkipOperation $skip = Aggregation.skip(((long) request.getPageNo() - 1) * request.getPageSize());
//            CountOperation $count = Aggregation.count().as("count");
//            FacetOperation $facet = Aggregation.facet($count).as("total");
            agg  = Aggregation.newAggregation(DataCompleteLog.class, $match, $group,$sort,$skip,$limit);
        }else {
            agg  = Aggregation.newAggregation(DataCompleteLog.class, $match, $group,$sort);
        }
        return agg;
    }

    public List<DataCompleteVO> listDataCompleteLog(DataAnalyseRequest request, Collection<Long> ucPatientIdList, Date start , Date end) {
        TypedAggregation<DataCompleteLog>  agg = buildDataCompleteLogAgg(request,ucPatientIdList,start,end,false);
        AggregationResults<DataCompleteVO> documents = mongoTemplate.aggregate(agg, DataCompleteVO.class);
        List<DataCompleteVO> results = documents.getMappedResults();
        return results;
    }


    public PageResult<DataCompleteVO> pageCompleteLog(DataAnalyseRequest request, Collection<Long> ucPatientIdList, Date start , Date end) {
        TypedAggregation<DataCompleteLog>  agg = buildDataCompleteLogAgg(request,ucPatientIdList,start,end,false);
        AggregationResults<DataCompleteVO> documents = mongoTemplate.aggregate(agg, DataCompleteVO.class);
        List<DataCompleteVO> results = documents.getMappedResults();
        Integer sum = results.size();
        agg = buildDataCompleteLogAgg(request,ucPatientIdList,start,end,true);
        documents = mongoTemplate.aggregate(agg, DataCompleteVO.class);
        results = documents.getMappedResults();
        return new PageResult<>(results, (int) sum, request.getPageSize(), request.getPageNo());
    }


}
