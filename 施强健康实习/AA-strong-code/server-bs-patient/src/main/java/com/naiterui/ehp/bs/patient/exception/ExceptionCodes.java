package com.naiterui.ehp.bs.patient.exception;

import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;

/**
 * 患者异常
 * 范围：1302xxxx(维护后四位)
 * 规则：[1-2位]大类 [3-4位]业务 [5-6位]模块 [7-8位]顺序错误码
 *
 * @author 王泽浩
 * @since 1.0.0
 */
public interface ExceptionCodes extends BaseExceptionCodes {
    /**
     * 身份证长度不够
     */
    int PATIENT_ID_CARD_TOO_SHORT = 130802;
    /**
     * 身份证不合法
     */
    int PATIENT_ID_CARD_NOT_RULE = 130803;
    /**
     * 查看的病例档案不存在
     */
    int PATIENT_CASE_FILE_NOT_EXIST = 130804;
    /**
     * 姓名不合法
     */
    int PATIENT_NAME_NOT_RULE = 130805;


    //// 130201**,咨询活动相关异常
    /**
     * 咨询活动过期
     */
    int CONSUTL_ACTIVITY_OVERTIME = 13020101;
    /**
     * 医生已不在咨询活动中
     */
    int CONSULT_ACTIVITY_NO_DOCTOR = 13020102;
    /**
     * 订单状态不正确
     */
    int CONSULT_ACTIVITY_ORDER_STATUS_ERROR = 13020103;
    /**
     * 已关注该医生
     */
    int CONSULT_ACTIVITY_PERSONAL_DOCTOR = 13020104;
    /**
     * 咨询订单已有支付成功和退款的订单(提示：已经参与过该活动)
     */
    int PATIENT_PARTICIPATE_CONSULT_ACTIVITY = 13020105;
    /**
     * 患者和医生正在会话中
     */
    int PATIENT_DOCTOR_IN_SESSION = 13020106;
    /**
     * 咨询信息限制
     */
    int CONSULT_ACTIVITY_MESSAGE_LIMIT = 13020107;
    /**
     * 咨询信息出生日期限制
     */
    int CONSULT_ACTIVITY_BIRTHDAY_LIMIT = 13020108;

    /**
     * 医患关系删除
     */
    int DOCTOR_PATIENT_RELATION_DELETE = 13020109;

    /**
     * 患者反馈失败
     */
    int PATIENT_SUGGEST_ERROR = 13020201;

    /**
     * 医患关系不存在
     */
    int PATIENT_DOCTOR_RELATION_ERROR = 13020110;

    /**
     * 患者家庭成员相关错误码：姓名输入错误
     */
    int FAMILY_NAME_ERROR = 13020301;
    /**
     * 患者家庭成员相关错误码：手机号格式错误
     */
    int FAMILY_PHONE_ERROR = 13020302;
    /**
     * 患者家庭成员相关错误码：身份证格式错误
     */
    int FAMILY_IDCARD_ERROR = 13020303;

    //场景二维码相关错误
    //获取场景二维码失败
    int SCENE_QRCODE_REQUEST_ERROR = 13020401;

    int CHECK_SUBMIT_FAILD = 13020501;

    int CHECK_SUBMIT_SUCESS = 13020502;

    int QUESTIONNAIRE_SCALE_NOT_EXISTS = 130202503;
    /**
     * 患者验证码过期
     */
    int PHONE_CODE_EXPIRE_PT = 13020601;
    /**
     * 患者验证码输入错误
     */
    int PHONE_CODE_WRONG_PT = 13020602;
    /**
     * 患者验证码获取失败
     */
    int PHONE_CODE_FAIL_PT = 13020603;

    /**
     * 身份证实名信息错误
     */
    int IDCARD_INFO_ERROR = 13020604;
    /**
     * 账户已被禁止使用
     */
    int IDCARD_INFO_PROHIBIT = 13020605;
    /**
     * 请先完成实名认证
     */
    int IDCARD_INFO_CERTIFICATION = 13020606;
    /**
     * 请先扫描医生二维码
     */
    int IDCARD_INFO_BIND_DOCTOR = 13020607;
    /**
     * 请先选择您要咨询的医生
     */
    int IDCARD_INFO_SELECT_DOCTOR = 13020608;

    /**
     * 医生信息为空
     */
    int DOCTOR_INFO_IS_NULL = 13020609;

    /**
     * 诊费发生变化
     */
    int CONSULT_CHARGE_CHANGE = 13020610;

    /*
     *待支付、进行中问诊订单不可删除
     */
    int CONSULT_ORDER_NO_DELETE = 13020611;

    /*
     *参数异常，不支持该注册类型 RegisterConstant.REGISTER_TYPE_*
     */
    int INVALID_REGISTER_TYPE = 13020612;

    /*
     *注册异常, patient表数据异常
     */
    int REGISTER_ERROR = 13020613;
}
