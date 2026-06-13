package com.drstrong.health.user.dao.mongo.ehpemr;

import com.drstrong.health.user.entity.mongo.ehpemr.MedicalRecord;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * @author Mars
 * @description 病历记录 Dao
 * @createDate 2021/9/14 15:05
 */
@Repository
public interface MedicalRecordDao extends MongoRepository<MedicalRecord, String> {

}
