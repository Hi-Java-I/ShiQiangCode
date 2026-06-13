package com.naiterui.ehp.bs.patient.dao.mongo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bs.patient.prodocl.MHepatopathyRecord;

@Repository
public class PatientQuestionnaireDao extends MongoBaseDao {

    /**
     * 肝病调查问卷库
     */
    private static final String COLLECTION_NAME = "m_questionnaire_liver";

    @Autowired
    @Qualifier("patientMongoTemplate")
    private MongoTemplate patientTemplate;

    @Override
    protected MongoTemplate getMongoTemplate() {
        return this.patientTemplate;
    }

    public void save(MHepatopathyRecord record) {
        super.save(record, COLLECTION_NAME);
    }

}
