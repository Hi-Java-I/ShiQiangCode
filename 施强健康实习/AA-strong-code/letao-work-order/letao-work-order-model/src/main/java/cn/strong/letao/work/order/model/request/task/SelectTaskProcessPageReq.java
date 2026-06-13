package cn.strong.letao.work.order.model.request.task;

import cn.strong.common.base.SortedPageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2023/4/24 15:19
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("查询任务处理过程分页请求")
public class SelectTaskProcessPageReq extends SortedPageRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "任务ID")
    private Long taskId;

    @ApiModelProperty(value = "任务ID列表")
    private List<Long> taskIds;

    @ApiModelProperty("任务类型")
    private Integer type;

}