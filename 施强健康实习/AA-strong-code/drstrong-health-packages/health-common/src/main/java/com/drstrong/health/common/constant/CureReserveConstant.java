package com.drstrong.health.common.constant;

import java.util.Objects;

public class CureReserveConstant {

    /**
     * 复诊提醒类型: 1-线上问诊 2-线下就诊
     */
    public final static Integer REVISIT_TYPE_OFFLINE = 2;;
    public final static Integer REVISIT_TYPE_ONLINE = 1;;

    /**
     * 复预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约
     */
    public final static Integer RESERVE_TYPE_APPOINTMENT = 3;;

    /**
     * 业务源类型：0-线下挂号预约，1-线下门诊病历，2-线上处方
     */
    public final static Integer SOURCE_TYPE_OFFLINE_REGISTER = 0;
    public final static Integer SOURCE_TYPE_OFFLINE_RECORD = 1;
    public final static Integer SOURCE_TYPE_ONLINE_PRES = 2;

    /**
     * 医生确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意
     */
    public final static Integer CONFIRM_TYPE_TODO = 0;
    public final static Integer CONFIRM_TYPE_AGREE = 1;
    public final static Integer CONFIRM_TYPE_REFUSE = 2;;
    public final static Integer CONFIRM_TYPE_HELP_AGREE = 3;

    /**
     * 协助类型 0：bd协助  1: 医生自主操作  未协助    2：健管协助
     */
    public final static Integer HELP_TYPE_BD = 0;
    public final static Integer HELP_TYPE_NONE = 1;
    public final static Integer HELP_TYPE_DOCTOR_ASSISTANT = 2;

    /**
     *
     * 预约状态 0：待确认 1：已完成  2：已取消 3：待就诊 4：待开方 5：待患者确认 6：已失效 7：已过期
     */
    public final static Integer RESERVE_STATE_DOCTOR = 0;
    public final static Integer RESERVE_STATE_PATIENT = 5;
    public final static Integer RESERVE_STATE_TO_CONSULT = 3;
    public final static Integer RESERVE_STATE_CONSULTED = 1;
    public final static Integer RESERVE_STATE_CANCEL = 2;
    public final static Integer RESERVE_STATE_INEFFECTIVE = 6;
    public final static Integer RESERVE_STATE_OVERDUE = 7;

    /**
     * 取消原因：原因type：0: 正常
     * 取消预约理由：
     * 1 已有其他安排，无法接诊
     * 2 患者计划有变，提出取消
     * 3 其他
     * 4 健管编辑诊疗记录
     * 5 编辑诊疗记录
     * 未就诊理由：
     * 11：当前时间正在忙，无法接诊
     * 12：患者计划有变，提出取消
     * 13：其他
     */
    public final static Integer RESERVE_FAIL_REASON_DEFAULT = 0;
    public final static Integer RESERVE_FAIL_REASON_DA_UPDATE = 4;
    public final static Integer RESERVE_FAIL_REASON_UPDATE = 5;
    public final static String RESERVE_FAIL_REASON_UPDATE_CONTENT = "编辑诊疗记录";
    public final static String RESERVE_FAIL_REASON_DA_UPDATE_CONTENT = "健管编辑诊疗记录";

    public static boolean isWaitDoctorConfirm(Integer cureReserveState) {
        return Objects.equals(cureReserveState, RESERVE_STATE_DOCTOR);
    }

    public static boolean isWaitPatientConfirm(Integer cureReserveState) {
        return Objects.equals(cureReserveState, RESERVE_STATE_PATIENT);
    }

    public static boolean isComplete(Integer cureReserveState) {
        return Objects.equals(cureReserveState, RESERVE_STATE_CONSULTED);
    }

    public static boolean isCancel(Integer cureReserveState) {
        return Objects.equals(cureReserveState, RESERVE_STATE_CANCEL);
    }

    public static boolean isToConsult(Integer cureReserveState) {
        return Objects.equals(cureReserveState, RESERVE_STATE_TO_CONSULT);
    }

    public static boolean isIneffective(Integer cureReserveState) {
        return Objects.equals(cureReserveState, RESERVE_STATE_INEFFECTIVE);
    }

    public static boolean isOverDue(Integer cureReserveState) {
        return Objects.equals(cureReserveState, RESERVE_STATE_OVERDUE);
    }

}
