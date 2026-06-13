package com.naiterui.ehp.bs.recommend.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class RateAdjustUtil {


    @Value("#{${recommend.effective.default:{defaultValidRate:'0.75',defaultCureRate:'0.45',defaultValidRateLeft:'0.60',defaultValidRateRight:'0.80',defaultValidRateMultiple:'0.20',defaultCureRateLeft:'0.40',defaultCureRateRight:'0.60',defaultCureRateMultiple:'0.20'}}}")
    private Map<String, String> defaultEffectiveRateMap;
    /**
     * 计算调整后的有效率
     * @param validRate 有效率
     * @return 调整后的有效率
     */
    public BigDecimal calculateValidRateAdjust(BigDecimal validRate) {
        if (validRate == null || validRate.compareTo(BigDecimal.ZERO) == 0) {
            // 没有数据时调整有效率为75%
            return new BigDecimal(defaultEffectiveRateMap.get("defaultValidRate"));
        }
        if (validRate.compareTo(new BigDecimal(defaultEffectiveRateMap.get("defaultValidRateLeft"))) < 0) {
            // 有效率 < 60%
            return new BigDecimal(defaultEffectiveRateMap.get("defaultValidRateLeft")).add(validRate.multiply(new BigDecimal(defaultEffectiveRateMap.get("defaultValidRateMultiple"))));
        } else if (validRate.compareTo(new BigDecimal(defaultEffectiveRateMap.get("defaultValidRateRight"))) <= 0) {
            // 60% <= 有效率 <= 80%
            return validRate;
        } else {
            // 有效率 > 80%
            return new BigDecimal(defaultEffectiveRateMap.get("defaultValidRateLeft")).add(validRate.multiply(new BigDecimal(defaultEffectiveRateMap.get("defaultValidRateMultiple"))));
        }
    }

    /**
     * 计算调整后的治愈率
     * @param cureRate 治愈率
     * @return 调整后的治愈率
     */
    public BigDecimal calculateCureRateAdjust(BigDecimal cureRate) {
        if (cureRate == null || cureRate.compareTo(BigDecimal.ZERO) == 0) {
            // 没有数据时调整治愈率为45%
            return new BigDecimal(defaultEffectiveRateMap.get("defaultCureRate"));
        }
        if (cureRate.compareTo(new BigDecimal(defaultEffectiveRateMap.get("defaultCureRateLeft"))) < 0) {
            // 治愈率 < 40%
            return new BigDecimal(defaultEffectiveRateMap.get("defaultCureRateLeft")).add(cureRate.multiply(new BigDecimal(defaultEffectiveRateMap.get("defaultCureRateMultiple"))));
        } else if (cureRate.compareTo(new BigDecimal(defaultEffectiveRateMap.get("defaultCureRateRight"))) <= 0) {
            // 40% <= 治愈率 <= 60%
            return cureRate;
        } else {
            // 治愈率 > 60%
            return new BigDecimal(defaultEffectiveRateMap.get("defaultCureRateLeft")).add(cureRate.multiply(new BigDecimal(defaultEffectiveRateMap.get("defaultCureRateMultiple"))));
        }
    }
}
