package com.drstrong.health.user.entity.mongo.ehp;

import com.drstrong.health.user.entity.mongo.AbstractUser;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 用药提醒的定时任务
 */
@Document(collection = "drugRemindTrigger")
public class DrugRemindTrigger extends AbstractUser {

    private static final long serialVersionUID = 1L;

}
