package com.naiterui.ehp.bs.doctor.constants;

import java.math.BigDecimal;

/**
 * @author guoyongxiang
 * @date 2019-05-15 16:03
 * @since 1.0.0
 */
public class DoctorConstants {

    /**
     * 库存状态-正常
     */
    public static final Integer STOCK_STATUS_NORMAL = 1;
    /**
     * 库存状态-缺货
     */
    public static final Integer STOCK_STATUS_SHORTAGE = 0;

    /**
     * 商品状态-下架
     */
    public static final int SKU_STATUS_OFF_SALE = 0;

    /**
     * 商品状态-正常
     */
    public static final int SKU_STATUS_SALE = 1;

    /**
     * 商品默认状态-下架
     */
    public static final int SKU_STATUS_DEF = SKU_STATUS_OFF_SALE;

    /**
     * 选中状态-未选中
     */
    public static final int SKU_SELECTED_NOT = 0;
    /**
     * 选中状态-已选中
     */
    public static final int SKU_SELECTED_YES = 1;
    /**
     * 选中状态-部分选中
     */
    public static final int SKU_SELECTED_PART = 2;

    /**
     * 选中状态-默认值
     */
    public static final int SKU_SELECTED_DEF = SKU_SELECTED_YES;


    /**
     * 购车分组类型-处方
     */
    public static final int CART_GROUP_TYPE_RX = 1;
    /**
     * 购车分组类型-自选非处方
     */
    public static final int CART_GROUP_TYPE_OTC = 0;


    /**
     * 购物车-处方状态-正常
     */
    public static final int CART_RECOM_STATUS_NORMAL = 1;
    /**
     * 购物车-处方状态-无效
     */
    public static final int CART_RECOM_STATUS_INVALID = 0;

    /**
     * 默认邮费
     */
    public static final int FREIGHT_DEF = 0;

    /**
     * 患者实名认证状态-未实名
     */
    public static final int SETTLEMENT_USER_REAL_NAME_STATUS_UNPASS = 0;
    /**
     * 患者实名认证状态-已实名
     */
    public static final int SETTLEMENT_USER_REAL_NAME_STATUS_PASS = 1;

    /**
     * 是否冻结  正常
     */
    public static final int STATUS_NORMAL = 0;

    /**
     * 是否冻结  停用
     */
    public static final int STATUS_DISABLE = 1;

    /**
     * 使用内部药房
     */
    public static final Integer USE_INNER = 0;

    /**
     * 使用外部药房
     */
    public static final Integer USE_EXTERNAL = 1;

    /**
     * 使用内部药房和外部药房
     */
    public static final Integer USE_INNER_EXTERNAL = 2;

    /**
     * 提交订单前进入页面请求数据唯一标识
     */
    public static final String PREFIX_SETTLEMENTS = "prefix_settlements_";

    /**
     * 默认配送费
     */
    public static final Integer DEFAULT_FREIGHT_PRICE = 2200;
    /**
     * 默认总订单满多少包邮
     */
    public static final Integer DEFAULT_TOTAL_ORDER_SHIPPING_PRICE = 30000;

    /**
     * 默认药房、药店满多少包邮
     */
    public static final Integer DEFAULT_SHIPPING_PRICE = 8800;


    /**
     * 默认药房、药店满多少包邮
     */
    public static final Integer TEAM_LIMIT = 50;


    /**
     * 已授权签名
     */
    public static final Integer YES_AUTHORIZATION_SIGN = 1;

    /**
     * 未授权签名
     */
    public static final Integer NO_AUTHORIZATION_SIGN = 0;


    /**
     * 签名授权未提醒
     */
    public static final Integer NO_AUTHORIZATION_SIGN_REMIND = 0;

    /**
     * 签名授权已提醒
     */
    public static final Integer YES_AUTHORIZATION_SIGN_REMIND = 1;

    /**
     * 医生业务开关-开启
     */
    public static final Integer DR_BUSINESS_SWITCH_OPEN = 1;
    /**
     * 医生业务开关-关闭
     */
    public static final Integer DR_BUSINESS_SWITCH_CLOSE = 0;

    /**
     * 医生限号设置最小值（0为不限号）
     */
    public static final int REGISTER_LIMIT_MIN = 0;

    /**
     * 医生业务开关-关闭
     */
//    public static final Integer DR_BUSINESS_SWITCH_CLOSE = 0;
    /**
     * 医生限号设置最大值
     */
    public static final int REGISTER_LIMIT_MAX = 999;

    /**
     * 医生业务类型：1 药房备注  2 锦旗模块开关  3 评价模块开关 4 收益提醒开关
     */
    public static final int DR_BUSINESS_PHARMACY_REMARK = 1;
    public static final int DR_BUSINESS_PENNANT = 2;
    public static final int DR_BUSINESS_EVALUATE = 3;
    public static final int DR_BUSINESS_INCOME_REMIND = 4;

