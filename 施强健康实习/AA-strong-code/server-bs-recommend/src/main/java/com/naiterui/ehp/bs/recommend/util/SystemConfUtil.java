package com.naiterui.ehp.bs.recommend.util;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.constants.DrSystemConfEnum;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;

/**
 * 医生系统配置 默认从缓存中获取，如果缓存中获取不到的话，走HTTP请求获取对应的配置,再次失败返回默认值
 * Created by 王泽浩 on 2016/11/16.
 */
public class SystemConfUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(SystemConfUtil.class);

    /**
     * 获取系统配置URL
     */
    private static final String SYSTEM_CONF_URL = ConfigUtil.getString("system.conf.url");

    /**
     * 获取总占比,默认15%
     *
     * @return value
     */
    public static int getTotalRate() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.B_TOTAL_RATE);
    }

    /**
     * 随机占比,默认3%
     *
     * @return value
     */
    public static int getRandTotalRate() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.C1_RAND_TOTAL_RATE);
    }

    /**
     * 昨日有开单占比,默认70%
     *
     * @return value
     */
    public static int getRandP1Rate() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.D1_RAND_P1_RATE);
    }

    /**
     * 昨日无开单占比,默认30%
     *
     * @return value
     */
    public static int getRandP2Rate() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.D2_RAND_P2_RATE);
    }

    /**
     * 大额激励占比,默认2%
     *
     * @return value
     */
    public static int getEncoTotalRate() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.C2_ENCO_TOTAL_RATE);
    }

    /**
     * 昨日有单&总额小于{300}占比,默认50%
     *
     * @return value
     */
    public static int getEncoP1Rate() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.E1_ENCO_P1_RATE);
    }

    /**
     * 昨日无单&前{4*7}天有单占比,默认50%
     *
     * @return value
     */
    public static int getEncoP2Rate() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.E2_ENCO_P2_RATE);
    }

    /**
     * 随机积分有开单总配重,默认100
     *
     * @return value
     */
    public static int getRandCount() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.RAND_COUNT);
    }

    /**
     * 随机积分浮动区间,默认±10%
     *
     * @return value
     */
    public static int getRandScope() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.F1_RAND_SCOPE);
    }

    /**
     * 随机积分无开单上限,默认7
     *
     * @return value
     */
    public static int getRandCeil() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.RAND_CEIL);
    }

    /**
     * 随机积分无开单下限,默认1
     *
     * @return value
     */
    public static int getRandFloor() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.RAND_FLOOR);
    }

    /**
     * 随访积分,默认200
     *
     * @return value
     */
    public static int getVisitPoint() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.VISIT_POINT);
    }

    /**
     * 诊金积分,默认200
     *
     * @return value
     */
    public static int getConsultationPoint() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.CONSULTATION_POINT);
    }

    /**
     * 随访服务积分,默认100
     *
     * @return value
     */
    public static int getVisitServicePoint() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.VISIT_SERVICE_POINT);
    }

    /**
     * 大额激励积分,默认2000
     *
     * @return value
     */
    public static int getEncoPoint() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.ENCO_POINT);
    }

    /**
     * 大额激励积分浮动区间,默认10%
     *
     * @return value
     */
    public static int getEncoScope() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.F2_ENCO_SCOPE);
    }

    /**
     * 开单逻辑阶梯价,默认30000(单位:分)
     *
     * @return value
     */
    public static int getYesterdayOrderSum() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.YESTERDAY_ORDER_SUM);
    }

    /**
     * 大额激励积分成单逻辑校验时间跨度（天数）
     * SystemConfUtil.getEncoTimeRange()
     *
     * @return
     *
     * @Author mudou
     * @Date 2016年12月6日
     * @since 2.6.5
     */
    public static int getEncoTimeRange() {
        return SystemConfUtil.getValueInt(DrSystemConfEnum.ENCO_TIME_RANGE);
    }

    /**
     * 获取阳光化上线时间
     *
     * @return 返回上线时间字符串
     */
    public static String getOpenServiceDateTime() {
        return SystemConfUtil.getValue(DrSystemConfEnum.OPEN_SERVICE_DATETIME);
    }

    /**
     * 根据KEY获取value，如果redis中没有，那就走HTTP，如果还失败，那就走默认的
     *
     * @param key key
     *
     * @return int value
     */
    public static int getValueInt(DrSystemConfEnum key) {
        return Integer.parseInt(SystemConfUtil.getValue(key));
    }

    /**
     * 根据KEY获取value，如果redis中没有，那就走HTTP，如果还失败，那就走默认的
     *
     * @param key key
     *
     * @return String value
     */
    public static String getValue(DrSystemConfEnum key) {
        String redisKey = key.getRedisKey();
        Object value = RedisUtils.get(redisKey);
        if (null != value) {
            LOGGER.debug("从redis里获取KEY：{} value：{}", key, value);
            return value.toString();
        } else {
            Map<String, String> paramMap = Maps.newHashMap();
            paramMap.put("key", key.getCode());
            try {
                HttpVO httpVO = RpcHttpUtils.syncCallPost(SYSTEM_CONF_URL, paramMap);
                if (httpVO != null) {
                    JsonNode jsonNode = JacksonMapper.toNode(httpVO.getData());
                    JsonNode date = jsonNode.get("data");
                    for (JsonNode node : date) {
                        LOGGER.info("cms获取系统配置 key：{} value:{}", key.getCode(), node.toString());
                        return node.asText();
                    }
                }
            } catch (Exception e) {
                LOGGER.error("调用CMS获取系统配置错误。key：{}", key, e);
            }
            return key.getDefValue();
        }
    }
}
