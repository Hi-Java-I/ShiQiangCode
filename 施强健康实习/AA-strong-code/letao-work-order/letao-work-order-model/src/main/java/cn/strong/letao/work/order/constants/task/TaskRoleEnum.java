package cn.strong.letao.work.order.constants.task;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务角色枚举
 * @author szz
 * @date 2023/4/3 14:42
 */
@Getter
@AllArgsConstructor
public enum TaskRoleEnum {
    /**
     * 创建人，执行人，负责人，抄送人
     */
    CREATOR(1),
    BELONG_USER(2),
    CHARGE_USER(3),
    CC_USER(4);

    private Integer code;
}
