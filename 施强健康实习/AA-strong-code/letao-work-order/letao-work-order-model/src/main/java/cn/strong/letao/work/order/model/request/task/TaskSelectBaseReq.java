package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * @author szz
 * @date 2023/6/1 10:00
 */
@Data
@ApiModel("任务查询请求")
public class TaskSelectBaseReq {

    @ApiModelProperty("任务类型")
    private List<Long> taskTypes;

    @ApiModelProperty(value = "任务状态")
    private Integer state;

    @ApiModelProperty(value = "任务状态列表")
    private List<Integer> states;

    @ApiModelProperty(value = "任务子状态：6-过期")
    private Integer subStateSecondState;

    @ApiModelProperty("开始时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @ApiModelProperty("或者任务ID列表")
    private Set<Long> orTaskIds;

}
