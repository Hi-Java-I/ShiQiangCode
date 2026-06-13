package com.naiterui.ehp.bs.patient.utils.constants;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.ConsultBill;
import com.naiterui.ehp.bp.domain.ConsultSession;
import com.naiterui.ehp.bp.domain.PatientAccountHistory;

/**
 * 患者端常量

 * @version 2015年6月22日 下午10:49:37 by Amber
 */
public class PatientConstant extends CommonConstant {
    // ------------------------ 性别 ------------------------//
    public static final String GENDER_MALE = "男";
    public static final String GENDER_FEMALE = "女";
    //男
    public static final String GENDER_MALE_M = "M";
    //女
    public static final String GENDER_FEMALE_F = "F";

    // ------------------------ 患者医生关系 -------------------------//

    /**
     * 无关系
     */
    public static final int RELATIONN_TYPE_NULL = -1;

    /**
     * 绑定私人医生
     */
    public static final int RELATIONN_TYPE_PERSONAL = 0;

    /**
     * 关注
     */
    public static final int RELATIONN_TYPE_ATTEND = 1;

    // -----------------评价等级----------------//

    /**
     * 好评
     */
    public static final int COMMENT_LEVEL_GOOD = 1;
    /**
     * 一般
     */
    public static final int COMMENT_LEVEL_NORMAL = 2;
    /**
     * 差评
     */
    public static final int COMMENT_LEVEL_BAD = 3;

    // ---------------------档案状态-----------------------//

    /**
     * 无
     */
    public static final int DOCUMENT_NOT_HAVE = 0;
    /**
     * 有
     */
    public static final int DOCUMENT_HAVE = 1;

    // -----------------------短信类型----------------------//

    /**
     * <短信验证码-添加手机号>
     */
    public static final int SMS_PHONE_ADD = 0;
    /**
     * <短信验证码-修改手机号>
     */
    public static final int SMS_PHONE_CHANGE = 1;

    /**
     * <验证码单日上限：10条>
     */
    public static final int SMS_DAY_MAX = 10;

    /**
     * <验证码频率，60秒>
     */
    public static final int SMS_FREQUENCY = 60;

    // ---------------------------家族成员---------------------------//

    /**
     * 父亲
     */
    public static final int FAMILY_MEMBER_FATHER = 0;
    /**
     * 母亲
     */
    public static final int FAMILY_MEMBER_MOTHER = 1;
    /**
     * 兄弟姐妹
     */
    public static final int FAMILY_MEMBER_BROTHER = 2;
    /**
     * 儿女
     */
    public static final int FAMILY_MEMBER_CHILDREN = 3;

    // ------------------------医生出诊时间-------------------------//
    public static final int WEEK_1 = 1;
    public static final int WEEK_2 = 2;
    public static final int WEEK_3 = 3;
    public static final int WEEK_4 = 4;
    public static final int WEEK_5 = 5;
    public static final int WEEK_6 = 6;
    public static final int WEEK_7 = 7;
    public static final Map<Integer, String> WEEKS = Collections.unmodifiableMap(new HashMap<Integer, String>() {
        {
            this.put(WEEK_1, "周一");
            this.put(WEEK_2, "周二");
            this.put(WEEK_3, "周三");
            this.put(WEEK_4, "周四");
            this.put(WEEK_5, "周五");
            this.put(WEEK_6, "周六");
            this.put(WEEK_7, "周日");
        }
    });

    public static final String AM = "上午";
    public static final String PM = "下午";
    public static final String NIGHT = "晚上";

    // -------------------------私人医生绑定通知地址------------------------------//
    public static final String NEW_PERSONAL_NOTICE = "new.personal.notice";

    // ----------------------------积分----------------------------//
    public static final int DOCTOR_POINT_TYPE_PRAISE = 5;
    public static final int DOCTOR_POINT_TYPE_NEW_PERSONAL = 7;

    public static final Map<Integer, String> POINT_NAMES = new HashMap<>();
    static {
        POINT_NAMES.put(DOCTOR_POINT_TYPE_PRAISE, "好评积分");
        POINT_NAMES.put(DOCTOR_POINT_TYPE_NEW_PERSONAL, "邀请患者");
    }
    /** 积分状态-可提现 */
    public static final int POINT_STATUS_VALID = 1;
    /** 积分状态-锁定 */
    public static final int POINT_STATUS_INVALID = 0;

    // -----------------------------Inviter Type----------------------------//

    /**
     * 商务代表
     */
    public static final int INVITER_TYPE_BUSINESS = 0;
    /**
     * 医生
     */
    public static final int INVITER_TYPE_DOCTOR = 1;

