package com.naiterui.ehp.bs.doctor.dao.mongo;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bs.jinshuju.bean.JinshujuInfo;

@Repository
public class JinshujuInfoDao extends MongoBaseDao {

    /**
     * <患者档案记录的collectionName>
     */
    private static final String COLLECTION_NAME = "jinshuju_info";

    @Autowired
    @Qualifier("doctorTemplate")
    private MongoTemplate doctorTemplate;

    @Override
    protected MongoTemplate getMongoTemplate() {
        return this.doctorTemplate;
    }

    public void save(JinshujuInfo jinshujuInfo) {
        super.save(jinshujuInfo, COLLECTION_NAME);
    }

    public JinshujuInfo getByBizId(String bizId) {
        Query query = new Query();
        Criteria criteria = new Criteria("bizId").is(bizId);
        query.addCriteria(criteria);
        List<JinshujuInfo> list = super.find(query, JinshujuInfo.class, COLLECTION_NAME);
        return list.size() > 0 ? list.get(0) : null;
    }

    public JinshujuInfo getByBizId(Integer typeId,Long recordId) {
        Query query = new Query();
        Criteria criteria = new Criteria("bizId").is(typeId+"_"+recordId);
        query.addCriteria(criteria);
        List<JinshujuInfo> list = super.find(query, JinshujuInfo.class, COLLECTION_NAME);
        return list.size() > 0 ? list.get(0) : null;
    }

}
