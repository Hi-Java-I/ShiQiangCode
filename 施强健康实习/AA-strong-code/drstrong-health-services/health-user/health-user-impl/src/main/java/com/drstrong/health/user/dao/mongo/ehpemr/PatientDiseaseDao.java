package com.drstrong.health.user.dao.mongo.ehpemr;

import com.drstrong.health.user.entity.mongo.ehpemr.PatientDisease;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * @author Mars
 * @description  患者病情 Dao
 * @createDate 2021/9/14 15:05
 */
@Repository
public interface PatientDiseaseDao extends MongoRepository<PatientDisease, String> {

}
