package cn.strong.letao.work.order.model.response.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author Mars
 * @date 2023/4/23 11:23
 */
@Data
@ApiModel(value = "查询任务完成进度响应")
public class TaskCompleteProgressResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("已完成任务数")
    private Long completedTaskNum;

    @ApiModelProperty("总任务数")
    private Long totalTaskNum;

}
