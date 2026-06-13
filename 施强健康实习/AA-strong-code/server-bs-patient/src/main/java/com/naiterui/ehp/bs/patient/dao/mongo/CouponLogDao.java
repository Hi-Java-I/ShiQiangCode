package com.naiterui.ehp.bs.patient.dao.mongo;

import org.apache.commons.collections4.CollectionUtils;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import com.mongodb.BasicDBObject;
import com.mongodb.DBObject;
import com.naiterui.ehp.bs.patient.prodocl.MCouponLog;

/**
 * <优惠券发放记录持久化处理>
 * @see <MongoBaseDao>

 * @version 2015年7月20日 上午11:35:22 by Amber
 */
@Repository
public class CouponLogDao extends MongoBaseDao {
    /**
     * <患者档案记录的collectionName>
     */
    private static final String COLLECTION_NAME = "m_coupon_log";

    @Autowired
    @Qualifier("patientMongoTemplate")
    private MongoTemplate patientTemplate;

    public void save(MCouponLog couponLog) {
        super.save(couponLog, COLLECTION_NAME);
    }

    @Override
    protected MongoTemplate getMongoTemplate() {
        return this.patientTemplate;
    }

    /**
     * 查询注册领取是否成功
     * CouponLogDao.findReceiveRegistCouponSuccess()
     * @Author chenlin
     * @Date 2016年10月12日
     * @since 1.0.0
     * @param patientId
     * @return
     */
    public boolean findReceiveRegistCouponSuccess(long patientId) {
        DBObject groupKey = new BasicDBObject();
        groupKey.put("patientId", true);
        // 初始值
        DBObject init = new BasicDBObject();
        init.put("count", 0);
        // 执行分组计算
        Aggregation aggGroup = Aggregation.newAggregation(
        		    Aggregation.match(Criteria.where("patientId").is(patientId).and("source").is(3).and("code").is(0)),
        		    Aggregation.group("patientId")
        		    
        );
        
        AggregationResults<Document> outputType = this.getMongoTemplate().aggregate(aggGroup, COLLECTION_NAME,Document.class);
        
        return outputType == null || CollectionUtils.isEmpty(outputType.getMappedResults());
    }
}
