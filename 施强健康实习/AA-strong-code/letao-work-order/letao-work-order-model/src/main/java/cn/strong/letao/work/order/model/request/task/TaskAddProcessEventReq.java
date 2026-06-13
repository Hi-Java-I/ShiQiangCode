package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@ApiModel("任务添加附件和备注事件请求")
@Data
public class TaskAddProcessEventReq extends TaskBaseEventReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "任务内容信息", required = true)
    private String contentInfo;

}
