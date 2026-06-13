/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.mongo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

/**
 * @Description 回复记录mongo dao
 */
@Repository
public class ChatScoreDao extends MongoBaseDao {

    private static final String COLLECTION_NAME = "chat_score";

    @Autowired
    @Qualifier("imMongoTemplate")
    private MongoTemplate imMongoTemplate;

    // {"_id":"","patientId":"","doctorId":"","replyDate":""}

    @Override
    protected MongoTemplate getMongoTemplate() {
        return this.imMongoTemplate;
    }
}
