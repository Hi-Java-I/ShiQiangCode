package com.drstrong.health.user.controller.api;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.redis.utils.RedisUtils;
import com.drstrong.health.user.config.HuaweiCloudConfigConfigurationProperties;
import com.drstrong.health.user.constants.PatientConstant;
import com.drstrong.health.user.enums.PatientErrorCodeEnum;
import com.drstrong.health.user.utils.DateUtils;
import com.huaweicloud.ivs.IVSClient;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class HuaweiCloudApi {

    @Autowired
    private HuaweiCloudConfigConfigurationProperties huaweiCloudConfigConfigurationProperties;


    private static RedisUtils redisUtils;

    @Autowired
    public void setRedisUtils(RedisUtils redisUtils) {
        HuaweiCloudApi.redisUtils = redisUtils;
    }


    @Value("${idCard.limit:3}")
    private Integer DAY_LIMIT_TIMES = 3;

    @Value("${idCard.expire:86400}")
    private Long EXPIRE_TIMES;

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

//    /**
//     * 识别开关(默认开启)
//     *
//     * @return
//     */
//    private static boolean getSwitch() {
//        Integer enable = (Integer) redisUtils.get(PatientCacheUtil.RDS_KEY_USER_AUTH_SWITCH);
//        if (enable == null) {
//            return true;
//        }
//
//        return true;
//    }
//
//    private static Integer getLimitCount() {
//        Integer count = (Integer) redisUtils.get(PatientCacheUtil.RDS_KEY_USER_AUTH_LIMIT);
//        if (count == null) {
//            return DAY_LIMIT_TIMES;
//        }
//        return count;
//    }
//
//    /**
//     * 设置开关
//     *
//     * @param enable 0:关闭(默认)，1:开启
//     * @param limit  每日人脸识别次数上限(默认 {@link #DAY_LIMIT_TIMES})
//     */
//    public static void setSwitch(Integer enable, Integer limit) {
//        if (enable != null) {
//            redisUtils.set(PatientCacheUtil.RDS_KEY_USER_AUTH_SWITCH, enable);
//        }
//        if (limit != null && limit > 0) {
//            redisUtils.set(PatientCacheUtil.RDS_KEY_USER_AUTH_LIMIT, limit);
//        }
//    }

    /**
     * 华为云身份证二要素认证
     *
     * @param patientId
     * @param idCard
     * @param name
     * @throws BusinessException
     */
    public Result idCardVerification(Long patientId, String idCard, String name) throws BusinessException {

        String key = PatientConstant.REDIS_PRE_PT + "huawei_api_limit_idcard";

        double maxTimes = redisUtils.hincr(key,
                DateUtils.getCurrentFormatDate() + "_" + patientId,
                1L);
        redisUtils.expire(key, EXPIRE_TIMES);

        if (maxTimes > DAY_LIMIT_TIMES) {
            log.error("您当日认证次数已达上限，请检查身份信息，并于明日重试");
            return Result.failed(PatientErrorCodeEnum.ID_CARD_INFO_LIMIT);
        }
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
            log.info("华为云二要素实名认证服务 patientId:{} name:{} idCard:{} ||请求参数:{} 响应:{}", patientId, name, idCard, requestBodyStr, idcardExtentionResponse);
        } catch (Exception e) {
            log.error("华为云二要素实名认证服务异常 patientId:{} name:{} idCard:{}", patientId, name, idCard, e.getMessage());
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

    public static void main(String[] args) {
        String ivsEndPoint = "https://ivs.cn-north-4.myhuaweicloud.com";
        String ak = "Q9WERZMZLRQJ8DCI1MPN";
        String sk = "SwEfkWSYTK61RoLOxY8PmrF6vrjWWDooVlEoT1gG";
        IVSClient ivsClient = new IVSClient(ivsEndPoint, ak, sk);
        String uuid = LocalDateTime.now().toString();
        String name = "夏依买尔旦•亚生";
        String idCard = "654101197705071991";
        String requestBodyStr = "{\"meta\": { \"uuid\": \"" +
                uuid +
                "\" },\"data\": {\"req_data\": [ { \"verification_name\": \"" +
                name +
                "\",\"verification_id\": \"" +
                idCard +
                "\" } ] } }";
        String idcardExtentionResponse = ivsClient.getIdcardExtentionResult(requestBodyStr);
        System.out.println(idcardExtentionResponse);

        Boolean success = false;
        if (!StringUtils.isEmpty(idcardExtentionResponse)) {
            if (JSONObject.parseObject(idcardExtentionResponse) != null
                    && JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result") != null
                    && JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result").getJSONArray("resp_data") != null
                    && JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result").getJSONArray("resp_data").getJSONObject(0) != null
                    && StringUtils.equals("valid", JSONObject.parseObject(idcardExtentionResponse).getJSONObject("result").getJSONArray("resp_data").getJSONObject(0).getString("verification_result"))
            ) {
                success = true;
            }
        }
        System.out.println("success==" + success);
    }


}
