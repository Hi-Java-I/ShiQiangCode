package cn.strong.letao.work.order.constants.task;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务参与人类型枚举
 *
 * @author Mars
 * @date 2023/3/30 13:39
 */
@AllArgsConstructor
@Getter
public enum TaskParticipantTypeEnum implements BaseCode<Integer, String>  {
    CHARGE_ER(1, "负责人"),
    CC_ER(2, "抄送人"),
    ;

    private final Integer code;

    private final String name;
}
