package com.drstrong.health.user.entity.mongo.ehpemr;

import com.drstrong.health.user.entity.mongo.AbstractUser;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * 病历记录
 */
@Document(collection = "medical_record_screen")
public class MedicalRecordScreen extends AbstractUser {

    private static final long serialVersionUID = 1L;

}
