package com.naiterui.ehp.bs.recommend.service.strategy;


import com.drstrong.health.common.enums.RpMatchTypeEnum;
import com.drstrong.health.common.request.prescription.RpMatchRecommendRequest;

/**
 * 药品匹配推荐策略
 */
public abstract class DrugMatchRecommendStrategy {

    public abstract RpMatchTypeEnum getMatchType();

    public abstract void getMatchRecommendResult(RpMatchRecommendRequest rpMatchRecommendRequest);

}
