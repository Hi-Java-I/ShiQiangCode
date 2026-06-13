package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 任务状态设置基类
 * 
 * @author Mars
 * @date 2023/4/6 16:33
 */
@Data
public class TaskBaseStateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "任务状态")
    private Integer state;
}
