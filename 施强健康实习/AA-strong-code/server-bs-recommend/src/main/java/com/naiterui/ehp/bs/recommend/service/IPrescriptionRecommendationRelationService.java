package com.naiterui.ehp.bs.recommend.service;

import com.drstrong.health.common.mq.DealRecomRelationMqMsg;
import com.drstrong.health.common.request.prescription.RecommendationModifiedReq;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionRecommendationRelation;

import java.util.List;

public interface IPrescriptionRecommendationRelationService {
    void dealRecomRelation(DealRecomRelationMqMsg dealRecomRelationMqMsg);

    List<PrescriptionRecommendationRelation> findNoModifiedRecommendation(String parentSn);

    List<PrescriptionRecommendationRelation> findRecommendationByParentSn(String parentSn);

    void updateModified(RecommendationModifiedReq req);

    Integer getCombinationPrescriptionNotModifiedCount(String combinationSn);

    Integer getCombinationPrescriptionModifiedCount(String combinationSn);

    List<PrescriptionRecommendationRelation> findRecommendationByParentSnV2(String parentSn);


}
