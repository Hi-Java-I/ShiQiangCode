package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2023/4/24 15:19
 */
@Data
@ApiModel("查询任务处理过程列表请求")
public class SelectTaskProcessListReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("流程ID")
    private Long id;

    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("任务ID列表")
    private List<Long> taskIds;

    @ApiModelProperty("任务类型")
    private Integer type;

    @ApiModelProperty("流程事件类型列表")
    private List<Integer> processEventTypes;

}