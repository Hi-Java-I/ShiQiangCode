package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2023/4/24 15:19
 */
@Data
@ApiModel("查询各任务的最新处理过程列表请求")
public class SelectLatestTaskProcessListReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotEmpty(message = "任务ID列表不能为空")
    @ApiModelProperty("任务ID列表")
    private List<Long> taskIds;

}