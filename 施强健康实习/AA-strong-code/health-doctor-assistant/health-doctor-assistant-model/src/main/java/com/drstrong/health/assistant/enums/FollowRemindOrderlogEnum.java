package com.drstrong.health.assistant.enums;

import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import com.drstrong.health.assistant.constants.WorkOrderConstant;
import lombok.Getter;

/**
 * 复诊提醒失效/自动完成工单生成日志
 */
@Getter
public enum FollowRemindOrderlogEnum {
    ORDER_NOEFFECT_DEAL_BEFORE(1,3,"DA_CURE_RESERVE_ORDER","工单失效，触发条件为:%s","处理前所有子待办失效",6, WorkOrderConstant.SYSTEM,WorkOrderEventType.REMINDER_INVALID_BATCH_EVENT.getName()),
    ORDER_COMPLETE_DEAL_BEFORE(1,2,"DA_CURE_RESERVE_ORDER","工单自动完成，触发条件为:%s","子待办全部为终结状态且不全为失效",12, WorkOrderConstant.SYSTEM,WorkOrderEventType.REMINDER_AUTO_BATCH_COMPLETE.getName()),
    ORDER_NOEFFECT_DEAL_AFTER(2,3,"DA_CURE_RESERVE_ORDER","工单失效，触发条件为:%s","所有子待办处理后失效",6,WorkOrderConstant.SYSTEM,WorkOrderEventType.REMINDER_INVALID_BATCH_EVENT.getName()),
    ORDER_COMPLETE_DEAL_AFTER(2,2,"DA_CURE_RESERVE_ORDER","工单自动完成，触发条件为:%s","子待办全部为终结状态且不全为失效",12,WorkOrderConstant.SYSTEM,WorkOrderEventType.REMINDER_AUTO_BATCH_COMPLETE.getName()),
    ORDER_COMPLETE_DA_RESERVAT_COMPLETE(3,2,"DA_CURE_RESERVE_ORDER","工单自动完成，触发条件为:%s","子待办全部为终结状态且不全为失效",12,WorkOrderConstant.SYSTEM,WorkOrderEventType.REMINDER_AUTO_BATCH_COMPLETE.getName()),
    ORDER_COMPLETE_BD_RESERVAT_COMPLETE(3,2,"BD_CURE_RESERVE_ORDER","工单自动完成，触发条件为:%s","子待办全部为终结状态且不全为失效",12,WorkOrderConstant.SYSTEM,WorkOrderEventType.REMINDER_AUTO_BATCH_COMPLETE.getName()),
    ORDER_COMPLETE_DA_RESERVAT_CANCEL(4,2,"DA_CURE_RESERVE_ORDER","工单自动完成，触发条件为:%s","子待办全部为终结状态且不全为失效",12,WorkOrderConstant.SYSTEM,WorkOrderEventType.REMINDER_AUTO_BATCH_COMPLETE.getName()),
    ORDER_COMPLETE_BD_RESERVAT_CANCEL(4,2,"BD_CURE_RESERVE_ORDER","工单自动完成，触发条件为:%s","子待办全部为终结状态且不全为失效",12,WorkOrderConstant.SYSTEM,WorkOrderEventType.REMINDER_AUTO_BATCH_COMPLETE.getName()),
    ORDER_COMPLETE_BD_DEAL(5,2,"DA_CURE_RESERVE_ORDER","工单自动完成，触发条件为:%s","BD处理工单",12,WorkOrderConstant.SYSTEM,WorkOrderEventType.REMINDER_AUTO_BATCH_COMPLETE.getName()),

    ;
    /**
     * 来源场景 1处理前，2处理后  3 预约单已完成  4  预约单已取消  5 BD处理
     */
    private Integer type;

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
    /**
     * 事件
     */
    private String eventName;

    FollowRemindOrderlogEnum(Integer type, Integer status, String bussinessType, String format, String triggerCondition, Integer operateAction, String processorName, String eventName) {
        this.type = type;
        this.status = status;
        this.bussinessType = bussinessType;
        this.format = format;
        this.triggerCondition = triggerCondition;
        this.operateAction = operateAction;
        this.processorName = processorName;
        this.eventName = eventName;
    }

    public static String getFormat(Integer type, Integer status, String bussinessType) {
        for (FollowRemindOrderlogEnum followRemindSubOrderlogEnum : FollowRemindOrderlogEnum.values()) {
            if (type.equals(followRemindSubOrderlogEnum.getType())  && status.equals(followRemindSubOrderlogEnum.getStatus())
              && bussinessType.equals(followRemindSubOrderlogEnum.getBussinessType())) {
                return followRemindSubOrderlogEnum.getFormat();
            }
        }
        return "";
    }

    public static String getDesc(Integer type,Integer status,String bussinessType) {
        for (FollowRemindOrderlogEnum followRemindSubOrderlogEnum : FollowRemindOrderlogEnum.values()) {
            if (type.equals(followRemindSubOrderlogEnum.getType())  && status.equals(followRemindSubOrderlogEnum.getStatus()) &&
             bussinessType.equals(followRemindSubOrderlogEnum.getBussinessType())) {
                return followRemindSubOrderlogEnum.getTriggerCondition();
            }
        }
        return "";
    }

    public static Integer getOperateAction(Integer type,Integer status,String bussinessType) {
        for (FollowRemindOrderlogEnum followRemindSubOrderlogEnum : FollowRemindOrderlogEnum.values()) {
            if (type.equals(followRemindSubOrderlogEnum.getType())  && status.equals(followRemindSubOrderlogEnum.getStatus())
                    && bussinessType.equals(followRemindSubOrderlogEnum.getBussinessType())) {
                return followRemindSubOrderlogEnum.getOperateAction();
            }
        }
        return 0;
    }

    public static String getProcessorName(Integer type,Integer status,String bussinessType) {
        for (FollowRemindOrderlogEnum followRemindSubOrderlogEnum : FollowRemindOrderlogEnum.values()) {
            if (type.equals(followRemindSubOrderlogEnum.getType())  && status.equals(followRemindSubOrderlogEnum.getStatus())
                    && bussinessType.equals(followRemindSubOrderlogEnum.getBussinessType())) {
                return followRemindSubOrderlogEnum.getProcessorName();
            }
        }
        return "";
    }

    public static String getEventName(Integer type,Integer status,String bussinessType) {
        for (FollowRemindOrderlogEnum followRemindSubOrderlogEnum : FollowRemindOrderlogEnum.values()) {
            if (type.equals(followRemindSubOrderlogEnum.getType())  && status.equals(followRemindSubOrderlogEnum.getStatus())
                    && bussinessType.equals(followRemindSubOrderlogEnum.getBussinessType())) {
                return followRemindSubOrderlogEnum.getEventName();
            }
        }
        return "";
    }


}
