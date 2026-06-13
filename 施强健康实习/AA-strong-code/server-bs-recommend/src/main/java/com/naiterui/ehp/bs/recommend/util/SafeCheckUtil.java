/**
 * 
 */
package com.naiterui.ehp.bs.recommend.util;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;
/**
 * 
 * @author wanglin 
 * @since 1.0.0
 */
public class SafeCheckUtil {
    
    public static final int SWITCH_ENABLE = 1;
    public static final int SWITCH_DISABLE = 2;
    private static Logger LOGGER = LoggerFactory.getLogger(SafeCheckUtil.class);
    public static final Integer DEFAULT_SWITCH_STATUS = 1;
    /**
     * 获取安全用量推药开关值
     * SafeCheckUtil.getSwitchStatus()
     * @Author wanglin
     * @Date 2018年10月22日
     * @since 1.0.0
     * @param str
     * @return
     */
    public static int getSwitchStatus() {
        String safeCheckRedisKey = Constants.CACHE_KEY_SAFE_CHECK_STATUS;//惠每安全开关
        String safeDosageRedisKey = Constants.CACHE_KEY_SAFE_DOSAGE_STATUS;//安全用量开关     
        Integer safeDosageStatus= (Integer) RedisUtils.get(safeDosageRedisKey);
        Integer safeCheckStatus= (Integer) RedisUtils.get(safeCheckRedisKey);
        LOGGER.info("safeDosageStatus:{} safeCheckStatus:{}", safeDosageStatus,safeCheckStatus);
        if(safeDosageStatus==null) {
            RedisUtils.set(safeDosageRedisKey, DEFAULT_SWITCH_STATUS);
        }
        if(safeCheckStatus==null) {
            RedisUtils.set(safeCheckRedisKey, DEFAULT_SWITCH_STATUS);
        }
        safeDosageStatus= (Integer) RedisUtils.get(safeDosageRedisKey);
        safeCheckStatus= (Integer) RedisUtils.get(safeCheckRedisKey);
        LOGGER.info("safeDosageStatus:{} safeCheckStatus:{}", safeDosageStatus,safeCheckStatus);
        if(safeDosageStatus==null || safeCheckStatus==null) {
            return SWITCH_DISABLE;
        }else {
            if(safeDosageStatus==SWITCH_ENABLE && safeCheckStatus==SWITCH_ENABLE) {
                return SWITCH_ENABLE;
            }else {
                return SWITCH_DISABLE;
            }           
        }
        
    }
}
