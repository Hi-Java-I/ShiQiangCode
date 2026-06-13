package com.naiterui.ehp.bs.recommend.util;



import com.naiterui.ehp.bp.constants.CommonConstant;

public class PropertyValueConstants {
    /**
     * 推荐用药处方笺前缀
     */
    public static final String MEDICATION_RECOM_SERIAL_PRE = "R";

    /**
     * 线下处方笺前缀
     */
    public static final String MEDICATION_RECOM_SERIAL_OFFLINE = "HR";

    /**
     * 健康辅助方前缀
     */
    public static final String MEDICATION_HEALTH_SERIAL_PRE = "H";

    /**
     * 推荐处方实例编号
     */
    public static final String RECOMMEND_PRESCRIPTION_SN_PRE = "T";

    /**
     * 联合处方父实例编码前缀
     */
    public static final String UNITE_PRESCRIPTION_SN_PRE = "L";

    /**
     * 普通推荐方实例编码前缀
     */
    public static final String COMBINATION_PRESCRIPTION_SN_PRE = "TJ";

    /**
     * 虚拟推荐方实例编码前缀
     */
    public static final String VIRTUAL_COMBINATION_PRESCRIPTION_SN_PRE = "XN";

    /**
     * 推荐健康检查申请前缀
     */
    public static final String EXAMINE_RECOM_SERIAL_PRE = "DC";
    /**
     * 常用药添加数
     */
    public static final String MEDIC_COMMON_ADD_NUM = CommonConstant.REDIS_PRE_DR + "medic_common_add_num_";
    /**
     * 推荐用药试用次数
     */
    public static final int MEDIC_RECOM_TRIAL_TIMES = 0;

    /**
     * 审核通过-医生帐号认证状态
     */
    public static final int DOCTOR_AUTH_STATUS_SUCCESS = 1;

    /**
     * 医生备案状态 未申请备案
     */
    public static final int DOCTOR_RECORD_STATUS_NOT_APPLY = 0;
    /**
     * 医生备案状态 备案审核中
     */
    public static final int DOCTOR_RECORD_STATUS_EXAMINEING = 1;
    /**
     * 医生备案状态 备案成功
     */
    public static final int DOCTOR_RECORD_STATUS_SUCCESS = 2;
    /**
     * 医生备案状态 备案失败
     */
    public static final int DOCTOR_RECORD_STATUS_FAIL = 3;
    /**
     * 医生备案状态 要求备案
     */
    public static final int DOCTOR_RECORD_STATUS_REQUIREMENT = 4;

    /**
     * 0：医生主动推荐；1:系统确认推荐；2：医生回复咨询
     */
    public static final int INVOKER_DOCTOR_RECOM = 0;
    /**
     * 0：医生主动推荐；1:系统确认推荐；2：医生回复咨询
     */
    public static final int INVOKER_SYSTEM_RECOM = 1;
    /**
     * 0：医生主动推荐；1:系统确认推荐；2：医生回复咨询
     */
    public static final int INVOKER_DOCTOR_ANSWER = 2;

    /**
     * 备案医院ID-银川(该ID为数据库配置：)
     */
    public static final Integer RECORD_HOSPITAL_YINCHUAN = 2;

    /**病历数据收集：平台固定补贴金额**/

    /**
     * 待系统自动处理 会话_求药单 缓存：<code>IM_REQUIRE_ACTION</code>
     */
    public static final String IM_REQUIRE_ACTION = "naiterui_im|require_action_";

    /**
     * crm推荐信息同步
     */
    public static final String REDIS_CRM_SYNC_RECOM = CommonConstant.REDIS_PRE_RECOM + "crm_sync_recom_";

    /**
     * rdeis key : 医生推荐记录-用药详情的药品提成比例 不限时
     */

    public static String getRequireCacheKey(Long requireId) {
        return IM_REQUIRE_ACTION + requireId;
    }
    
    /** 订单状态--未完成 */
    public static final int ORDER_NOT_FINISHED = 0;
    /** 订单状态--已经完成 */
    public static final int ORDER_FINISHED = 1;
    /** 订单状态--待付款 */
    public static final int ORDER_STATUS_WAIT_PAYMENT = 1;
    /** 订单状态--待审核 */
    public static final int ORDER_STATUS_WAIT_AUDIT = 2;
    /** 订单状态--已取消 */
    public static final int ORDER_STATUS_CANCEL = 8;

    /** 抓取状态-待处理 */
    public static final int FETCH_STATUS_PENDING = 1;
    /** 抓取状态-处理中 */
    public static final int FETCH_STATUS_PROCESSING = 2;
    /** 抓取状态-已完成 */
    public static final int FETCH_STATUS_FINISHED = 3;

    /** 服务类型-图文 */
    public static final int CHARGE_TYPE_CHAT = 1;
    /** 服务类型-语音 */
    public static final int CHARGE_TYPE_AUDIO = 2;
    /** 服务类型-视频 */
    public static final int CHARGE_TYPE_VEDIO = 4;

    /** 服务状态-开启(可预约) */
    public static final int RESERVE_STATUS_ON = 0;
    /** 服务状态-关闭(已预约) */
    public static final int RESERVE_STATUS_OFF = 1;

    /** 邀请类型-代表 */
    public static final int INVITER_TYPE_BS = 0;
    /** 邀请类型-医生 */
    public static final int INVITER_TYPE_DR = 1;
    
    /** 利润时间类型-昨天 */
    public static final int PROFIT_TIME_DAY = 0;
    /** 利润时间类型-上月*/
    public static final int PROFIT_TIME_MONTH = 1;
    /** 利润时间类型-全部*/
    public static final int PROFIT_TIME_ALL = 2;

    /**
     * 已授权签名
     */
    public static final Integer YES_AUTHORIZATION_SIGN = 1;

    /**
     * 未授权签名
     */
    public static final Integer NO_AUTHORIZATION_SIGN = 0;

    /** 利润商品key*/
    public static final String PROFIT_PRODUCT_KEY = CommonConstant.REDIS_PRE_BS + "profit_product";
    /** 利润订单key*/
    public static final String PROFIT_ORDER_KEY = CommonConstant.REDIS_PRE_PS + "profit_order";
    /** 利润索引版本号key */
    public static final String PROFIT_INDEX_VERSION_KEY = "naiterui-search|doctor-profit";
    /** redis key 药品适应症关键词 */
    public static final String REDIS_MEDIC_DIAGNOSIS_KEY = "naiterui-search|medic_diagnosis";
    /** redis key-标准诊断 */
    public static final String REDIS_DIAGNOSIS_STANDARD_KEY = "naiterui-search|diagnosis_standard";
    
}
