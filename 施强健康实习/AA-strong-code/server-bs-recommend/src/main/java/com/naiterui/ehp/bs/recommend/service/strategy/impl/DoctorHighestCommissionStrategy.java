package com.naiterui.ehp.bs.recommend.service.strategy.impl;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.enums.MatchRecommendBestEnum;
import com.naiterui.ehp.bs.recommend.service.strategy.BestResultRecommendStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 套餐匹配推荐
 */
@Slf4j
@Service
public class DoctorHighestCommissionStrategy extends BestResultRecommendStrategy {

    @Override
    public MatchRecommendBestEnum getMatchRecommendBest() {
        return MatchRecommendBestEnum.DOCTOR_HIGHEST_COMMISSION;
    }

    @Override
    public String getBestResultRecommend(Integer type, List<String> codes, Integer num) {
        return "";
    }
}
