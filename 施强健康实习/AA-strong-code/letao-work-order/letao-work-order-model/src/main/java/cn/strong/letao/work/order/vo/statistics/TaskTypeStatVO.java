package cn.strong.letao.work.order.vo.statistics;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2022/9/22 23:42
 */
@ApiModel("任务类型维度的统计 VO")
@Data
public class TaskTypeStatVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("任务类型")
    private Integer type;

    @ApiModelProperty("任务类型名称")
    private String typeName;

    @ApiModelProperty("该任务类型的任务数量")
    private Integer taskCnt;

    @ApiModelProperty("各任务状态对应的任务统计VO")
    private TaskStateStatVO stateStatVO = new TaskStateStatVO();

    public Integer getTaskCnt() {
        return stateStatVO.getTotalTaskCnt();
    }
}
