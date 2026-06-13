package com.naiterui.ehp.bs.patient.utils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.naiterui.ehp.bp.domain.scale.ScaleRecord;
import com.naiterui.ehp.bp.domain.scale.ScaleTemplate;
import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;

public class ScaleUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScaleUtil.class);

    private static final String POST_KEY_PRFIX = "viagra";
    private static final String POST_WEIXIN_TYEP = "javaviagra";
    private static final int WEIXIN_SEND_DELAY = 3;

    /**
     * 推送患者微信量表提醒
     * @param doctorId
     * @param patientId
     * @param scaleId
     * @param type
     */
    public static void sendPtScaleRemind(Long doctorId, Long patientId, String openId, Long scaleId, int type) {

        String content = "";
        switch (type) {
            case ScaleTemplate.TEMPLATE_TYPE_MOUTHTEST:
                content = ScaleTemplate.TEMPLATE_TYPE_MOUTHTEST_DESC;
                break;
            case ScaleTemplate.TEMPLATE_TYPE_USINGCHECK:
                content = ScaleTemplate.TEMPLATE_TYPE_USINGCHECK_DESC;
                break;
            case ScaleTemplate.TEMPLATE_TYPE_WEEKTEST:
                content = ScaleTemplate.TEMPLATE_TYPE_WEEKTEST_DESC;
                break;
            default:
                break;
        }

        Map<String, String> paramMap = new HashMap<String, String>();
        paramMap.put("type", POST_WEIXIN_TYEP);
        paramMap.put("msgtype", type + "");
        paramMap.put("doctorId", doctorId.toString());
        paramMap.put("patientId", patientId.toString());
        paramMap.put("openId", openId);
        paramMap.put("scaleId", scaleId.toString());
        paramMap.put("content", content);
        paramMap.put("key", getPostKey());

        ThreadPoolUtil.execute(()->{
            try {
                TimeUnit.SECONDS.sleep(WEIXIN_SEND_DELAY);
                String requestBody = JacksonMapper.toJson(paramMap);
                HttpClientUtil.doPost(ConfigKeyUtil.getString("scale.weixin.url"), requestBody);
            } catch (Exception e) {
                LOGGER.error("[量表微信推送]sendPtScaleRemind ERROR；params={}",paramMap.toString(), e);
            }
        });
    }

    public static void sendDrScaleRemind(ScaleRecord scaleRecord, Integer type) {

        String title = "";
        switch (type) {
            case ScaleTemplate.TEMPLATE_TYPE_MOUTHTEST:
                title = ScaleTemplate.TEMPLATE_TYPE_MOUTHTEST_TITLE;
                break;
            case ScaleTemplate.TEMPLATE_TYPE_USINGCHECK:
                title = ScaleTemplate.TEMPLATE_TYPE_USINGCHECK_TEILE;
                break;
            case ScaleTemplate.TEMPLATE_TYPE_WEEKTEST:
                title = ScaleTemplate.TEMPLATE_TYPE_WEEKTEST_TITLE;
                break;
            default:
                break;
        }

        Map<String, String> paramMap = new HashMap<String, String>();
        paramMap.put("doctorId", scaleRecord.getDoctorId().toString());
        paramMap.put("paitentId", scaleRecord.getPatientId().toString());
        paramMap.put("scaleId", scaleRecord.getId().toString());
        paramMap.put("point", scaleRecord.getPoint().toString());
        paramMap.put("type", type.toString());
        paramMap.put("title", title);
        HttpClientUtil.doMapParamPost(ConfigKeyUtil.getString("scale.remind.url"), paramMap);

    }

    public static String genScalePointDesc(int scalePoint) {
        return PointDescEnum.getDescByPoint(scalePoint);
    }

    /**
     * 推送患者微信量表未填写提醒
     * @param doctorId
     * @param patientId
     * @param scaleId
     * @param type
     */
    public static void sendPtFillRemind(Long doctorId, Long patientId, String openId, Long scaleId, Integer type) {

        String content = "";
        int postWeixinType = type;
        switch (type) {
            case ScaleTemplate.TEMPLATE_TYPE_MOUTHTEST:
                // 微信处理兼容，未填写提醒服用量表提醒接口，使用模板消息2或3.
                content = ScaleTemplate.TEMPLATE_TYPE_MOUTHTEST_REMIND;
                postWeixinType = ScaleTemplate.TEMPLATE_TYPE_WEEKTEST;
                break;
            case ScaleTemplate.TEMPLATE_TYPE_USINGCHECK:
                content = ScaleTemplate.TEMPLATE_TYPE_NORMAL_REMIND;
                break;
            case ScaleTemplate.TEMPLATE_TYPE_WEEKTEST:
                content = ScaleTemplate.TEMPLATE_TYPE_NORMAL_REMIND;
                break;
            default:
                break;
        }

        Map<String, String> paramMap = new HashMap<String, String>();
        paramMap.put("type", POST_WEIXIN_TYEP);
        paramMap.put("msgtype", postWeixinType + "");
        paramMap.put("doctorId", doctorId.toString());
        paramMap.put("patientId", patientId.toString());
        paramMap.put("openId", openId);
        paramMap.put("scaleId", scaleId.toString());
        paramMap.put("content", content);
        paramMap.put("key", getPostKey());
        try {
            String requestBody = JacksonMapper.toJson(paramMap);
            HttpClientUtil.doPost(ConfigKeyUtil.getString("scale.weixin.url"), requestBody);
        } catch (JsonProcessingException e) {
            LOGGER.error("[量表未填写微信推送]sendPtScaleRemind ERROR；", e);
        }
    }

    enum PointDescEnum {
        SERIOUS ("重度勃起功能障碍", 0, 7),
        ODERATE ("中度勃起功能障碍", 8, 11),
        MILD ("轻度勃起功能障碍", 12, 21),
        NONE ("未患勃起功能障碍", 22, 29);

        final String desc;
        final int min;
        final int max;

        public String getDesc() {
            return this.desc;
        }

        public int getMax() {
            return this.max;
        }

        public int getMin() {
            return this.min;
        }

        /**
         * 构造函数
         * @param desc
         * @param max
         * @param min
         */
        PointDescEnum(String desc, int min, int max) {
            this.desc = desc;
            this.min = min;
            this.max = max;
        }

        static String getDescByPoint(int point) {
            PointDescEnum[] totalEnums = PointDescEnum.class.getEnumConstants();
            for (PointDescEnum tempEnum : totalEnums) {
                if (point >= tempEnum.getMin() && point <= tempEnum.getMax()) {
                    return tempEnum.getDesc();
                }
            }
            return "";
        }
    }

    private static String getPostKey() {
        String timeStr = DateUtil.convertDate(new Date()).getTime() / 1000 + "";
        String result = POST_KEY_PRFIX + timeStr;
        return MD5.md5(result);
    }

    /**
     * 辉瑞业务是否生效
     * ScaleUtil.isPfizerAvailable()
     * @Author mudou
     * @Date 2017年7月27日
     * @since 2.9.0
     * @return
     */
    public static boolean isPfizerAvailable(String overdueTime) {

        boolean available = false;

        if (StringUtils.isNotBlank(overdueTime)) {
            Date overdue = DateUtil.parseStrToDateTime(overdueTime);
            available = null != overdue && overdue.compareTo(new Date()) >= 0;
        }
        return available;
    }

}
