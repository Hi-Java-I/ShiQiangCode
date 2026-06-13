package com.naiterui.ehp.bs.patient.utils.message;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;

import com.alibaba.fastjson.JSONObject;
import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.utils.StringUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PhpWXMessageConstant;

/**
 * php微信消息实现类
 *

 * @Date:2018/10/31
 * @Time:9:48
 * @Version:V1.0
 */
public class PhpWXMessage implements MessageTemplate {

    private static final Logger LOGGER = LoggerFactory.getLogger(PhpWXMessage.class);

    /**
     * 获取检查预约模板参数
     */
    public Map<String,String> getCheckMap(String data){
        JSONObject jsonObject = JSONObject.parseObject(data);
        Map<String,String> param = new HashMap<>();
        param.put("type",PhpWXMessageConstant.CHECKRESERVATION_TYPE);
        param.put("patientId",jsonObject.getString("patientId"));
        param.put("orderSN",jsonObject.getString("orderSN"));
        param.put("keyword1",jsonObject.getString("checkTime"));
        param.put("keyword2",jsonObject.getString("checkItem"));
        param.put("keyword3",jsonObject.getString("checkAddress"));
        param.put("key", StringUtil.getPatientWeixinKey(PhpWXMessageConstant.CHECKRESERVATION_KEY));
        return param;
    }

    /**
     * 获得文本消息参数
     * @param data
     * @return
     */
    public Map<String,String> getTextMap(String data){
        JSONObject jsonObject = JSONObject.parseObject(data);
        Map<String,String> param = new HashMap<>();
        param.put("type",Integer.toString(PhpWXMessageConstant.TEXT_CUSTOMER));
        param.put("openId",jsonObject.getString("openId"));
        param.put("text",jsonObject.getString("text"));
        return param;
    }
    /**
     * 获得图文消息参数
     * @param data
     * @return
     */
    public Map<String,String> getDrOrderMap(String data){
        JSONObject jsonObject = JSONObject.parseObject(data);
        Map<String,String> param = new HashMap<>();
        param.put("type",Integer.toString(PhpWXMessageConstant.DOCTOR_ORDER));
        param.put("openId",jsonObject.getString("openId"));
        param.put("moban",jsonObject.getString("moban"));
        return param;
    }
    /**
     * 获得医嘱模板消息参数
     * @param data
     * @return
     */
    public Map<String,String> getPicTextMap(String data){
        JSONObject jsonObject = JSONObject.parseObject(data);
        Map<String,String> param = new HashMap<>();

        param.put("type",Integer.toString(PhpWXMessageConstant.PICTEXT_CUSTOMER));
        param.put("openId",jsonObject.getString("openId"));
        param.put("picText",jsonObject.getString("picText"));
        return param;
    }

    /**
     * 获取检查报告map
     * @param Data
     * @return
     */
    public Map<String,String> getReportMap(String data){
        JSONObject jsonObject = JSONObject.parseObject(data);
        Map<String,String> param = new HashMap<>();
        param.put("type",PhpWXMessageConstant.CHECKRESERVATION_TYPE);
        param.put("patientId",jsonObject.getString("patientId"));
        param.put("keyword1",jsonObject.getString("checkNum"));
        param.put("keyword2",jsonObject.getString("checkItem"));
        param.put("key", StringUtil.getPatientWeixinKey(PhpWXMessageConstant.CHECKRESERVATION_KEY));
        return param;
    }
    @Override
    public Integer send(String json,Integer templateId) {
        int status = ExceptionCodes.SUCCESS;
        Map<String,String> params = new HashMap<>();
        String url = "";
        HttpClientUtil.HttpVO resultVO = null;
        switch (templateId) {
            case PhpWXMessageConstant.CHECKRESERVATION_TEMPLATEID:
                params = getCheckMap(json);
                LOGGER.info("检查预约模板消息接口参数，[{}]",params);
                url = PhpWXMessageConstant.CHECKRESERVATION_URL;
                resultVO = HttpClientUtil.doPost(url,JSONObject.toJSONString(params));
                LOGGER.info("检查预约模板消息接口返回 resultVO，[{}]",JSONObject.toJSONString(resultVO));
                break;
            case PhpWXMessageConstant.TEXT_CUSTOMER:
                params = getTextMap(json);
                LOGGER.info("文本消息接口参数，[{}]",params);
                url = PhpWXMessageConstant.QRCODE_MESSAGE_URL;
                resultVO = HttpClientUtil.doMapParamPost(url,params);
                LOGGER.info("文本消息接口参数返回 resultVO{}",JSONObject.toJSONString(resultVO));
                break;
            case PhpWXMessageConstant.PICTEXT_CUSTOMER:
                params = getPicTextMap(json);
                LOGGER.info("图文消息接口参数，[{}]",params);
                url = PhpWXMessageConstant.QRCODE_MESSAGE_URL;
                resultVO = HttpClientUtil.doMapParamPost(url,params);
                LOGGER.info("图文消息接口参数返回 resultVO{}",JSONObject.toJSONString(resultVO));
                break;
            case PhpWXMessageConstant.DOCTOR_ORDER:
                params = getDrOrderMap(json);
                LOGGER.info("医嘱模板消息接口参数 params，[{}]",params);
                url = PhpWXMessageConstant.QRCODE_MESSAGE_URL;
                resultVO = HttpClientUtil.doMapParamPost(url,params);
                LOGGER.info("医嘱模板消息接口返回 resultVO{}",JSONObject.toJSONString(resultVO));
                break;
            case PhpWXMessageConstant.CHENCK_REPORT:
                params = getReportMap(json);
                LOGGER.info("检查报告消息接口参数，[{}]",params);
                url = PhpWXMessageConstant.CHENCK_REPORT_URL;
                resultVO = HttpClientUtil.doPost(url,JSONObject.toJSONString(params));
                LOGGER.info("检查报告消息接口返回 resultVO{}",JSONObject.toJSONString(resultVO));
                break;
            default:
                break;
        }
        return status;
    }

    @Override
    public Integer sendTemplateMessage(String json, Integer templateId) {
        return null;
    }
}
