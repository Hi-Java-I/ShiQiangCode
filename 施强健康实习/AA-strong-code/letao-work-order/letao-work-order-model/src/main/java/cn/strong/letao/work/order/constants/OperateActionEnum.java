package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wangjie
 */

@Api("操作行为")
@Getter
@AllArgsConstructor
public enum OperateActionEnum implements BaseCode<Integer, String> {
    /**
     * 操作行为
     */
    CREATE(1,"创建工单"),
    ALLOCATE(2,"分配工单"),
    DEAL(3,"处理工单"),
    TRANSFER(4,"转交工单"),
    COMPLETE(5,"完成工单"),
    INVALID(6,"失效工单"),
    OVERDUE(7,"过期BD工单"),
    DETERMINE(8,"判定工单"),
    CREATE_BD(9,"生成BD工单"),
    CREATE_ASSISTANCE(10,"生成健管工单"),
    ALLOCATE_AGAIN(11,"工单回滚"),
    AUTO_COMPLETE(12,"自动完成"),
    ASSISTANT_COMPLETE(13,"健管完成"),
    DOING_AUTO_COMPLETE(14,"处理中自动完成工单"),
    COMPLETE_AUTO_COMPLETE(15,"完成自动完成工单"),
    TO_BE_ALLOCATE_AUTO_COMPLETE(16,"未分配自动完成工单"),
    ALLOCATED_AUTO_COMPLETE(17,"已分配未处理自动完成工单"),
    TRANSMIT_ALLOCATE(18,"转交分配工单"),
    OVERTIME_INVALID(19,"系统超时失效"),
    TO_BE_ALLOCATE_AUTO_COMPLETE_WITH_ROLLBACK(20,"工单待分配达成自动完成条件"),
    PENDING_AUTO_COMPLETE_WITH_ROLLBACK(21,"工单待处理达成自动完成条件"),
    UPDATE_REMARK(22,"修改备注"),
    MANUAL_SUSPEND(23,"主动挂起"),
    AUTO_SUSPEND(24,"自动挂起"),
    CANCEL_MANUAL_SUSPEND(25,"取消主动挂起"),
    CLOSE_SUB_WORK_ORDER(26,"关闭子工单"),
    AUTO_COMPLETE_SUB_WORK_ORDER(27,"自动完成子工单"),
    ASSISTANT_OVERTIME_INVALID_WORK_ORDER(28,"健管工单未处理失效"),
    INVALID_SUB_WORK_ORDER(29,"失效子工单"),
    ;
    private final Integer code;
    private final String name;
}
