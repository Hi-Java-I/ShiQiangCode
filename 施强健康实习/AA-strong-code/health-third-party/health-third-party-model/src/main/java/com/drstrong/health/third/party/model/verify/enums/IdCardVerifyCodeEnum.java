package com.drstrong.health.third.party.model.verify.enums;

import com.drstrong.health.common.enums.IBaseResult;
import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum IdCardVerifyCodeEnum implements IBaseResult {
    VERIFIED_SUCCESS("1000", "认证通过"),
    ID_CARD_VERIFY_ERROR("2001", "身份校验不通过，请核对身份信息是否有误。"),
    ID_FACE_MISMATCH("2002", "人脸与身份证信息不符。"),
    FACE_IMAGE_FORMAT_ERROR("2003", "人脸图像质量或格式问题。"),
    FACE_IMAGE_ERROR("2004", "未检测到人脸或检测到多张人脸。"),
    FACE_IMAGE_NOT_EXIST("2006", "证件照不存在，属于数据源问题。"),
    VERIFY_CENTER_MISMATCH("3001", "认证中心数据源无此身份证信息，可能原因是被验证人正在办理户籍迁移，或者被验证人是军人或政要。"),


    ERROR_POPUP("4001", "服务端异常，弹窗提醒。"),
    ID_CARD_OCCUPY("4002", "该身份证已被手机号为%s的账号认证，请登录原账号或联系客服处理。"),
    ID_CARD_INFO_LIMIT("4003", "身份认证次数今日已达上限，请核实身份信息后明日再试。");

    private final String code;
    private final String message;
}