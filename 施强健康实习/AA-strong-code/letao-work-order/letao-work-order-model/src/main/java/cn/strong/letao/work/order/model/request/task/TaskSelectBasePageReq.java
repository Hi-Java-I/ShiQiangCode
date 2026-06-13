package cn.strong.letao.work.order.model.request.task;

import cn.strong.common.base.SortedPageRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author szz
 * @date 2023/6/1 10:00
 */
@Data
@ApiModel("任务查询请求分页请求")
public class TaskSelectBasePageReq extends SortedPageRequest implements Serializable {
    @ApiModelProperty("任务类型")
    private List<Integer> taskTypes;

    @ApiModelProperty(value = "任务状态列表")
    private List<Integer> states;

    @ApiModelProperty(value = "任务子状态：6-过期")
    private Integer subStateSecondState;

    @ApiModelProperty("开始时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty("结束时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
