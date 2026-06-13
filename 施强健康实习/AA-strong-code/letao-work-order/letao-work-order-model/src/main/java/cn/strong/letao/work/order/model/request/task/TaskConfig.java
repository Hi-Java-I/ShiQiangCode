package cn.strong.letao.work.order.model.request.task;

import lombok.Data;

import java.io.Serializable;

/**
 * 任务类型配置
 *
 * @author szz
 */
@Data
public class TaskConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer taskCheckConfigType;

    private Integer taskTargetState;
}
