package com.naiterui.ehp.bs.patient.dao.mongo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bs.patient.prodocl.ccm.CcmOrderInfo;

/**
 * @author zhoupeipei
 * @date 2019/4/8 下午6:18
 * @since 1.0.0
 */
@Repository
public class CcmOrderInfoMongoDao extends MongoBaseDao {

    private static final String COLLECTION_NAME = "m_ccm_order";

    @Autowired
    @Qualifier("patientMongoTemplate")
    private MongoTemplate patientTemplate;

    public void save(CcmOrderInfo ccmOrderInfo) {
        super.save(ccmOrderInfo, COLLECTION_NAME);
    }

    @Override
    protected MongoTemplate getMongoTemplate() {
        return this.patientTemplate;
    }

    /**
     * 查询指定订单指定类型通知
     * @param sn
     *
     * @return
     */
    public CcmOrderInfo findByOrder(Long orderId) {
        Criteria criteria = Criteria.where("orderId").is(orderId);
        Query query = Query.query(criteria);
        List<CcmOrderInfo> list = super.find(query, CcmOrderInfo.class, COLLECTION_NAME);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }
}
