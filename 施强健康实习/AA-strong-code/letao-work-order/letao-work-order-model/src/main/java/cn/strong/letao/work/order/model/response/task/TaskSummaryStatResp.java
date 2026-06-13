package cn.strong.letao.work.order.model.response.task;

import cn.strong.letao.work.order.vo.statistics.TaskDurationStatVO;
import cn.strong.letao.work.order.vo.statistics.TaskTypeStatVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author Mars
 * @date 2023/4/23 11:23
 */
@Data
@ApiModel(value = "任务概要统计响应")
public class TaskSummaryStatResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("任务类型维度的统计列表")
    private List<TaskTypeStatVO> taskTypeStats;

    @ApiModelProperty("处理时长维度的统计列表")
    private List<TaskDurationStatVO> taskDurationStats;

}
