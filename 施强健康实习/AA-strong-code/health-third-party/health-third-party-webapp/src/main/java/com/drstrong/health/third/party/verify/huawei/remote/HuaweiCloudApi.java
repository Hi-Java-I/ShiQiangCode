package com.drstrong.health.third.party.verify.huawei.remote;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.config.HuaweiCloudConfigConfigurationProperties;
import com.drstrong.health.third.party.model.verify.huawei.response.HuaweiCloudResponse;
import com.drstrong.health.third.party.verify.huawei.utils.HuaweiCloudRequestUtil;
import com.drstrong.health.user.enums.PatientErrorCodeEnum;
import com.huaweicloud.ivs.IVSClient;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Objects;

@Slf4j
@Service
public class HuaweiCloudApi {

    @Autowired
    private HuaweiCloudConfigConfigurationProperties huaweiCloudConfigConfigurationProperties;


    @Getter
    enum ResultCode {
        DAY_LIMIT_TIME_ERROR("999", "您当日认证次数已达上限，请检查身份信息，并于明日重试。"),
        AUTH_FAIL_ERROR("998", "实名认证未通过，请检查姓名、身份证号是否填写正确，当日剩余重试次数%d次。"),

        SUCCESS("0", "姓名和身份证号一致"),
        FAIL("-1", "姓名和身份证号不一致"),

        INVALID_LENGTH("-2", "非法身份证号（长度、校验位等不正确"),
        INVALID_NAME("-3", "非法姓名（长度、格式等不正确）"),
        SERVER_ERROR("-4", "证件库服务异常"),
        NO_RECORD("-5", "证件库中无此身份证记录"),

        ;

        private String code;
        private String desc;

        ResultCode(String code, String desc) {
            this.code = code;
            this.desc = desc;
        }
    }


    /**
     * 身份证二要素认证
     *
     * @param userId
     * @param idCard
     * @param name
     * @throws BusinessException
     */
    public Result idCardVerification(Long userId, String idCard, String name) throws BusinessException {

        String ivsEndPoint = huaweiCloudConfigConfigurationProperties.getIvsEndPoint();
        String ak = huaweiCloudConfigConfigurationProperties.getAk();
        String sk = huaweiCloudConfigConfigurationProperties.getSk();
        IVSClient ivsClient = new IVSClient(ivsEndPoint, ak, sk);
        String uuid = LocalDateTime.now().toString();
        String requestBodyStr = "{\"meta\": { \"uuid\": \"" +
                uuid +
                "\" },\"data\": {\"req_data\": [ { \"verification_name\": \"" +
                name +
                "\",\"verification_id\": \"" +
                idCard +
                "\" } ] } }";
        String idcardExtentionResponse = null;
        try {
            idcardExtentionResponse = ivsClient.getIdcardExtentionResult(requestBodyStr);
            log.info("华为云二要素实名认证服务 userId:{} name:{} idCard:{} ||请求参数:{} 响应:{}", userId, name, idCard, requestBodyStr, idcardExtentionResponse);
        } catch (Exception e) {
            log.error("华为云二要素实名认证服务异常 userId:{} name:{} idCard:{}", userId, name, idCard, e.getMessage());
            throw new BusinessException(PatientErrorCodeEnum.ID_CARD_INFO_ERROR.getCode(), e.getMessage());
        }
        //解析响应结果
        Boolean success = false;
        String errorMsg = "未知";
        if (!StringUtils.isEmpty(idcardExtentionResponse)) {
            if (JSONObject.parseObject(idcardExtentionResponse) != null
                    && JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result") != null
                    && JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result").getJSONArray("resp_data") != null
                    && JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result").getJSONArray("resp_data").getJSONObject(0) != null
            ) {
                String verificationCode = JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result").getJSONArray("resp_data").getJSONObject(0).getString("verification_code");
                if (verificationCode == null) {
                    success = false;
                    errorMsg = "认证不通过";
                } else if (verificationCode.equals("1000")) {
                    success = true;
                } else if (verificationCode.equals("2001")) {
                    success = false;
                    errorMsg = "姓名与身份证号码不一致";
                } else if (verificationCode.equals("2002")) {
                    success = false;
                    errorMsg = "人脸与身份证信息不符";
                } else if (verificationCode.equals("2003")) {
                    success = false;
                    errorMsg = "人脸图像质量或格式问题";
                } else if (verificationCode.equals("2004")) {
                    success = false;
                    errorMsg = "未检测到人脸或检测到多张人脸";
                } else if (verificationCode.equals("2006")) {
                    success = false;
                    errorMsg = "证件照不存在，属于数据源问题";
                } else if (verificationCode.equals("3001")) {
                    success = false;
                    errorMsg = "认证中心数据源无此身份证信息，可能原因是被验证人正在办理户籍迁移，或者被验证人是军人或政要";
                } else {
                    success = false;
                    errorMsg = "认证不通过";
                }
            }
        }
        if (!success) {
            return Result.failed(PatientErrorCodeEnum.ID_CARD_INFO_ERROR, errorMsg);
        }
        return Result.success();
    }


    /**
     * 身份证二要素OCR认证
     *
     * @param idCardUp
     * @param idCardDown
     * @throws BusinessException
     */
    public Result<HuaweiCloudResponse.IdCard> idCardVerificationOcr(String idCardUp, String idCardDown) throws BusinessException {

        //TODO 文件大小限制
        if (Objects.isNull(idCardUp) || Objects.isNull(idCardDown)) {
            return Result.failed("请上传身份证正、反面照片");
        }

        IVSClient ivsClient = this.getIvsClient();

        //构建请求体
        String requestBodyStr = HuaweiCloudRequestUtil.getIdCardUpAndDownRequestBodyStr(idCardUp, idCardDown);

        //执行请求
        String idcardExtentionResponse = HuaweiCloudRequestUtil.execute(ivsClient, requestBodyStr);

        //解析响应结果
        return HuaweiCloudRequestUtil.analyseResponse(idcardExtentionResponse);
    }


    /**
     * 身份证头像面
     */
    public Result<HuaweiCloudResponse.IdCard> idCardVerificationOcr(MultipartFile idCardUpFile) throws BusinessException {

        //TODO 文件大小限制
        if (Objects.isNull(idCardUpFile)) {
            return Result.failed("请上传身份证面照片");
        }

        IVSClient ivsClient = this.getIvsClient();

        //构建请求体
        String requestBodyStr = HuaweiCloudRequestUtil.getIdCardUpRequestBodyStr(idCardUpFile);

        //执行请求
        String idcardExtentionResponse = HuaweiCloudRequestUtil.execute(ivsClient, requestBodyStr);

        //解析响应结果
        return HuaweiCloudRequestUtil.analyseResponse(idcardExtentionResponse);
    }

    private IVSClient getIvsClient() {
        String ivsEndPoint = huaweiCloudConfigConfigurationProperties.getIvsEndPoint();
        String ak = huaweiCloudConfigConfigurationProperties.getAk();
        String sk = huaweiCloudConfigConfigurationProperties.getSk();
        return new IVSClient(ivsEndPoint, ak, sk);
    }

}