    // ----------------------------格式化异常-------------------------------//
    public static final String HAVE_BINDED_DOCTOR = "您已经扫描过%s医生了，请在问医生找到我立即咨询。";

    // -----------------------------消息类型-------------------------------//
    /**
     * 文本
     */
    public static final int MESSAGE_TYPE_TEXT = 1;
    /**
     * 链接
     */
    public static final int MESSAGE_TYPE_HYPERLINK = 32;

    // --------------------------- 积分 ---------------------------- //
    /**
     * 兑换比例 10积分1元
     */
    public static final int POINT_EXCHANE_UNIT = 10;

    // ----------------------- 病历档案相关 -----------------------//
    /**
     * 病例档案列表页默认图片数量
     */
    public static final int CASE_LIST_IMG_SIZE = 4;

    /**
     * 医嘱图片：<code>CASE_IMG_TYPE_ADVICE</code>
     */
    public static final int CASE_IMG_TYPE_ADVICE = 0;
    /**
     * 处方单图片：<code>CASE_IMG_TYPE_PRESCRIPTION</code>
     */
    public static final int CASE_IMG_TYPE_PRESCRIPTION = 1;
    /**
     * 检验单图片：<code>CASE_IMG_TYPE_CHECK</code>
     */
    public static final int CASE_IMG_TYPE_CHECK = 2;

    // ----------------------- 取消关注状态 ------------------------ //
    /**
     * 取消关注状态：未知：<code>CANCEL_STATUS_UNKONWN</code>
     */
    public static final int CANCEL_STATUS_UNKONWN = 0;
    /**
     * 取消关注状态：未取消：<code>CANCEL_STATUS_NO</code>
     */
    public static final int CANCEL_STATUS_NO = 1;
    /**
     * 取消关注状态：已取消：<code>CANCEL_STATUS_YES</code>
     */
    public static final int CANCEL_STATUS_YES = 2;

    // ---------------------- 注册来源 ----------------------------------//
    /**
     * 患者注册来源：未知：<code>REGIST_SOURCE_UNKONWN</code>
     */
    public static final int REGIST_SOURCE_UNKONWN = 0;
    /**
     * 患者注册来源：自主注册<code>REGIST_SOURCE_SELF</code>
     */
    public static final int REGIST_SOURCE_SELF = 1;
    /**
     * 患者注册来源：推荐注册<code>REGIST_SOURCE_RECOM</code>
     */
    public static final int REGIST_SOURCE_RECOM = 2;
    /**
     * 患者注册来源：DM引流<code>REGIST_SOURCE_DM</code>
     */
    public static final int REGIST_SOURCE_DM = 3;
    /**
     * 患者注册来源：咨询活动
     */
    public static final int REGIST_SOURCE_CONSULT_ACTIVITY = 4;

    // --------------------- 默认赠送诊金金额 ----------------------------//
    // 诊金单位
    public static final int ACCOUNT_UNIT = 100;
    // 手机号诊金 单位：分
    public static final int GIFT_COMPLETE_PERSONAL = 2000;
    // 病历档案诊金 单位：分
    public static final int GIFT_COMPLETE_CASEFILE = 2000;
    // 百分比
    public static final int PLACE_ORDER_GIFT = 10;

    // 一星
    public static final int STARS_LEVEL_1 = 1;
    // 二星
    public static final int STARS_LEVEL_2 = 2;
    // 三星
    public static final int STARS_LEVEL_3 = 3;
    // 四星
    public static final int STARS_LEVEL_4 = 4;
    // 五星
    public static final int STARS_LEVEL_5 = 5;
    /**
     * 评价星级别描述：<code>STARS_DESC</code>
     */
    public static final List<String> STARS_DESC = Collections
            .unmodifiableList(Arrays.asList("完全没有帮助", "感觉不专业帮助不大", "回复不够及时，意见有帮助", "回复速度能接受，意见专业能够解决问题", "回复及时意见专业很有帮助"));

    // 支付奖励
    public static final int GIFT_FOR_PAY_CONSULT = 500;
    // 扫码注册奖励
    public static final int GIFT_FOR_REGIST = 6000;

    public static final Map<Integer, String> INCOME_PT_DESC_MAP = Collections.unmodifiableMap(new HashMap<Integer, String>() {
        {
            this.put(PatientAccountHistory.INCOME_CAUSE_RECHARGE, "充值");
            this.put(PatientAccountHistory.INCOME_CAUSE_REGIST, "注册奖励");
            this.put(PatientAccountHistory.INCOME_CAUSE_BIND_PHONE, "首次验证手机号码");
            this.put(PatientAccountHistory.INCOME_CAUSE_CASE_FILE, "首次上传病例档案");
            this.put(PatientAccountHistory.INCOME_CAUSE_ORDER, "订单完成奖励");
            this.put(PatientAccountHistory.INCOME_CAUSE_PAY, "支付%s医生的咨询诊金时返现");
        }
    });

