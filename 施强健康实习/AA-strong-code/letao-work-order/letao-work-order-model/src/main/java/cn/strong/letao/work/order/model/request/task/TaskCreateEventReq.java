package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.validator.constraints.Length;

import java.util.Map;

@ApiModel("任务创建事件请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskCreateEventReq extends TaskEditEventReq {
    private static final long serialVersionUID = 1L;

    @Length(max = 32, message = "业务唯一id不能超过32个字")
    @ApiModelProperty("业务唯一id")
    private String bizId;

    @Length(max = 300, message = "超时信息文案不能超过300个字")
    @ApiModelProperty("自定义待办/日程的超时信息文案")
    private String timeoutText;

    @ApiModelProperty(value = "源任务id", hidden = true)
    private Long sourceTaskId;

    @ApiModelProperty("是否需要唯一性校验")
    private Boolean hasUniqueCheck;

    @Length(max = 20, message = "标签文案不能超过20个字")
    @ApiModelProperty("标签文案")
    private String labelText;

    @ApiModelProperty(value = "是否创建健康待办")
    private Boolean hasCreateHealthTodo;

    @ApiModelProperty(value = "健康待办跳转链接")
    private String healthTodoUrl;

    @ApiModelProperty(value = "额外参数，供原生端处理")
    private Map<String, String> extraConfigs;

}


