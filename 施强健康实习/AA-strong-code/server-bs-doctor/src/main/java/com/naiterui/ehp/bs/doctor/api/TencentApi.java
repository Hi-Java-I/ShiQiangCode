package com.naiterui.ehp.bs.doctor.api;

import com.alibaba.fastjson.JSON;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.faceid.v20180301.FaceidClient;
import com.tencentcloudapi.faceid.v20180301.models.BankCardVerificationRequest;
import com.tencentcloudapi.faceid.v20180301.models.BankCardVerificationResponse;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

/**
 * @author gaoliangliang
 * @date 2020/6/10 7:37 下午
 * @since 1.0.0
 */
@Slf4j
public class TencentApi {

    private static final int DAY_LIMIT_TIMES = 3;

    @Getter
    enum ResultCode {
        DAY_LIMIT_TIME_ERROR("999", "您当天重试次数已达到上限，请确认信息正确并于明日重试。"),

        SUCCESS("0", "认证通过"),
        FAIL("-1", "认证未通过"),

        ERROR_INFO_CARD("-5", "持卡人信息有误"),
        UNSUPPORT_PAY_CARD("-6", "未开通无卡支付"),
        MISSING_CARD("-7", "此卡被没收"),
        INVALID_CARD("-8", "无效卡号"),
        MISSING_BRANCH_CARD("-9", "此卡无对应发卡行"),
        DISINIT_CARD("-10", "该卡未初始化或睡眠卡"),
        BAN_CARD("-11", "作弊卡、吞卡"),
        LOSEED_CARD("-12", "此卡已挂失"),
        OUTDATE_CARD("-13", "该卡已过期"),
        LIMIT_CARD("-14", "受限制的卡"),
        PWDERROR_CARD("-15", "密码错误次数超限"),
        ERROR_BIZ_CARD("-16", "发卡行不支持此交易"),

        NAME_ERROR_CARD("-2", "姓名校验不通过"),
        IDCARD_ERROR_CARD("-3", "身份证号码有误"),
        CARDNO_ERROR_CARD("-4", "银行卡号码有误"),
        SYSTEM_ERROR("-17", "验证中心服务繁忙");

        private String code;
        private String desc;

        ResultCode(String code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        static ResultCode byCode(String code) {
            return Arrays.stream(ResultCode.values()).filter(resultCode -> resultCode.getCode().equals(code)).findFirst().orElse(null);
        }

        static boolean freeResult(String code) {
            return Arrays.asList(NAME_ERROR_CARD, IDCARD_ERROR_CARD, CARDNO_ERROR_CARD, SYSTEM_ERROR).contains(byCode(code));
        }

    }

    /**
     * 识别开关(默认开启)
     *
     * @return
     */
    private static boolean getSwitch() {
        Integer enable = (Integer) RedisUtil.valueOps().getObject(PropertyValueConstants.RDS_KEY_BANK_AUTH_SWITCH);
        if (enable == null) {
            return true;
        }

        return true;
    }

    private static Integer getLimitCount() {
        Integer count = (Integer) RedisUtil.valueOps().getObject(PropertyValueConstants.RDS_KEY_BANK_AUTH_LIMIT);
        if (count == null) {
            return DAY_LIMIT_TIMES;
        }
        return count;
    }

    /**
     * 设置开关
     *
     * @param enable 0:关闭(默认)，1:开启
     * @param limit  每日人脸识别次数上限(默认 {{@link #DAY_LIMIT_TIMES}})
     */
    public static void setSwitch(Integer enable, Integer limit) {
        if (enable != null) {
            RedisUtil.valueOps().set(PropertyValueConstants.RDS_KEY_BANK_AUTH_SWITCH, enable);
        }
        if (limit != null && limit > 0) {
            RedisUtil.valueOps().set(PropertyValueConstants.RDS_KEY_BANK_AUTH_LIMIT, limit);
        }
    }

    public static void bankCardVerification(Long doctorId, String bankCard, String idCard, String name) throws BusinessException {

        Long maxTime = RedisUtil.hashOps().hincrby(CommonConstant.REDIS_PRE_DR + "tencent_api_limit",
                DateUtil.getCurrentFormatDate() + "_" + doctorId, 0L);
        if (maxTime >= getLimitCount()) {
            throw new BusinessException(ExceptionCodes.BANK_CARD_INFO_ERROR, ResultCode.DAY_LIMIT_TIME_ERROR.getDesc());
        }

        Credential cred = new Credential(ConfigUtil.getString("tencent.api.SecretId"), ConfigUtil.getString("tencent.api.SecretKey"));

        BankCardVerificationRequest request = new BankCardVerificationRequest();
        request.setBankCard(bankCard);
        request.setCertType(0L);
        request.setIdCard(idCard);
        request.setName(name);

        FaceidClient faceidClient = new FaceidClient(cred, "ap-beijing");
        BankCardVerificationResponse response = null;

        try {
            response = faceidClient.BankCardVerification(request);
        } catch (TencentCloudSDKException e) {
            throw new BusinessException(ExceptionCodes.BANK_CARD_INFO_ERROR, ResultCode.SYSTEM_ERROR.getDesc());
        }

        log.info("bankCardVerification INFO ; request={},response={}", JSON.toJSONString(request), JSON.toJSONString(response));

        if (!ResultCode.freeResult(response.getResult())) {
            maxTime = RedisUtil.hashOps().hincrby(CommonConstant.REDIS_PRE_DR + "tencent_api_limit", DateUtil.getCurrentFormatDate() + "_" + doctorId, 1L);
        }

        if (ResultCode.SUCCESS.getCode().equals(response.getResult())) {
            return;
        }

        throw new BusinessException(ExceptionCodes.BANK_CARD_INFO_ERROR, StringUtils.defaultString(response.getDescription(),
                ResultCode.FAIL.getDesc()) + ",当日剩余重试次数" + (Integer.max((int) (getLimitCount() - maxTime), 0)) + "次");
    }

//    public static void main(String[] args) throws TencentCloudSDKException {
//        Credential cred = new Credential(ConfigUtil.getString("tencent.api.SecretId"), ConfigUtil.getString("tencent.api.SecretKey"));
//
//        BankCardVerificationRequest request = new BankCardVerificationRequest();
//        request.setBankCard("6217003620002869002");
//        request.setCertType(0L);
//        request.setIdCard("34062119720721401X");
//        request.setName("莫默");
//
//        FaceidClient faceidClient = new FaceidClient(cred, "ap-beijing");
//        BankCardVerificationResponse response = null;
//
//        BankCardVerificationResponse bankCardVerificationResponse = faceidClient.BankCardVerification(request);
//        System.out.println(JSON.toJSON(bankCardVerificationResponse));
//    }
}