    /**
     * 问诊记录状态：<code>CONSULT_STATUS_MAP</code>
     */
    public static final Map<Integer, String> CONSULT_STATUS_MAP = Collections.unmodifiableMap(new HashMap<Integer, String>() {
        {
            this.put(ConsultBill.PAY_STATUS_NO_PAID, "未支付");
            this.put(ConsultBill.PAY_STATUS_PAID, "已完成");
        }
    });

    /**
     * 问诊评价状态：<code>CONSULT_COMMENT_STATUS_MAP</code>
     */
    public static final Map<Integer, String> CONSULT_COMMENT_STATUS_MAP = Collections.unmodifiableMap(new HashMap<Integer, String>() {
        {
            this.put(ConsultSession.HAVE_COMMENT, "已完成评价");
            this.put(ConsultSession.HAVE_NOT_COMMENT, "未评价");
        }
    });

    public static final Map<Long, String> TIME_MINUTE_MAP = Collections.unmodifiableMap(new LinkedHashMap<Long, String>() {
        {
            this.put(2 * 365 * 24 * 60L, "很久以前");
            this.put(365 * 24 * 60L, "去年");
            this.put(30 * 24 * 60L, "今年");
            this.put(7 * 24 * 60L, "本月");
            this.put(24 * 60L, "本周");
            this.put(60L, "今天");
            this.put(0L, "刚刚");
        }
    });
    public static final Integer TYPE_HOT_VALUE = 0;

    /**
     * 微信支付商品名称：<code>PAY_DESC_WEIXIN</code>
     */
    public static final String PAY_DESC_WEIXIN = "%s医生的咨询诊金";

    public static final String FIRST_PRIZE_NUM = "first_prize_num";
    public static final String SECOND_PRIZE_NUM = "second_prize_num";

    public static final String FIRST_PRIZE_CODE = "000001";
    public static final String SECOND_PRIZE_CODE = "000002";

    public static final String ACTIVITY_START_TIME = "activity_start_time";
    public static final String ACTIVITY_END_TIME = "activity_end_time";
    /**
     * 医生评价状态
     */
    // 无效
    public static final int COMMENT_INVALID_STATUS = 1;
    // 待审核
    public static final int COMMENT_PENDING_AUDIT_STAUTS = 2;
    // 审核通过
    public static final int COMMENT_AUDIT_PASS_STATUS = 3;
    // 审核不通过
    public static final int COMMENT_AUDIT_NO_PASS_STATUS = 4;

    /**
     * 打赏状态
     */
    // 无效
    public static final int REWARD_INVALID_STATUS = 1;
    // 有效
    public static final int REWARD_EFFECTIVE_STAUTS = 2;

    /**
     * 回调返回
     */
    public static final String SUCCESS = "SUCCESS";
    public static final String FAIL = "FAIL";

    public static final String REWARD_IMG_DOMAIN = "reward.img.domain";
    public static final String IMG_FILE_URL = "img.file.url";

    public static final String ASSETS_FILE_URL_SUFF = "assets.file.url";
    public static final String PATIENT_FILE_URL = "patient.file.url";

    // CRM同步配置
    public static final String SYN_CRM_MD5_SAND = "syn.crm.md5.sand";
    public static final String SYN_CRM_ORDER_URL = "syn.crm.order.url";

    // TASK任务地址
    public static final String TASK_NO_PAY_URL = "task.no.pay.url";
    public static final String TASK_NO_REQ_URL = "task.no.req.url";
    public static final String TASK_REQ_URL = "task.req.url";
    public static final String TASK_SCHEDULE_HOST = "schedule.host.url";

    public static final String RESERVATION_ORDER_PAY_OUT_TIME = "reservation.order.pay.out.time";
    public static final String RESERVATION_ORDER_START_OUT_TIME = "reservation.order.start.out.time";

    public static final String DOCTOR_DETAILS_RESERVE_URL = "doctor.details.reserve.url";

    public static final String SYN_DOCTOR_RESERVE_URL = "syn.doctor.reserve.url";

    /**
     * redis中存储的软件版本值
     * iphone平台中的客户端版本控制
     * 根据客户端版本判断客户端是否需要显示登录输入框
     */
    public static final String INPUT_BOX_DISPLAY_OR_NOT_VERSION = CommonConstant.REDIS_PRE_PT + "version";
    /** 设备号前缀 */
    public static final String DR_DSN = CommonConstant.REDIS_PRE_DR + "device_sn_";

