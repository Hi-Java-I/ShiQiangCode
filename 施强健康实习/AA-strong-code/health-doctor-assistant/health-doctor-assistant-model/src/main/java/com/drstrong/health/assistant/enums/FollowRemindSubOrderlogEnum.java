package com.drstrong.health.assistant.enums;

import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.OperateActionEnum;
import com.drstrong.health.assistant.constants.WorkOrderConstant;
import lombok.Getter;

/**
 * 复诊提醒失效/自动完成子工单生成日志
 */
@Getter
public enum FollowRemindSubOrderlogEnum {
    SUB_DOCTOR_NOEFFECT_DEAL_BEFORE(1,0,3,"DA_CURE_RESERVE_ORDER","%s%s子工单，处理前失效，触发条件为:%s","所有患者子待办处理前失效",OperateActionEnum.INVALID_SUB_WORK_ORDER.getCode(), WorkOrderConstant.JG+ StrUtil.DASHED+WorkOrderConstant.SYSTEM),
    SUB_DOCTOR_COMPLETE_DEAL_BEFORE(1,0,2,"DA_CURE_RESERVE_ORDER","%s%s子工单，自动完成，触发条件为:%s","患者子待办全部为终结状态既包含自动完成/已失效但不包含健管完成状态",OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_PATIENT_NOEFFECT_DEAL_BEFORE(1,1,3,"DA_CURE_RESERVE_ORDER","%s%s子工单，处理前失效，触发条件为:%s","超过复诊当日23:59",OperateActionEnum.INVALID_SUB_WORK_ORDER.getCode(),WorkOrderConstant.JG+ StrUtil.DASHED+WorkOrderConstant.SYSTEM),
    SUB_DOCTOR_COMPLETE_DEAL_AFTER(2,0,2,"DA_CURE_RESERVE_ORDER","%s%s子工单，自动完成，触发条件为:%s","患者子待办全部为终结状态既包含自动完成/已失效但不包含健管完成状态",OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_DOCTOR_NOEFFECT_DEAL_AFTER(2,0,3,"DA_CURE_RESERVE_ORDER","%s%s子工单，处理后失效，触发条件为:%s","所有患者子待办全部为终结状态且为处理后失效",OperateActionEnum.INVALID_SUB_WORK_ORDER.getCode(),WorkOrderConstant.JG+ StrUtil.DASHED+WorkOrderConstant.SYSTEM),
    SUB_PATIENT_NOEFFECT_DEAL_AFTER(2,1,3,"DA_CURE_RESERVE_ORDER","%s%s子工单，处理后失效，触发条件为:%s","患者未回复超48H后",OperateActionEnum.INVALID_SUB_WORK_ORDER.getCode(),WorkOrderConstant.JG+ StrUtil.DASHED+WorkOrderConstant.SYSTEM),
    SUB_DOCTOR_COMPLETE_DA_RESERVAT_COMPLETE(3,0,2,"DA_CURE_RESERVE_ORDER","%s%s子工单，自动完成，触发条件为:%s","患者子待办全部为终结状态既包含自动完成但不包含健管完成状态",OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_DOCTOR_COMPLETE_BD_RESERVAT_COMPLETE(3,0,2,"BD_CURE_RESERVE_ORDER","%s%s自动完成，触发条件为:%s","患者子待办全部为终结状态既包含自动完成但不包含健管完成状态",OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_PATIENT_NOEFFECT_DA_RESERVAT_COMPLETE(3,1,2,"DA_CURE_RESERVE_ORDER","%s%s子工单，自动完成，触发条件为:%s","预约单已完成(已就诊)",OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_PATIENT_NOEFFECT_BD_RESERVAT_COMPLETE(3,1,2,"BD_CURE_RESERVE_ORDER","%s%s自动完成，触发条件为:%s","预约单已完成(已就诊)",OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_DOCTOR_COMPLETE_DA_RESERVAT_CANCEL(4,0,2,"DA_CURE_RESERVE_ORDER","%s%s子工单，自动完成，触发条件为:%s","患者子待办全部为终结状态既包含自动完成但不包含健管完成状态",OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_DOCTOR_COMPLETE_BD_RESERVAT_CANCEL(4,0,2,"BD_CURE_RESERVE_ORDER","%s%s自动完成，触发条件为:%s","患者子待办全部为终结状态既包含自动完成但不包含健管完成状态",OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_PATIENT_COMPLETE_DA_RESERVAT_CANCEL(4,1,2,"DA_CURE_RESERVE_ORDER","%s%s子工单，自动完成，触发条件为:%s","预约单已取消",OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_PATIENT_COMPLETE_BD_RESERVAT_CANCEL(4,1,3,"BD_CURE_RESERVE_ORDER","%s%s失效，触发条件为:%s","预约单已取消",OperateActionEnum.INVALID_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_DOCTOR_COMPLETE_BD_DEAL(5,0,2,"DA_CURE_RESERVE_ORDER","%s%s自动完成，触发条件为:%s","父工单完成",OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_PATIENT_COMPLETE_BD_DEAL(5,1,2,"DA_CURE_RESERVE_ORDER","%s%s自动完成，触发条件为:%s","父工单完成", OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_DOCTOR_INVALID_JG_DEAL(6,0,3,"BD_CURE_RESERVE_ORDER","%s%s失效，触发条件为:%s","父工单已失效",OperateActionEnum.INVALID_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_PATIENT_INVALID_JG_DEAL(6,1,3,"BD_CURE_RESERVE_ORDER","%s%s失效，触发条件为:%s","父工单已失效", OperateActionEnum.INVALID_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_DOCTOR_INVALID_SALE_SWAP_DEAL(7,0,3,"BD_CURE_RESERVE_ORDER","%s%s失效，触发条件为:%s","父工单已失效",OperateActionEnum.INVALID_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_PATIENT_INVALID_SALE_SWAP_DEAL(7,1,3,"BD_CURE_RESERVE_ORDER","%s%s失效，触发条件为:%s","父工单已失效", OperateActionEnum.INVALID_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_DOCTOR_INVALID_PAST_RETUREN_DATA_DEAL(8,0,3,"BD_CURE_RESERVE_ORDER","%s%s失效，触发条件为:%s","父工单已失效",OperateActionEnum.INVALID_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),
    SUB_PATIENT_INVALID_PAST_RETUREN_DATA_DEAL(8,1,3,"BD_CURE_RESERVE_ORDER","%s%s失效，触发条件为:%s","父工单已失效", OperateActionEnum.INVALID_SUB_WORK_ORDER.getCode(),StrUtil.DASHED),

    ;
    /**
     * 来源场景 1处理前，2处理后  3 预约单已完成  4  预约单已取消  5  BD处理   6  健管处理  7  销售换绑  8 BD超过复诊日当晚23:59
     */
    private Integer type;
    /**
     * 职业类型 0医生  1 患者
     */
    private Integer work;

    /**
     * 状态 2 完成  3 失效
     */
    private Integer status;

    /**
     * 状态  BD BD_CURE_RESERVE_ORDER  健管  DA_CURE_RESERVE_ORDER
     */
    private String bussinessType;

    /**
     * 详情
     */
    private String format;

    /**
     * 触发条件
     */
    private String triggerCondition;

    /**
     * 操作行为
     */
    private Integer operateAction;
    /**
     * 流转对象
     */
    private String processorName;


    FollowRemindSubOrderlogEnum(Integer type, Integer work, Integer status, String bussinessType, String format, String triggerCondition, Integer operateAction, String processorName) {
        this.type = type;
        this.work = work;
        this.status = status;
        this.bussinessType = bussinessType;
        this.format = format;
        this.triggerCondition = triggerCondition;
        this.operateAction = operateAction;
        this.processorName = processorName;
    }

    public static String getFormat(Integer type, Integer work, Integer status,String bussinessType) {
        for (FollowRemindSubOrderlogEnum followRemindSubOrderlogEnum : FollowRemindSubOrderlogEnum.values()) {
            if (type.equals(followRemindSubOrderlogEnum.getType()) && work.equals(followRemindSubOrderlogEnum.getWork()) && status.equals(followRemindSubOrderlogEnum.getStatus())
              && bussinessType.equals(followRemindSubOrderlogEnum.getBussinessType())) {
                return followRemindSubOrderlogEnum.getFormat();
            }
        }
        return "";
    }

    public static String getDesc(Integer type,Integer work,Integer status,String bussinessType) {
        for (FollowRemindSubOrderlogEnum followRemindSubOrderlogEnum : FollowRemindSubOrderlogEnum.values()) {
            if (type.equals(followRemindSubOrderlogEnum.getType()) && work.equals(followRemindSubOrderlogEnum.getWork()) && status.equals(followRemindSubOrderlogEnum.getStatus()) &&
             bussinessType.equals(followRemindSubOrderlogEnum.getBussinessType())) {
                return followRemindSubOrderlogEnum.getTriggerCondition();
            }
        }
        return "";
    }

    public static Integer getOperateAction(Integer type,Integer work,Integer status,String bussinessType) {
        for (FollowRemindSubOrderlogEnum followRemindSubOrderlogEnum : FollowRemindSubOrderlogEnum.values()) {
            if (type.equals(followRemindSubOrderlogEnum.getType()) && work.equals(followRemindSubOrderlogEnum.getWork()) && status.equals(followRemindSubOrderlogEnum.getStatus())
                    && bussinessType.equals(followRemindSubOrderlogEnum.getBussinessType())) {
                return followRemindSubOrderlogEnum.getOperateAction();
            }
        }
        return 0;
    }

    public static String getProcessorName(Integer type,Integer work,Integer status,String bussinessType) {
        for (FollowRemindSubOrderlogEnum followRemindSubOrderlogEnum : FollowRemindSubOrderlogEnum.values()) {
            if (type.equals(followRemindSubOrderlogEnum.getType()) && work.equals(followRemindSubOrderlogEnum.getWork()) && status.equals(followRemindSubOrderlogEnum.getStatus())
                    && bussinessType.equals(followRemindSubOrderlogEnum.getBussinessType())) {
                return followRemindSubOrderlogEnum.getProcessorName();
            }
        }
        return "";
    }


}
