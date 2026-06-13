package com.drstrong.health.user.enums;

import com.drstrong.health.common.enums.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * @author zkp
 */

@Getter
@AllArgsConstructor
public enum PatientErrorCodeEnum implements IBaseResult {
    PATIENT_NOT_EXIT("20001", "患者不存在"),
    PATIENT_ACCOUNT_DISABLE("20002", "患者賬戶被禁用"),
    VERIFIED_PARAM_ERROR("20003", "实名认证参数错误"),
    ID_CARD_ERROR("20004", "身份不合法"),
    NAME_ERROR("20005", "姓名不合法"),
    ID_CARD_INFO_LIMIT("20006", "今日认证次数已达上限"),
    ID_CARD_INFO_ERROR("20007", "身份认证错误"),
    SMS_CODE_EMPTY("20008", "验证码为空"),
    SMS_CODE_ERROR("20009", "验证码错误"),
    SMS_CODE_EXPIRED("20010", "验证码过期"),
    SURVEY_PARAM_ERROR("20011", "随访问卷参数有误"),
    FEEDBACK_PARAM_ERROR("20012", "患者意见反馈参数有误"),
    ALREADY_VERIFIED("20013", "已实名认证"),

    ;

    private final String code;
    private final String message;
}
