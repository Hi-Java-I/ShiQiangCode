package cn.strong.letao.work.order.constants.task;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SystemEnum {
    TASK(1L,"任务系统");
    private Long code;
    private String name;
}
