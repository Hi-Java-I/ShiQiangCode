package cn.strong.letao.work.order.model.response;
import cn.strong.letao.work.order.model.response.task.ToDoTaskResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * @Classname ScheduleInfosResp
 * @Description TODO
 * @Date 2025/7/28 16:32
 * @Created by Liangjie
 */
@Data
public class ScheduleInfosResp {

    @ApiModelProperty("日期")
    private LocalDate date;

    @ApiModelProperty("当天的日程列表")
    private List<ToDoTaskResp> taskList;
}
