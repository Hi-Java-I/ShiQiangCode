package com.naiterui.ehp.bs.patient.constants;

import com.alibaba.fastjson.JSONArray;
import com.naiterui.ehp.bp.utils.event.EventUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.patient.handler.data.BizConfigEvent;
import com.naiterui.ehp.bs.wechat.utils.WeChatApiUtil;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @author gaoliangliang
 * @date 2019-07-09 17:57
 * @since 1.0.0
 */
@Getter
public enum PatientJumperEnum {


    /**
     * 问诊订单
     */
    CONSULT_ORDER("consultOrder", true, null, "/vue/dist/#/consultation"),

    /**
     * 医生列表
     */
    DOCTOR_LIST("doctorList", true, "doctortype", "/vue/dist/#/doctor-list"),

    /**
     * 医生详情
     */
    DOCTOR_DETAIL("doctorDetail", true, "doctorId", "/vue/dist/#/doctor-details/"),

    /**
     * 处方详情
     */
    RECOM_DETAIL("recomDetail", true, "recommendId", "/vue/dist/#/prescription-detail/"),


    /**
     * 辅助方详情
     */
    HEALTH_RECOMMEND("recommend", true, "recommendId", "/vue/dist/#/recommend/"),


    /**
     * 咨询记录
     */
    CHAT_HISTORY("chatHistory", true, "toId", "/vue/dist/#/chat-detail/"),

    /**
     * 我的处方
     */
    CART_LIST("cartList", true, null, "/vue/dist/#/prescription-list"),


    /**
     * 购物车
     */
    SHOP_CART("shopcart", true, null, "/vue/dist/#/shopcart"),


    /**
     * 订单列表
     */
    ORDER_LIST("orderList", true, null, "/vue/dist/#/order"),

    /**
     * 地址列表
     */
    ADDRESS_LIST("addressList", true, null, "/vue/dist/#/address?"),

    /**
     * 个人资料
     */
    PATIENT_INFO("patientInfo", true, null, "/vue/dist/#/patient-person-info"),

    /**
     * 用药计划
     */
    REMIND_PLAN("remindPlan", true, null, "/vue/dist/#/remind"),

    /**
     * 实名认证
     */
    PATIENT_AUTH("patientAuth", true, null, "vue/dist/#/authname?auth=1"),

    /**
     * 随访提醒
     */
    REVISIT_LIST("revisitList", true, "doctorId", "vue/dist/#/prescribe_list/"),

    /**
     * 用药提醒
     *//*
    DRUG_REMIND("drugRemind", true, "recomId", "vue/dist/#/medication_alarm/"),*/

    /**
     * 新版用药提醒
     */
    DRUG_REMIND("drugRemind", true, null, "vue/dist/#/remind"),

    /**
     * 咨询付费详情
     */
    PAY_CONSULT("payConsult", true, "doctorId", "/vue/dist/#/consultation/"),

    /**
     * 医生填写病历详情
     */
    MEDICAL_RECORD_DETAIL("medicalRecordDetail", true, "caseId", "/vue/dist/#/medical-detail/"),

    /**
     * 患者病历选择
     */
    PATIENT_MEDICAL_RECORD_LIST("medicalRecordList", true, "doctorId", "/vue/dist/#/medicalRecordsList/"),

    /**
     * 进入健康管家页面
     */
    PATIENT_HEALTH_STEWARD("healthSteward", true, "patientId", "/vue/dist/#/helper/"),

    /**
     * 添加病情
     */
    PATIENT_MEDICAL_RECORD_ADD("medicalRecord", true, "doctorId", "/vue/dist/#/medicalRecord/"),

    /**
     * 在线医疗免责协议详情
     */
    DISCLAIMER_DETAIL("disclaimerDetail", true, "doctorId", "vue/dist/#/serviceAgreement/"),

    /**
     * 患者问卷填写结果详情
     */
    SUVERY_RESULT("surveyResult", true, "recordId", "/vue/dist/#/questionAnswer/"),

    /**
     * 订单详情
     */
    ORDER_DETAIL("order_detail", true, "id", "/vue/dist/#/order-detail/"),

    SYSTEM("system", false, "param", "work/html/reload404.html"),

    EMPTY("empty", false, null, "work/html/reload404.html"),
    ;

    private String scene;
    private boolean vueFlag;
    private String param;
    private String uri;

    public String encodeCodeUrl(String paramValue, String code) {
        String result = this.encodeUrl(paramValue);
        return result.replaceAll("#", "?code=" + code + "#");
    }

    public String encodeUrl(String paramValue) {

        if (SYSTEM.getScene().equals(this.scene) && StringUtils.isNumeric(paramValue)) {
            EventUtil.publishEvent(new BizConfigEvent(scene, paramValue, Integer.parseInt(paramValue)));
            return ConfigUtil.getString("ehp.domain.patientH5") + "/" + this.uri;
        }

        //paramValue = StringUtils.isEmpty(paramValue) ? "" : paramValue;
        String paramStr = StringUtils.defaultString(paramValue);
        //H5 vue框架参数使用restful风格，否则使用json数组切+urlEncode

        if (!vueFlag) {
            Map<String, String> paramMap = new HashMap<String, String>() {
                private static final long serialVersionUID = 5445742798526230403L;

                {
                    if (param != null) {
                        this.put(param, StringUtils.defaultString(paramValue));
                    }
                }
            };
            paramStr = new JSONArray(Collections.singletonList(paramMap)).toJSONString();
        }
        return ConfigUtil.getString("ehp.domain.patientH5") + "/" + this.uri + paramStr;
    }

    /**
     * 健康管家url
     * @param patientId
     * @param doctorId
     * @param code 微信标识
     * @return
     */
    public String encodeHealthStewardUrl(Integer agencyId,String patientId,String doctorId,String code) {
        String result = ConfigUtil.getString("ehp.domain.patientH5") + "/" + this.uri + agencyId + "/" + patientId + "/" + doctorId;
        return result.replaceAll("#", "?code=" + code + "#");
    }

    /**
     * 没有认证
     * @param patientId
     * @param doctorId
     * @param code 微信标识
     * @return
     */
    public String encodeNoHealthStewardUrl(Integer agencyId,String code) {
        String result = ConfigUtil.getString("ehp.domain.patientH5") + "/vue/dist/#/helperinfo/" + agencyId;
        return result.replaceAll("#", "?code=" + code + "#");
    }

    public String encodeWxParamStr(String... paramValues) {
        String paramValue = paramValues != null && paramValues.length > 0 ? paramValues[0] : null;
        try {
            String paramStr = paramValue == null ? "" : WeChatApiUtil.WX_DEFAULT_PARAM_SPLIT + paramValue;
            return URLEncoder.encode(scene + paramStr, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return scene + WeChatApiUtil.WX_DEFAULT_PARAM_SPLIT + paramValue;
        }
    }

    PatientJumperEnum(String scene, boolean vueFlag, String param, String uri) {
        this.scene = scene;
        this.vueFlag = vueFlag;
        this.param = param;
        this.uri = uri;
    }

    public static PatientJumperEnum getByScene(String scene) {
        for (PatientJumperEnum jumperEnum : PatientJumperEnum.values()) {
            if (jumperEnum.getScene().equals(scene)) {
                return jumperEnum;
            }
        }
        return EMPTY;
    }

}