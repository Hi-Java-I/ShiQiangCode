package com.drstrong.health.common.constant;

import java.util.Arrays;
import java.util.List;

/**
 * @description: 常量
 * @author: xushaohua
 * @date: 2023-7-10
 */
public class FollowupEngineConstant {

    public static final int YES = 1;
    public static final int NO = 0;

    /**
     * hospitalId  默认1
     */
    public static final long HOSPITAL_ID_DEFAULT = 1;

    /**
     * hospitalDeptType  医院医疗机构：0-无 1-互联网医院  2-门诊  3-住院 4-体检中心 5-医共体
     */
    public static final long HOSPITAL_DEPT_EMPTY = 0;
    public static final int HOSPITAL_DEPT_INTERNET = 1;

    /**
     * generateType  生成创建随访方式：0-系统自动生成  1-手动生成
     */
    public static final int GENERATE_TYPE_AUTO = 0;
    public static final int GENERATE_TYPE_MANUAL = 1;

    /**
     * followupStatus  随访状态 0：未开始 1：进行中 2：已结束  3: 已取消
     */
    public static final int FOLLOWUP_STATUS_INIT = 0;
    public static final int FOLLOWUP_STATUS_ING = 1;
    public static final int FOLLOWUP_STATUS_END = 2;
    public static final int FOLLOWUP_STATUS_CANCEL = 3;

    public static final List<Integer> planFinalStatus = Arrays.asList(FOLLOWUP_STATUS_END, FOLLOWUP_STATUS_CANCEL);
    public static final List<Integer> planDoingStatus = Arrays.asList(FOLLOWUP_STATUS_INIT, FOLLOWUP_STATUS_ING);

    /**
     * executionType 执行类型：0-系统自动执行  1-任务形式
     */
    public static final int EXECUTION_TYPE_AUTO = 0;
    public static final int EXECUTION_TYPE_TASK = 1;

    /**
     * 随访执行状态：0-待执行  1-执行中  2-执行失败  3- 执行成功(全部成功) 4-执行部分成功 5-不执行  6-取消执行
     */
    public static final int EXECUTION_STATUS_TODO = 0;
    public static final int EXECUTION_STATUS_ING = 1;
    public static final int EXECUTION_STATUS_FAIL = 2;
    public static final int EXECUTION_STATUS_SUCCESS = 3;
    public static final int EXECUTION_STATUS_SUCCESS_PART = 4;
    public static final int EXECUTION_STATUS_NON = 5;
    public static final int EXECUTION_STATUS_CANCEL = 6;

    /**
     * 不能执行状态列表和可以执行状态列表
     */
    public static final List<Integer> cannotExecutionStatus = Arrays.asList(EXECUTION_STATUS_ING, EXECUTION_STATUS_SUCCESS, EXECUTION_STATUS_NON, EXECUTION_STATUS_CANCEL);
    public static final List<Integer> canExecutionStatus = Arrays.asList(EXECUTION_STATUS_TODO, EXECUTION_STATUS_FAIL, EXECUTION_STATUS_SUCCESS_PART);
    public static final List<Integer> pushedStatus = Arrays.asList(EXECUTION_STATUS_SUCCESS, EXECUTION_STATUS_SUCCESS_PART);

    /**
     * 随访推送状态：0：未推送   1：已推送  2：取消推送 3：不推送
     */
    public static final int PUSH_STATUS_NOT_PUSHED = 0;
    public static final int PUSH_STATUS_PUSHED = 1;
    public static final int PUSH_STATUS_CANCEL_PUSH = 2;
    public static final int PUSH_STATUS_DO_NOT_PUSH = 3;

    /**
     * 权限类型：0-医院  1-医院医疗机构  2-部门科室  3-私有
     */
    public static final int PERMISSION_TYPE_HOSPITAL = 0;
    public static final int PERMISSION_TYPE_ORG = 1;
    public static final int PERMISSION_TYPE_DEPT = 2;
    public static final int PERMISSION_TYPE_PRIVATE = 3;

    /**
     * 启用状态：0-禁用  1-启用
     */
    public static final int TEMPLATE_STATUS_OFF = 0;
    public static final int TEMPLATE_STATUS_ON = 1;

    /**
     * 0：随访计划(医助关联随访计划，与医生端没关系) 1：导诊咨询 2：临观随访  3：医生随访 4：平台随访
     */
    public static final int SURVEY_SOURCE_ACTIVITY = 2;
    public static final int SURVEY_SOURCE_DOCTOR = 3;
    public static final int SURVEY_SOURCE_PLATFORM = 4;

    /**
     * 来源：1-医助推送 2-病历(处方) 3-BD推送 4-医生推送 5-系统推送 6-平台随访 7-临观随访 8-医生随访
     */
    public static final int CHECKLIST_SOURCE_PLATFORM = 6;
    public static final int CHECKLIST_SOURCE_ACTIVITY = 7;
    public static final int CHECKLIST_SOURCE_DOCTOR = 8;

    /**
     * 随访类型标识：0-医生随访  1-临观随访 2-平台随访
     */
    public static final Integer FOLLOWUP_TYPE_DOCTOR = 0;
    public static final Integer FOLLOWUP_TYPE_ACTIVITY = 1;
    public static final Integer FOLLOWUP_TYPE_PLATFORM = 2;

    /**
     * 处理生成用药计划数据用于复诊提醒  处理类型：1 新增医生随访  2 编辑医生随访  3 取消医生随访
     */
    public static final int HANDLE_DR_FU_TYPE_ADD = 1;
    public static final int HANDLE_DR_FU_TYPE_UPDATE = 2;
    public static final int HANDLE_DR_FU_TYPE_CANCEL = 3;

}
