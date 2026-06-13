/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.mongo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

/** 
 * @Description Push任务持久层
 */
@Repository
public class PushTaskDao extends MongoBaseDao {

    /**
     * 消息记录的collectionName
     */
    private static final String COLLECTION_NAME = "m_push_task";
    
    @Autowired
    @Qualifier("pushMongoTemplate")
    private MongoTemplate pushMongoTemplate;

    @Override
    protected MongoTemplate getMongoTemplate() {
        return this.pushMongoTemplate;
    }
}
