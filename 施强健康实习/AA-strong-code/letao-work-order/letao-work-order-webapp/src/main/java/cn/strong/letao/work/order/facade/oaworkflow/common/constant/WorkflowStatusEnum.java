package cn.strong.letao.work.order.facade.oaworkflow.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 工作流状态枚举类型
 */
@AllArgsConstructor
@Getter
public enum WorkflowStatusEnum {

    /**
     * 审批中
     */
    APPROVING("1", "审批中", WorkflowResultEnum.APPROVING.getCode()),
    /**
     * 审批通过
     */
    APPROVED_PASS("2", "审批通过", WorkflowResultEnum.PASS.getCode()),
    /**
     * 审批撤消
     */
    INVALID("3", "审批撤消", WorkflowResultEnum.REFUSE.getCode()),
    /**
     * 审批退回
     */
    BACK("4", "审批退回", WorkflowResultEnum.APPROVING.getCode()),
    /**
     * 审批拒绝
     */
    REFUSE("5", "审批拒绝", WorkflowResultEnum.REFUSE.getCode()),
    /**
     * 提交成功
     */
    SUBMIT_SUCCESS("6", "提交成功", WorkflowResultEnum.APPROVING.getCode()),
    ;

    private static final Map<String, WorkflowStatusEnum> DATA_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(WorkflowStatusEnum::getCode, e -> e));
    private final String code;
    private final String name;
    private final String result;

    public static WorkflowStatusEnum getByCode(String code) {
        return DATA_MAP.get(code);
    }
}
