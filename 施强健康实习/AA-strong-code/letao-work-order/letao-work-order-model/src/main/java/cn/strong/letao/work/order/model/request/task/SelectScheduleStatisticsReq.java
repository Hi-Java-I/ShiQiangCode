package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author Mars
 * @date 2023/9/18 16:19
 */
@Data
@ApiModel("查询日程统计请求")
public class SelectScheduleStatisticsReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotNull(message = "开始时间不能为空")
    @ApiModelProperty(value = "开始时间，格式：yyyy-MM-dd HH:mm:ss", required = true)
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    @ApiModelProperty(value = "结束时间，格式：yyyy-MM-dd HH:mm:ss", required = true)
    private LocalDateTime endTime;

}
