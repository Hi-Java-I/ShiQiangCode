package cn.strong.letao.work.order.model.request.task;

import cn.strong.letao.work.order.model.response.task.TaskRespDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
@Data
@ApiModel("周任务集")
public class ScheduleWeekDTO {
    @ApiModelProperty("每周任务集，按日区分")
    List<List<List<TaskRespDto>>> dayScheduledDTOS;
}
