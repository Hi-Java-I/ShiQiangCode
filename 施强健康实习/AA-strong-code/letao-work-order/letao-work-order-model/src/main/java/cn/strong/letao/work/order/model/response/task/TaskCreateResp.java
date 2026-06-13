package cn.strong.letao.work.order.model.response.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2023/4/23 11:23
 */
@Data
@ApiModel(value = "任务创建响应")
public class TaskCreateResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("业务唯一ID")
    private String bizId;

    @ApiModelProperty("任务id")
    private Long taskId;
}
