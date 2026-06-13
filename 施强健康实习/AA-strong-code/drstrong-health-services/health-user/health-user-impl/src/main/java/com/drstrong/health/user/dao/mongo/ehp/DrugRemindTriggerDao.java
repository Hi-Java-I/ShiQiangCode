package com.drstrong.health.user.dao.mongo.ehp;

import com.drstrong.health.user.entity.mongo.ehp.DrugRemindTrigger;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * @author Mars
 * @description  用药提醒的定时任务 Dao
 * @createDate 2021/9/14 15:05
 */
@Repository
public interface DrugRemindTriggerDao extends MongoRepository<DrugRemindTrigger, String> {

}
