package com.naiterui.ehp.bs.doctor.exception;

import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;

/**
 * 医生服务异常码
 * 范围：1301xxxx
 *
 * @author 王泽浩
 * @since 1.0.0
 */
public interface ExceptionCodes extends BaseExceptionCodes {
    /**
     * 130101** 备案相关提示
     */
    //医师资格证证件号错误
    int PARAM_ERROR_MEDICAL_NUM = 13010101;
    //身份证号错误
    int PARAM_ERROR_ID_CARD_NUM = 13010102;
    //医师资格证版本错误
    int PARAM_ERROR_CERTIFICATE_VERSION = 13010103;
    int PARAM_ERROR_IMAGE_NUM = 13010104;

    /**
     * 医生已通过认证审核
     */
    int DOCTOR_AUDIT_ADOPT = 13010105;

    /**
     * 医生未申请缴税实名认证
     */
    int TAX_NOT_APPLY = 13010107;

    /**
     * 主治医师及以上职称需上传职称证书
     */
    int DOCTOR_RECORD_INFO_NOT_COMPLETE = 13010108;



    /**
     * 医生身份证类型
     */
    int ID_TYPE_ERROR = 13010109;


    int ID_CARD_ERROR = 13010110;

    int ID_CARD_IMAGE_ERROR = 13010111;




    /**
     * 130102** 积分列表/详情相关
     */
    /**
     * 图文咨询-线上推荐订单不存在
     */
    int ACTIVITY_CONSULT_ORDER_NOT_EXISTS = 13010200;

    // 复购提醒-通知15天过期
    int PARAM_ERROR_NOTIFY_EXPIRE = 13010301;
    // 医生认证-未上传资料
    int PARAM_ERROR_AUTH_FILE_EMPTY = 13010401;

    /**
     * 130105** 签到相关
     */
    int SIGN_UNSUPPORT_DOCTOR = 13010501;

    /**
     * 130106** 问卷调查相关
     */
    int QUESTIONNAIRE_USER_FILLED = 13010601;
    // 金数据量表详情不存在
    int QUESTIONNAIRE_SCALE_NOT_EXISTS = 13010602;

    /**
     * 复诊提醒医生--通知消息封装异常
     */
    int BUILD_REFFERALNOTICE_ERROR = 13010701;
    /**
     * 复诊提醒医生--发送消息封装异常
     */
    int SEND_REFFERALNOTICE_ERROR = 13010702;

    /**
     * 病例收集邀请通知封装异常
     */
    int BUILD_CASECOLLECT_INVITE_ERROR = 12010703;

    /**
     * 病例收集邀请通知发送异常
     */
    int SEND_CASECOLLECT_INVITE_ERROR = 12010704;

    /**
     * 病历收集成功通知封装异常
     */
    int BUILD_CASECOLLECT_SUCCESS_ERROR = 12010705;

    /**
     * 病历收集成功通知发送异常
     */
    int SEND_CASECOLLECT_SUCCESS_ERROR = 12010706;

    /**
     * 该患者已删除
     */
    int PATIENT_DELETE = 13010801;

    /**
     * 130109** CDSS活动相关
     */
    // 邀请活动未开始
    int ACTIVITY_CDSS_INVITE_NOT_START = 13010901;
    // 邀请活动已结束
    int ACTIVITY_CDSS_INVITE_ALREADY_END = 13010902;
    // 领取失败，医生已被邀请
    int ACTIVITY_CDSS_INVITE_EXISTS = 13010903;
    // 领取失败，医生已存在
    int ACTIVITY_CDSS_INVITE_DOCTOR_EXISTS = 13010904;
    // 请输入正确的手机号
    int ACTIVITY_CDSS_INVITE_PHONE_WRONG = 13010905;
    // 邀请医生不存在
    int ACTIVITY_CDSS_INVITE_DOCTOR_NOT_EXISTS = 13010906;
    // cdss系统关闭
    int ACTIVITY_CDSS_CLOSED = 13010907;

    /**
     * 130110** 医生服务-OCR相关
     */
    /**
     * OCR-APPID无效
     */
    int OCR_APPID_INVALID = 13011001;
    /**
     * OCR-调用失败
     */
    int OCR_ERROR = 13011002;
    /**
     * OCR-API 每天流量超限(次日或充值后可重试)
     */
    int OCR_API_DAILY_REQ_LIMIT_REACHED = 13011003;
    /**
     * OCR-API QPS超限额(可重试)
     */
    int OCR_API_QPS_REQ_LIMIT_REACHED = 13011004;
    /**
     * OCR-API 请求总量超限
     */
    int OCR_API_TOTAL_REQ_LIMIT_REACHED = 13011005;

