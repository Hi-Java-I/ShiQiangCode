package com.naiterui.ehp.bs.doctor.dao.mongo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bs.doctor.prodocl.scale.ScaleInfo;

@Repository("scaleMongoDao")
public class ScaleMongoDao extends MongoBaseDao {

    private static final String COLLECTION_NAME = "m_scale_info";

    @Autowired
    @Qualifier("patientTemplate")
    private MongoTemplate patientTemplate;

    @Override
    protected MongoTemplate getMongoTemplate() {
        return this.patientTemplate;
    }

    /**
     * 根据量表ID查询量表
     * ScaleMongoDao.getScaleInfo()
     * @author wangchuan
     * @Date 2018年6月29日
     * @since V2.19.0
     * @param scaleId
     * @return
     */
    public ScaleInfo getScaleInfo(String scaleId) {
        Criteria criteria = Criteria.where("id").is(scaleId);
        Query query = Query.query(criteria);
        List<ScaleInfo> list = super.find(query, ScaleInfo.class, COLLECTION_NAME);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }
}
