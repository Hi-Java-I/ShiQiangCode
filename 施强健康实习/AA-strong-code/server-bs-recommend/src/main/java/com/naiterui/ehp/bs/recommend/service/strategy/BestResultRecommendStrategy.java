package com.naiterui.ehp.bs.recommend.service.strategy;


import com.drstrong.health.common.enums.MatchRecommendBestEnum;

import java.util.List;

/**
 * 匹配最优推荐策略
 */
public abstract class BestResultRecommendStrategy {


    public abstract MatchRecommendBestEnum getMatchRecommendBest();

    /**
     * 同类推荐获取最优推荐结果(患者价格最低、医生提成最高)
     *
     * @param
     * @return
     */
    public abstract String getBestResultRecommend(Integer type, List<String> codes, Integer num);

}
