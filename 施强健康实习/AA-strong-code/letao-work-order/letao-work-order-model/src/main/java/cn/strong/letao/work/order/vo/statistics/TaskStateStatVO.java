package cn.strong.letao.work.order.vo.statistics;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2022/9/22 23:42
 */
@ApiModel("各任务状态对应的任务统计VO")
@Data
public class TaskStateStatVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("待处理任务数量（包括待处理、处理中）")
    private Integer pendingTaskCnt = 0;

    @ApiModelProperty("已完成任务数量")
    private Integer completedTaskCnt = 0;

    @ApiModelProperty("已失效任务数量")
    private Integer invalidTaskCnt = 0;

    @JsonIgnore
    public Integer getTotalTaskCnt() {
        return pendingTaskCnt + completedTaskCnt + invalidTaskCnt;
    }
}
