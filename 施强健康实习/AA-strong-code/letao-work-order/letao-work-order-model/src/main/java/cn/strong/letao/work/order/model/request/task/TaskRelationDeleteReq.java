package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2023/4/6 16:32
 */
@ApiModel("任务关联删除请求")
@Data
public class TaskRelationDeleteReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "任务id不能为空")
    @ApiModelProperty("任务id")
    private Long taskId;

    @ApiModelProperty("关联关系列表")
    private List<Integer> relationTypes;

    @ApiModelProperty("是否删除关联任务")
    private Boolean hasDeleteRelationTask;

}
