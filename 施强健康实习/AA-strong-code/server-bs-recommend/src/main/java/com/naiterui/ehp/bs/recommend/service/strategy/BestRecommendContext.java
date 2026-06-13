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
public class BestRecommendContext {

    private static final Map<Integer, BestResultRecommendStrategy> BEST_RECOMMEND_STRATEGY_MAP = Maps.newConcurrentMap();

    @Resource
    private List<BestResultRecommendStrategy> bestResultRecommendStrategies;

    public BestResultRecommendStrategy getStateStrategy(Integer type) {
        BestResultRecommendStrategy strategy = BEST_RECOMMEND_STRATEGY_MAP.get(type);
        if (strategy == null) {
            log.error("获取最优匹配结果异常,type:{}", type);
        }
        return strategy;
    }

    @PostConstruct
    public void postConstruct() {
        for (BestResultRecommendStrategy bestResultRecommendStrategy : bestResultRecommendStrategies) {
            Integer code = Optional.ofNullable(bestResultRecommendStrategy.getMatchRecommendBest())
                    .orElseThrow(() -> new BusinessException(StrFormatter.format("该处理类{}未声明匹配类型!!", bestResultRecommendStrategy.getClass()))).getType();
            BEST_RECOMMEND_STRATEGY_MAP.put(code, bestResultRecommendStrategy);
        }
    }
}
