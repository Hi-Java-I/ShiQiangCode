package com.drstrong.health.third.party.verify.huawei.utils;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.verify.enums.IdCardVerifyCodeEnum;
import com.drstrong.health.third.party.model.verify.huawei.response.HuaweiCloudErrorCodeEnum;
import com.drstrong.health.third.party.model.verify.huawei.response.HuaweiCloudErrorResponse;
import com.drstrong.health.third.party.model.verify.huawei.response.HuaweiCloudResponse;
import com.drstrong.health.third.party.util.ConverUtils;
import com.drstrong.health.user.enums.PatientErrorCodeEnum;
import com.huaweicloud.ivs.IVSClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author zws
 * 华为云请求工具类
 */
@Slf4j
public class HuaweiCloudRequestUtil {

    public static String execute(IVSClient ivsClient, String requestBodyStr) {
        String idcardExtentionResponse = null;
        try {
            idcardExtentionResponse = ivsClient.getIdcardExtentionResult(requestBodyStr);
            log.info("华为云二要素实名认证服务 || 响应:{}", idcardExtentionResponse);
        } catch (Exception e) {
            log.error("华为云二要素实名认证服务异常 requestBodyStr:{} ", requestBodyStr, e);
            throw new BusinessException(PatientErrorCodeEnum.ID_CARD_INFO_ERROR.getCode(), e.getMessage());
        }
        return idcardExtentionResponse;
    }

    /**
     * 身份证正反面请求参数
     */
    public static String getIdCardUpAndDownRequestBodyStr(String idCardUp, String idCardDown) {
        String uuid = LocalDateTime.now().toString();
        return "{\"meta\": { \"uuid\": \"" +
                uuid +
                "\" },\"data\": {\"req_data\": [ { \"idcard_image1\": \"" +
                idCardUp +
                "\",\"idcard_image2\": \"" +
                idCardDown +
                "\" } ] } }";
    }

    /**
     * 身份证人脸面请求参数
     */
    public static String getIdCardUpRequestBodyStr(MultipartFile idCardUpFile) {
        String uuid = LocalDateTime.now().toString();
        String idCardUp = ConverUtils.multipartFileToBase64(idCardUpFile);
        return "{\"meta\": { \"uuid\": \"" +
                uuid +
                "\" },\"data\": {\"req_data\": [ { \"idcard_image1\": \"" +
                idCardUp +
                "\" } ] } }";
    }

    /**
     * 身份证国徽面请求参数
     */
    public static String getIdCardDownRequestBodyStr(MultipartFile idCardDownFile) {
        String uuid = LocalDateTime.now().toString();
        String idCardDown = ConverUtils.multipartFileToBase64(idCardDownFile);
        return "{\"meta\": { \"uuid\": \"" +
                uuid +
                "\" },\"data\": {\"req_data\": [ { \"idcard_image2\": \"" +
                idCardDown +
                "\" } ] } }";
    }


    /**
     * 解析响应结果
     */
    public static Result<HuaweiCloudResponse.IdCard> analyseResponse(String idcardExtentionResponse) {
        HuaweiCloudErrorResponse huaweiCloudErrorResponse = null;
        try {
            huaweiCloudErrorResponse = JSONObject.parseObject(idcardExtentionResponse).toJavaObject(HuaweiCloudErrorResponse.class);
            if (Objects.nonNull(huaweiCloudErrorResponse) && Objects.nonNull(huaweiCloudErrorResponse.getErrorCode())) {
                log.error("华为云OCR失败code：{},response：{}", huaweiCloudErrorResponse.getErrorCode(), huaweiCloudErrorResponse);
                return Result.failed(HuaweiCloudErrorCodeEnum.getMessageByCode(huaweiCloudErrorResponse.getErrorCode()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        //解析响应结果
        Boolean success = false;
        HuaweiCloudResponse huaweiCloudResponse = null;
        String errorMsg = "未知";
        String verificationCode = IdCardVerifyCodeEnum.VERIFIED_SUCCESS.getCode();
        if (!StringUtils.isEmpty(idcardExtentionResponse)) {
            if (JSONObject.parseObject(idcardExtentionResponse) != null
                    && JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result") != null
                    && JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result").getJSONArray("resp_data") != null
                    && JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result").getJSONArray("resp_data").getJSONObject(0) != null
            ) {
                JSONObject jsonObject = JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result").getJSONArray("resp_data").getJSONObject(0);
                huaweiCloudResponse = jsonObject.toJavaObject(HuaweiCloudResponse.class);
                log.info("解析华为云response:{}", huaweiCloudResponse);
                verificationCode = huaweiCloudResponse.getVerificationCode();
                if (verificationCode == null) {
                    success = false;
                    errorMsg = "认证不通过";
                } else if (verificationCode.equals(IdCardVerifyCodeEnum.VERIFIED_SUCCESS.getCode())) {
                    success = true;
                } else if (verificationCode.equals(IdCardVerifyCodeEnum.ID_CARD_VERIFY_ERROR.getCode())) {
                    success = false;
                    errorMsg = IdCardVerifyCodeEnum.ID_CARD_VERIFY_ERROR.getMessage();
                } else if (verificationCode.equals(IdCardVerifyCodeEnum.ID_FACE_MISMATCH.getCode())) {
                    success = false;
                    errorMsg = IdCardVerifyCodeEnum.ID_FACE_MISMATCH.getMessage();
                } else if (verificationCode.equals(IdCardVerifyCodeEnum.FACE_IMAGE_FORMAT_ERROR.getCode())) {
                    success = false;
                    errorMsg = IdCardVerifyCodeEnum.FACE_IMAGE_FORMAT_ERROR.getMessage();
                } else if (verificationCode.equals(IdCardVerifyCodeEnum.FACE_IMAGE_ERROR.getCode())) {
                    success = false;
                    errorMsg = IdCardVerifyCodeEnum.FACE_IMAGE_ERROR.getMessage();
                } else if (verificationCode.equals(IdCardVerifyCodeEnum.FACE_IMAGE_NOT_EXIST.getCode())) {
                    success = false;
                    errorMsg = IdCardVerifyCodeEnum.FACE_IMAGE_NOT_EXIST.getMessage();
                } else if (verificationCode.equals(IdCardVerifyCodeEnum.VERIFY_CENTER_MISMATCH.getCode())) {
                    success = false;
                    errorMsg = IdCardVerifyCodeEnum.VERIFY_CENTER_MISMATCH.getMessage();
                } else {
                    success = false;
                    errorMsg = "认证不通过";
                }
            }
        }
        List<HuaweiCloudResponse.IdCard> idcardResult = huaweiCloudResponse.getIdcardResult();
        HuaweiCloudResponse.IdCard idCard = new HuaweiCloudResponse.IdCard();
        if (CollectionUtil.isNotEmpty(idcardResult)) {
            idCard = idcardResult.get(0);
        }
        if (!success) {
            Result<HuaweiCloudResponse.IdCard> failed = Result.failed(idCard, errorMsg);
            failed.code(verificationCode);
            return failed;
        }
        return Result.success(idCard);
    }
}
