package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2023/4/6 16:32
 */
@ApiModel("任务转派事件请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskTransferEventReq extends TaskBaseEventReq {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("转派人，即新的任务执行人")
    private Long belongUserId;

    @ApiModelProperty("内容信息, json格式")
    private String content;
}
