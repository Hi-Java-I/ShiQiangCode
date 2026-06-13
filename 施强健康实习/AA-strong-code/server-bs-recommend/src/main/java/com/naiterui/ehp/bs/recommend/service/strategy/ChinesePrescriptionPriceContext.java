package com.naiterui.ehp.bs.recommend.service.strategy;

import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 获取中药处方价格
 */
@Service
@Slf4j
public class ChinesePrescriptionPriceContext {

    @Autowired
    Map<String, IChinesePrescriptionPriceStrategy> strategies = new ConcurrentHashMap<>();

    public IChinesePrescriptionPriceStrategy getStateStrategy(String prescriptionStatus){
        IChinesePrescriptionPriceStrategy strategy = strategies.get(prescriptionStatus + "ChinesePrescriptionPrice");
        if (strategy == null){
            log.error("获取中药处方价格异常prescriptionStatus:{}", prescriptionStatus);
            throw new BusinessException("获取中药处方价格异常");
        }
        return strategy;
    }
}