    /**
     * 医生业务类型：评价模块开关默认值：1 默认打开
     */
    public static final int DR_BUSINESS_EVALUATE_DEFAULT = 1;

    /**
     * 医生业务类型：锦旗模块开关默认值：1 默认打开
     */
    public static final int DR_BUSINESS_PENNANT_DEFAULT = 1;

    /**
     * BD评价最大分
     */
    public static final int BD_EVALUATION_MAX_SCORE = 100;

    /**
     * 健管评价最大分
     */
    public static final int DA_EVALUATION_MAX_SCORE = 100;

    /**
     * 平台附加最小评价分
     */
    public static final int PLATFORM_EVALUATION_MIN_SCORE = 0;

    /**
     * 平台附加最大评价分
     */
    public static final int PLATFORM_EVALUATION_MAX_SCORE = 99;


    /**
     * BD评价分比例
     */
    public static final BigDecimal BD_SCORE_PROPORTION = BigDecimal.valueOf(0.4);

    /**
     * 健管评价分比例
     */
    public static final BigDecimal DA_SCORE_PROPORTION = BigDecimal.valueOf(0.3);


    /**
     * 患者评价分比例
     */
    public static final BigDecimal PATIENT_SCORE_PROPORTION = BigDecimal.valueOf(0.3);

    /**
     * 医生收益消息内容
     */
    public static final String DOCTOR_INCOME_MESSAGE_CONTENT = "您的%s收益已入账！<font color='#3F64FF'><a href='{\"K\":\"doctorSunshineIncome\"}'>点这里查看吧</a></font>";

    /**
     * 医生私聊群名称
     */
    public static final String DOCTOR_DA_GROUP_NAME = "%s医生的私聊群";

    public static final String DOCTOR_DA_GROUP_WELCOME_MSG = "%s医生，欢迎来到您的云工作室。我是您的助手，将协助您做好全病程服务。";

    /**
     * 医生审核成功后医助话术1
     */
    public static final String DOCTOR_DA_GROUP_AUDITMSG="%s老师，您好！我是施强健康总部健管师，恭喜您在施强健康注册成功!\n\n我们健管团队" +
            "作为您以后的线上助手，与线下的同事一起为您的患者提供服务，协助您做好患者管理。\n\n将来我们会在患者有需求或是相对紧急的情况下与您联系，" +
            "我们的目标是希望患者满意，从而让您满意。\n\n 您也可以随时通过电话、本页面“呼叫医助”功能或者线下的同事找我们，我们的电话是95148。";
    /**
     * 医生话术1未读后医助发送话术2
     */
    public static final String DOCTOR_DA_GROUP_AGAIN_AUDITMSG="%s老师，您好！不好意思又打扰您，请您抽空看一下我们的信息，希望我们的服务" +
            "让您满意，也希望通过我们的服务让患者对您满意，谢谢";
    /**
     * 呼叫医助电话
     */
    public static final String DOCTOR_ASSISTANT_TELEPHONE="95148";

    /**
     * 创建团队入团  移除团队成员  审核通过加入团队-handleApply   审核通过加入团队  团队解散  团队成员主动退团  无需审批入团
     */
    public static final String ADD_DOCTOR_TEAM_MEMBER = "创建团队入团";
    public static final String REMOVE_DOCTOR_TEAM_MEMBER = "移除团队成员";
    public static final String TEAM_MEMBER_APPLY = "审核通过加入团队-handleApply";
    public static final String TEAM_MEMBER_APPLY_PASS = "审核通过加入团队";
    public static final String TEAM_DISMISS = "团队解散";
    public static final String TEAM_MEMBER_QUIT = "团队成员主动退团";
    public static final String TEAM_MEMBER_APPLY_NO_APPROVE = "无需审批入团";


    /**
     * url链接跳转路径
     */
    public static final String LINK_URL_COMMON = "#/teamDataDetails?dataType=%d&dateType=%d&teamId=%d";
    public static final String LINK_URL_CONSULT = "#/consultationDetails?dataType=%d&dateType=%d&doctorId=%d&teamId=%d";
    public static final String LINK_URL_RECOM = "#/prescriptionDetails?dataType=%d&dateType=%d&doctorId=%d&teamId=%d";
    public static final String LINK_URL_SCALE = "#/quesCollectionDetails?dataType=%d&dateType=%d&doctorId=%d&teamId=%d";
    public static final String LINK_URL_PATIENT_CASE = "#/caseSharingDetails?dataType=%d&dateType=%d&doctorId=%d&teamId=%d";

}
