package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Mars
 * @date 2023/7/31 15:50
 */
@Data
@ApiModel("任务类型配置查询请求")
public class TaskTypeConfigQueryRequest {

    @ApiModelProperty("应用ID")
    private String appId;

    @ApiModelProperty("标签类别：1-待办；2-日程")
    private Integer tagType;

    @ApiModelProperty("业务编码")
    private String businessCode;
}
