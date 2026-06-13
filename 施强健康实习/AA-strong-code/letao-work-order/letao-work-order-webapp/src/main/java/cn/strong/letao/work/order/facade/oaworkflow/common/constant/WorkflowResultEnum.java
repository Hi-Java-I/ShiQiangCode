package cn.strong.letao.work.order.facade.oaworkflow.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工作流结果枚举类型
 */
@AllArgsConstructor
@Getter
public enum WorkflowResultEnum {

    /**
     * 审批中
     */
    APPROVING("0", "审批中"),
    /**
     * 审批通过
     */
    PASS("1", "审批通过"),
    /**
     * 审批拒绝
     */
    REFUSE("2", "审批拒绝"),
    ;

    private final String code;
    private final String name;

}
