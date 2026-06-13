package com.drstrong.health.im.constants;

import com.drstrong.health.common.enums.ResultStatus;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @description: 常量
 * @author: xushaohua
 * @date: 2021-8-10
 */
public class CommonConstant {

    /**
     * 响应成功
     */
    public static final int RESPONSE_SUCCESS = 0;

    /**
     * 一个月的毫秒数
     */
    public static final long THREE_MONTH_SECONDS = 90 * 24 * 3600 * 1000L;

    /**
     * 患者
     */
    public static final String PATIENT = "p";

    /**
     * bd销售
     */
    public static final String ASSISTANT = "a";

    /**
     * 医生助手
     */
    public static final String DOCTOR_ASSISTANT = "z";

    /**
     * 医生辅助号
     */
    public static final String DOCTOR_HELPER = "h";

    /**
     * 医助
     */
    public static final String SEPARATOR = ",";

    /**
     * 医生团队类型群组
     */
    public static final int GROUP_DOCTOR_TEAM = 1;

    /**
     * 医患类型群组
     */
    public static final int GROUP_DOCTOR_PATIENT = 0;
    /**
     * 医生助手和患者的群组
     */
    public static final int GROUP_PATIENT_DA = 2;

    /**
     * 默认消息限制个数
     */
    public static final int DEFAULT_MSG_LIMIT = 5;

    /**
     * 一个常数
     */
    public static final long FINAL_CONSTANT = 1000000000000L;

    /**
     * 响应成功
     */
    public static Date DEFAULT_DATE;

    static {
        try {
            DEFAULT_DATE = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse("2099-01-01 00:00:00");
        } catch (ParseException ignored) {

        }
    }


    /**
     * 环信消息发送者默认值
     * 该常量字段已弃用，转至ImAdminEnum
     */
    @Deprecated
    public static final String EM_DEFAULT_FROM = "admin";

    /**
     * 环信管理员账号
     * 该常量字段已弃用，转至ImAdminEnum
     */
    @Deprecated
    public static final String EM_ADMIN = "strongHealthAdmin";

    /**
     * 环信医助管理员账号，客户端用首字符z判断医助身份
     * 该常量字段已弃用，转至ImAdminEnum
     */
    @Deprecated
    public static final String EM_DOCTOR_ASSISTANT_ADMIN = "zDaAdmin";

    /**
     * 医生工作室名称
     */
    public static final String DOCTOR_TEAM_NAME = "%s医生的工作室doctor";

    public static final String DOCTOR_DA_GROUP_NAME = "%s医生的私聊群";

    /**
     * 环信旗舰版群成员最大数
     */
    public static final int EM_GROUP_MEMBER_MAX_CNT = 3000;

    /**
     * 发送类型
     */
    public static final String SEND_TYPE = "sendType";

    /**
     * 群发消息为1
     */
    public static final int SEND_TYPE_BATCH_SEND = 1;

    public static final String RATE_LIMIT_KEY = "ratelimit:";

    public static final String BATCH_SEND_MSG = "batchSendMsg";

    /**
     * 批量发送成功状态
     */
    public static final int BATCH_SEND_SUCCESS = 1;

    /**
     * 分隔符
     */
    public static final String UNDERLINE_SEPARATOR = "_";

    /**
     * 未读
     */
    public static final int UN_READ = 0;

    /**
     * 已读
     */
    public static final int READ = 1;


    /**
     * 清退bd、辅助号统计key
     */
    public static final String BD_SUCCESS = CommonConstant.ASSISTANT + UNDERLINE_SEPARATOR + ResultStatus.SUCCESS;
    public static final String BD_ERROR = CommonConstant.ASSISTANT + UNDERLINE_SEPARATOR + ResultStatus.FAIL;

    public static final String DH_SUCCESS = CommonConstant.DOCTOR_HELPER + UNDERLINE_SEPARATOR + ResultStatus.SUCCESS;
    public static final String DH_ERROR = CommonConstant.DOCTOR_HELPER + UNDERLINE_SEPARATOR + ResultStatus.FAIL;


    /**
     * 接收新消息通知：0-关闭  1-打开  默认打开
     */
    public static final int PUSH_SWITCH_OFF = 0;
    public static final int PUSH_SWITCH_ON = 1;
    public static final int PUSH_SWITCH_DEFAULT = PUSH_SWITCH_ON;

    /**
     * 免打扰具体值  格式：22:00-7:00
     */
    public static final int NO_DISTURBING_SWITCH_OFF = 0;
    public static final int NO_DISTURBING_SWITCH_ON = 1;
    public static final int NO_DISTURBING_SWITCH_DEFAULT = NO_DISTURBING_SWITCH_OFF;
    public static final String NO_DISTURBING_DETAIL_DEFAULT = "22:00-07:00";

    /**
     * 聊天小结关联/未关联工单
     */
    public static final int CHAT_SUMMARY_NOT_RELATION_WORK_ORDER = 0;
    public static final int CHAT_SUMMARY_RELATION_WORK_ORDER = 1;

    /**
     * im消息ai标识
     */
    public static final String MSG_AI_CAN_REPLY = "1";
}
