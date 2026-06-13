package cn.strong.letao.work.order.model.request.task;

import cn.strong.letao.work.order.model.response.task.TaskRespDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("单日任务集")
public class ScheduleDateTimeDTO {
    @ApiModelProperty("分序列表")
    List<List<TaskRespDto>> dayScheduledDTOS;
}