    public static final String SYN_B2C_REGISTER_URL = "syn.b2c.register.url";

    /**
     * 新版b2c领券地址：<code>B2C_COUPON_RECIVE_URL</code>
     */
    public static final String B2C_COUPON_RECIVE_URL = "b2c.coupon.recive.url";

    public static final Integer CITY_ID = 6;
    public static final Integer SECOND_CITY_ID = 76;
    public static final Integer DEPART_ID = 1;
    public static final Integer SECOND_DEPART_ID = 1;

    /**
     * cms获取自动回复列表接口
     */

    public static final String CMS_ATTENTION_REPLY = "cms.attention.reply.url";
    /**
     * pc互联网医院中，上传图片和发送消息
     */
    public static final String PC_IM_UPLOAD_FILE_URL = "pc.im.upload.url";
    public static final String PC_IM_SEND_MSG_URL = "im.msg.url";

    // ---------------------- 患者绑定医生二维码来源 ----------------------------------//
    /**
     * 患者注册来源：未知：<code>REGIST_SOURCE_UNKONWN</code>
     */
    public static final int PERSONAL_SOURCE_WEIXIN = 0;
    /**
     * 患者注册来源：自主注册<code>REGIST_SOURCE_SELF</code>
     */
    public static final int PERSONAL_SOURCE_PC = 1;
    /**
     * 患者关注来源：推荐活动
     */
    public static final int SCAN_SOUREC_CONSULT_ACTIVITY = 2;
    /** 添加索引数据地址 **/
    public static final String RECORD_INDEX_ADD_URL = "record.index.add.url";
    /** 删除索引数据地址 **/
    public static final String RECORD_INDEX_DEL_URL = "record.index.del.url";
    /** 患者病例KEY **/
    public static final String PT_RECORD_KEY = "pt_record_key";
    /** RedisKey - 记录处方需求清单 患者选中的医生 **/
    public static final String REDIS_KEY_PATIENT_DRUG_CHECKED_DOCTOR_ID = CommonConstant.REDIS_PRE_PT + "pt_checked_doctor";

    /**
     * 医生详情类型
     */
    public static final int DOCTOR_DETAIL_TYPE_ACTIVITY = 0;    // 咨询活动找医生
    public static final int DOCTOR_DETAIL_TYPE_CONSULTROOM = 1; // 线上诊室找医生

    /**
     * 私人医生关系标识
     */
    public static final int PERSONAL_DOCTOR_RELATION_FLAG_NORMAL = 0; // 正常
    public static final int PERSONAL_DOCTOR_RELATION_FLAG_DELETE = 1; // 已删除

    /**
     * 初始化个人信息类型
     */
    public static final int FAMILY_INIT_TYPE_CONSULTROOM = 1;    // 咨询活动找医生

    /**
     * 二维码来源(1：患者邀请医生二维码（默认）；2:活动找医生二维码；3：场景二维码;4 :pc)
     */
    public static final int QRCODE_SOURCE_INVITE = 1;//患者邀请医生二维码（默认）
    public static final int QRCODE_SOURCE_ACTIVITY = 2;//活动找医生二维码
    public static final int QRCODE_SOURCE_SCENE = 3;//场景二维码
    public static final int QRCODE_SOURCE_PC = 4;//PC

    /**
     * 二维码消息发送频率（1.只发送一次2.固定周期发送多次3无固定周期发送多次）
     */
    public static final int QRCODE_FREQUENCY_ONCE = 1;//只发一次
    public static final int QRCODE_FREQUENCY_FIXED_CYCLE = 2;//固定周期
    public static final int QRCODE_FREQUENCY_UNFIXED_CYCLE = 3;//无固定周期发送多次

    /**
     * 扫码来源，APPS
     */
    public static final int SCAN_SOUREC_APP = 0;
    /**
     * 扫码来源，互联网医院PC
     */
    public static final int SCAN_SOUREC_PC = 1;
    /**
     * 关注来源：线上诊室关注
     */
    public static final int SCAN_CODE_SOURCE_CONSULT_ROOM = 3;
    /**
     * 关注来源：场景二维码
     */
    public static final int SCAN_SOUREC_SCENE = 4;

    /**
     * 量表类型（1-医生填写，2-患者填写（默认））
     */
    public static final int SCALE_TYPE_DOCTOR = 1;
    public static final int SCALE_TYPE_PATIENT = 2;
}
