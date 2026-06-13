package com.naiterui.ehp.bs.recommend.service.strategy;

import cn.hutool.core.text.StrFormatter;
import com.drstrong.health.common.exception.BusinessException;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Service
@Slf4j
public class DrugMatchRecommendContext {

    private static final Map<Integer, DrugMatchRecommendStrategy> DRUG_MATCH_RECOMMEND_STRATEGY_MAP = Maps.newConcurrentMap();

    @Resource
    private List<DrugMatchRecommendStrategy> drugMatchRecommendStrategies;

    public DrugMatchRecommendStrategy getStateStrategy(Integer rpType) {
        DrugMatchRecommendStrategy strategy = DRUG_MATCH_RECOMMEND_STRATEGY_MAP.get(rpType);
        if (strategy == null) {
            log.error("获取药品匹配类型异常rpType:{}", rpType);
        }
        return strategy;
    }


    @PostConstruct
    public void postConstruct() {
        for (DrugMatchRecommendStrategy drugMatchRecommendStrategy : drugMatchRecommendStrategies) {
            Integer code = Optional.ofNullable(drugMatchRecommendStrategy.getMatchType())
                    .orElseThrow(() -> new BusinessException(StrFormatter.format("该处理类{}未声明匹配类型!!", drugMatchRecommendStrategy.getClass()))).getType();
            DRUG_MATCH_RECOMMEND_STRATEGY_MAP.put(code, drugMatchRecommendStrategy);
        }
    }
}
