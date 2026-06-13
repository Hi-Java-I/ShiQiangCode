package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2023/4/6 16:32
 */
@ApiModel("任务完成事件请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskCompleteEventReq extends TaskBaseEventReq {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("内容信息")
    private String content;

    @ApiModelProperty("拓展信息")
    private String extraInfo;
}
