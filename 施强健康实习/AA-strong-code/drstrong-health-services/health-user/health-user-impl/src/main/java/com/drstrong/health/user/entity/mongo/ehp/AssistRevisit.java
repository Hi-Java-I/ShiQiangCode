package com.drstrong.health.user.entity.mongo.ehp;

import com.drstrong.health.user.entity.mongo.AbstractUser;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 随访记录
 */
@Document(collection = "assistRevisit")
public class AssistRevisit extends AbstractUser {

    private static final long serialVersionUID = 1L;

}
