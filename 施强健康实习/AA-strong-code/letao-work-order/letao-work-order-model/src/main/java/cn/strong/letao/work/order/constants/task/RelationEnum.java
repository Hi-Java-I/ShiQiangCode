package cn.strong.letao.work.order.constants.task;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 关联关系更新
 * @author szz
 * @date 2023/7/10 10:58
 */
@AllArgsConstructor
@Getter
public enum RelationEnum{
    UN_UPDATE("-1","不更新-默认"),
    SCHEDULED_UPDATE("1","日程更新"),
    TODO_UPDATE("2","待办更新");
    private String code;
    private String name;
}
