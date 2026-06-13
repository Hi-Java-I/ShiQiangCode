package com.naiterui.ehp.bs.doctor.dao.mongo;

import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bs.doctor.prodocl.SurveyResult;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class SurveyResultDao extends MongoBaseDao {

    private static final String COLLECTION_NAME = "survey_result";

    @Autowired
    @Qualifier("doctorTemplate")
    private final MongoTemplate doctorTemplate;

    @Override
    protected MongoTemplate getMongoTemplate() {
        return this.doctorTemplate;
    }

    public void save(SurveyResult surveyResult) {
        super.save(surveyResult, COLLECTION_NAME);
    }

    public SurveyResult byRecordId(Long recordId) {
        Criteria criteria = new Criteria("recordId").is(recordId);
        List<SurveyResult> resultList = super.find(Query.query(criteria), SurveyResult.class, COLLECTION_NAME);
        if (CollectionUtils.isNotEmpty(resultList)) {
            return resultList.get(0);
        }
        return null;
    }

}
