package cn.strong.letao.work.order.model.response.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author Mars
 * @date 2023/4/23 11:23
 */
@Data
@ApiModel(value = "任务处理情况响应")
public class TaskHandlingStatResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("统计日期")
    @JsonFormat(pattern = "MM-dd", timezone = "GMT+8")
    private Date statDate;

    @ApiModelProperty("新增任务数量")
    private Integer createTaskCnt = 0;

    @ApiModelProperty("已完成任务数量")
    private Integer completedTaskCnt = 0;

    @ApiModelProperty("已超时任务数量")
    private Integer overtimeTaskCnt = 0;

}
