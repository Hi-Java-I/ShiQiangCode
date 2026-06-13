package com.naiterui.ehp.bs.doctor.utils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

import com.fasterxml.jackson.databind.JsonNode;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import org.slf4j.LoggerFactory;

import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil;
import com.naiterui.ehp.bp.utils.net.HttpClientUtil.HttpVO;

/**
 * <p>Description:获取CMS端服务的接口 </p>
 *
 * @author xudong
 * @date 2017年11月27日
 * @since 1.0.0
 */
public class CmsServiceUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(CmsServiceUtil.class);
    /**
     * cms端服务地址
     */
    public static final String CMS_SERVER_URL = ConfigUtil.getString("cms.server.url");

    /**
     * #医生端调用cms端 宣教来源默认
     */
    public static final String CMS_SERVER_EDU_ORIGIN = ConfigUtil.getString("cms.server.edu.origin");

    /**
     * <p>Description: 医生端通过http调用cms端保存宣教接口</p>
     *
     * @param doctorId
     * @param eduTitle
     * @param eduUrl
     * @param eduOrigin
     *
     * @Author xudong
     * @date 2017年11月24日
     * @since 1.0.0
     */
    public static void saveEdu(Long doctorId, String eduTitle, String eduUrl) throws BusinessException {

        Map<String, String> params = new HashMap<>();
        params.put("doctorId", doctorId + "");
        params.put("eduTitle", eduTitle);
        params.put("eduUrl", eduUrl);
        String eduOrigin = CMS_SERVER_EDU_ORIGIN;
        params.put("eduOrigin", eduOrigin);
        HttpVO result = HttpClientUtil.doMapParamPost(CMS_SERVER_URL + "/inner/saveEdu", params);
        if (result != null) {
            if (null == result || 200 != result.getStatus() || StringUtils.isEmpty(result.getData())) {
                LOGGER.error("调用CMS服务 --保存宣教接口--不可用 httpStatus:" + result.getStatus() + " doctorId:" + doctorId + " eduTitle:" + eduTitle + " eduUrl:"
                                     + eduUrl);
                throw new BusinessException(ExceptionCodes.FAILED);
            } else {
                // 转化结果为json对象
                LOGGER.info("调用CMS服务 --保存宣教接口--  接口返回数据为：" + result.getData());
                String data = null;
                JsonNode node = null;
                JsonNode code = null;
                // 保存成功
                // code":0,"msg":"成功","data":null
                // 保存失败
                // code":100,"msg":"参数异常","data":null
                // 宣教已存在
                // 31236,31231

                try {
                    data = result.getData();
                    node = JacksonMapper.toNode(data);
                    code = node.get("code");
                } catch (Exception e) {
                    LOGGER.error("调用CMS服务 --保存宣教接口-- 接口返回数据转换json对象失败，返回数据：{}", result.getData(), e);
                    throw new BusinessException(ExceptionCodes.FAILED);
                }
                if (code == null) {// 如果返回的结果code不规范则发送失败
                    throw new BusinessException(ExceptionCodes.FAILED);
                }
                if (code.intValue() == ExceptionCodes.SUCCESS) {
                    LOGGER.info("调用CMS服务 -保存宣教接口宣教保存成功");
                    throw new BusinessException(ExceptionCodes.SUCCESS);
                }
                if (code.intValue() == ExceptionCodes.EDU_EXISTS || code.intValue() == ExceptionCodes.EDU_EXISTS_FOR_UPDATE) {
                    LOGGER.error("调用CMS服务 -保存宣教接口宣教已存在 接口返回数据为：" + result.getData());
                    throw new BusinessException(ExceptionCodes.EDU_EXISTS);
                }
                LOGGER.error("调用CMS服务 -保存宣教接口宣教保存失败 接口返回数据为：" + result.getData());
                throw new BusinessException(ExceptionCodes.FAILED);
            }
        } else {
            LOGGER.error("调用CMS服务 --保存宣教接口--不可用");
            throw new BusinessException(ExceptionCodes.FAILED);
        }
    }

    /**
     * 根据医生ID和标签ID判断医生是否包含此标签
     *
     * @param doctorId
     * @param labelId
     *
     * @return
     *
     * @throws BusinessException
     */
    public static Boolean drContainLabelId(Long doctorId, List<Long> labelIdList) {
        Map<String, String> params = new HashMap<>();
        params.put("doctorId", doctorId + "");
        params.put("labelIds", StringUtil.convertListToStr(labelIdList));
        HttpVO result = HttpClientUtil.doMapParamPost(CMS_SERVER_URL + "/inner/drContainLabelId", params);
        if (result != null) {
            if (null == result || 200 != result.getStatus() || StringUtils.isEmpty(result.getData())) {
                LOGGER.error("调用CMS服务 --根据医生ID和标签ID判断医生是否包含此标签接口--不可用 httpStatus:" + result.getStatus() + " doctorId:" + doctorId + " labelIdList:"
                                     + labelIdList);
                return false;
            } else {
                String resultData = null;
                JsonNode dataNode = null;
                JsonNode code = null;
                JsonNode data = null;
                boolean node = false;
                try {
                    resultData = result.getData();
                    dataNode = JacksonMapper.toNode(resultData);
                    code = dataNode.get("code");
                } catch (Exception e) {
                    LOGGER.error("调用CMS服务 --根据医生ID和标签ID判断医生是否包含此标签接口--  接口返回数据转换json对象失败，返回数据：{}" + result.getData(), e);
                    return false;
                }
                if (code == null) {// 如果返回的结果code不规范则发送失败
                    return false;
                }
                if (code.intValue() == ExceptionCodes.SUCCESS) {
                    LOGGER.info("调用CMS服务 --- 判断医生是否包含给定标签范围里的其中部分标签");
                    data = dataNode.get("data");
                    if (data == null) {
                        return false;
                    }
                    node = data.get(0).asBoolean();
                    if (node) {
                        return true;
                    }
                }
                LOGGER.info("调用CMS服务 -判断医生是否包含给定标签范围里的其中部分标签失败接口返回数据为：" + result.getData());
                return false;
            }

        } else {
            LOGGER.error("调用CMS服务 --根据医生ID和标签ID判断医生是否包含此标签接口不可用");
            return false;
        }
    }
}