    /**
     * 三方-腾讯云异常
     */
    int EXT_TENCEN_CLOUD_ERR = 13019901;

    /**
     * 医生价格服务 1313****
     */
    //serve 医生没有默认图文价格
    int CHARGE_CONSULT_DOCTOR_NOT_EXISTS = 13130001;
    //serve 医生已给患者设置图文价格
    int CHARGE_CONSULT_PATIENT_EXISTS = 13130002;
    //serve 医生默认图文价格异常
    int CHARGE_CONSULT_WRONG = 13130003;

    /**
     * 灰度诊断医生含有非标准诊断
     */
    int DOCTOR_RECOM_EXIST_CUSTOMER = 13050122;

    /**
     * 密码复杂度不合格
     */
    int PASSWORD_UNQUALIFIED = 13060100;

    /**
     * 密码失效
     */
    int PWD_EXPIRE_ERROR = 13060101;

    /**
     * 密码不可重复
     */
    int PWD_NOREPET = 13060102;

    /**
     * 登录失败异常提示
     */
    int LOGIN_FAIL_COUNT = 13060103;

    /**
     * 登录失败超过指定次数
     */
    int LOGIN_FAIL_EXCEED_COUNT = 13060104;

    /**
     * 银行卡三要素信息核实失败
     */
    int BANK_CARD_INFO_ERROR = 13060105;

    /**
     * 登录需要进行实名
     */
    int LOGIN_NEED_VERIFY_AUTH = 13060108;

    /**
     * 人脸识别未通过
     */
    int LOGIN_AUTH_FAIL = 13060109;

    /** 常用药相关 130112**  */
    /**
     * 添加常用药：药品不存在
     */
    int MEDICATION_BOX_SKU_NOT_EXIST = 13011201;
    /**
     * 药品已在该医生常用药箱里，无需重复添加
     */
    int MEDICATION_BOX_SKU_REPEAT_ADD = 13011202;
    /**
     * 该药品不存在当前医生常用药箱，不可删除
     */
    int MEDICATION_BOX_RELATION_NOT_EXIST = 13011203;

    /**
     * 计划于医生不匹配
     */
    int SURVEY_PLAN_NOT_MATCH_DOCTOR = 13011301;
    /**
     * 计划名称出现重复
     */
    int SURVEY_PLAN_NAME_REPEAT = 13011302;
    
    //随访量表相关
    /**
     * 随访量表：提示最近一周已推送过的状态码
     */
    int SURVEY_NEW_SEND_IN_WEEK_HINT = 13011401;
    /**
     * 随访量表推送记录状态错误
     */
    int SURVEY_NEW_SEND_STATUS_ERROR = 13011402;

    /**
     * 重复加入医生团队
     */
    int REPEAT_JOIN = 13011403;

    /**
     * 团队成员上限
     */
    int MEMBER_LIMIT= 13011404 ;

    /**
     * 一个人只能创建一个团队
     */
    int CREATED_TEAM= 13011405 ;


    /**
     * 无效二维码
     */
    int QR_ENABLED= 13011406 ;

    /**
     * 未认证备案通过无法使用该功能
     */

    int NO_RECORD=13011407;

    /**
     * 团队已经解散
     */
    int TEAM_DISMISS= 13011408 ;

    /**
     * 您已经申请过该团队,请等待24小时
     */
    int APPLY_REPEAT= 13011409 ;

    /**
     * 您已经申请过其他团队,请等待24小时
     */
    int APPLY_REPEAT_ELSE= 13011410 ;

    /**
     * 创建群聊失败
     */
    int CREATED_GROUP_FAIlD= 13011411 ;

    /**
     *  该医助未绑定团队群主
     */
    int NO_BIND= 13011412 ;

    /**
     * 不支持的医生团队操作
     */
    int NOT_SUPPORTED = 13011414;


    /**
     * 远程调用操作失败
     */
    int REMOTE_CALL_FAIL = 13011403;

    /**
     * 重复删除
     */
    int REPEAT_DELETE = 13011408;

    /**
     * 开启关闭医助错误
     */
    int ASSISTANT_ERROR = 13011419;

    /**
     * 130201** 合作医院相关
     * 合作医院/科室已经开启预约挂号服务
     */
    int HOSPITAL_ALREADY_START = 13020101;

}
