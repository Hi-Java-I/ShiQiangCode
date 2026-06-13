package com.naiterui.ehp.bs.patient.utils.constants;

/**
 * <字符串常量>

 * @version 2015年7月15日 上午11:37:07 by Amber
 */
public class StringConstant {
    /**
     * <积分到账通知>
     */
    public static final String SMS_POINT_NOTICE = "尊敬的%s医师，恭喜您获得大白云诊 %s分积分奖励，目前您的总积分为%s分，可提现积分为%s分，感谢您的支持与厚爱！。";

    // 诊金券提示语，临时存放，时间充裕的时候调整到配置文件
    public static final String COMPLETE_PERSONAL_GIFT = "可获得￥{0}诊金券";
    public static final String COMPLETE_CASEFILE_GIFT = "首次可获得￥{0}诊金券";
    public static final String PLACE_ORDER_GIFT = "可获得药品实际购买金额%{0}诊金券";

    public static final String ACTIVITY_KEY = "FATHERS_DAY";
    public static final String ACTIVITY_SIGN_KEY = "%$121gfds$%111?1gf!dewwew";

    public static final String FIRST_PRIZE_CODE = "000001";
    public static final String SECOND_PRIZE_CODE = "000002";
    // 图文咨询,医生获取积分短信
    public static final String SMS_MESSAGE_CONSULT_POINT_NOTICE = "【付费图文咨询】，您好!患者%s于%s向您发起了一次付费图文咨询申请，本次咨询费%s元。请您及时联系患者回复，谢谢!";

    // 患者push消息
    public static final String RESERVATION_PATIENT_SUCCESS_NOTICE = "您已成功预约了%s医生%s视频咨询，请在%s后接听%s的视频。";
    public static final String RESERVATION_PATIENT_CANCEL_NOTICE = "您取消了本次预约，您已支付的费用将退回到您的微信账号，请注意查收。";

    // 医生push消息
    public static final String RESERVATION_DOCTOR_SUCCESS_NOTICE = "您好！患者%s预约了%s的视频咨询，本次咨询费%s元。该视频服务患者不可发起，只能由您主动接通，预祝沟通愉快！";
    public static final String RESERVATION_DOCTOR_CANCEL_NOTICE = "我们在此通知您，患者%s刚才已取消其预约在%s开始的视频咨询服务！";

    public static final String RESERVATION_PATIENT_WAIT_PAY_NOTICE = "您有待支付的视频预约订单。";
    public static final String RESERVATION_PATIENT_NO_PAY_NOTICE = "您预约%s医生的视频咨询，因为超过%s分钟没有付款被自动取消。";

    // 订单描述信息
    public static final String RESERVATION_WAIT_PAY_DETAIL = "超过%s分钟未付款自动取消。";

    public static final String RESERVATION_WAIT_ADVISORY_DETAIL = "%s后与医生视频咨询请耐心等待。";

    public static final String RESERVATION_DOCTOR_CANCEL_DETAIL = "%s医生暂时不能未能接受您的视频预约，您支付的费用将退回到您的微信。";

    public static final String RESERVATION_PATIENT_CANCEL_DETAIL = "您取消了本次预约，您已支付的费用将退回到您的微信账号，请注意查收。";

    public static final String RESERVATION_DOCTOR_NO_CONNECT_VIDEO_DETAIL = "您预约的%s医生不能在约定的时间发起视频，您支付的费用将退回到您的微信。";

    public static final String RESERVATION_PATIENT_NO_CONNECT_VIDEO_DETAIL = "医生向您发起的视频邀请超时未能接通，您支付的费用将退回到您的微信。";

    public static final String RESERVATION_PATIENT_NO_PAU_DETAIL = "您预约的%s医生的视频咨询，因为您未能在预约后的%s分钟内完成支付，本次预约自动取消。";

    public static final String RESERVATION_FILISH_DETAIL = "您预约的视频咨询，%s已在约定的时间内和您视频通话。";
    public static final String ALL_SERVICE = "全部服务";
    public static final String MESSAGE_SERVICE = "在线咨询";
    public static final String VIDEO_SERVICE = "视频预约";
    public static final String PHONE_SERVICE = "电话问诊";
    public static final String REWARD_SERVICE = "道具打赏";

}
