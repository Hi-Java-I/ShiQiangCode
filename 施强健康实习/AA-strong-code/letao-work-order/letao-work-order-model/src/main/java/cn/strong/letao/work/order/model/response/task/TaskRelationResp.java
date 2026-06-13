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
@ApiModel(value = "查询任务关联响应")
public class TaskRelationResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("关联id")
    private Long id;

    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("关联资源ID")
    private Long relationId;

    @ApiModelProperty("关联类型")
    private Long relationType;

}
