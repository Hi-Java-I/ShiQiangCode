package cn.strong.letao.work.order.model.dto;

import cn.strong.letao.work.order.model.request.task.TaskCreateEventReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Mars
 * @date 2023/9/15 19:55
 */
@ApiModel("延时任务列表对象")
@Data
public class DelayTaskDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("执行时间")
    private LocalDateTime actionTime;

    @ApiModelProperty("是否创建子任务")
    private Boolean hasChildTask;

    @URL(regexp = "^(https?)://.*$", message = "不合法的钩子回调URL")
    @ApiModelProperty("钩子回调URL")
    private String hookUrl;

    @ApiModelProperty("延时任务创建请求列表")
    private List<TaskCreateEventReq> delayTaskReqList;

}
