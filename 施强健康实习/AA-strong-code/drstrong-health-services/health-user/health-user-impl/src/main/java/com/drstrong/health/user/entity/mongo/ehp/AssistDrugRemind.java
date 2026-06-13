package com.drstrong.health.user.entity.mongo.ehp;

import com.drstrong.health.user.entity.mongo.AbstractUser;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 用药提醒
 */
@Document(collection = "assistDrugRemind")
public class AssistDrugRemind extends AbstractUser {

    private static final long serialVersionUID = 1L;

}
