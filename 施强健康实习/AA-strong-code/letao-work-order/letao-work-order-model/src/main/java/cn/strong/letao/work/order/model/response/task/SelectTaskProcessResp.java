package cn.strong.letao.work.order.model.response.task;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author Mars
 * @date 2023/4/23 11:23
 */
@Data
@ApiModel(value = "查询任务处理过程分页响应")
public class SelectTaskProcessResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("任务类型")
    private Integer type;

    @ApiModelProperty("流程ID")
    private Long processId;

    @ApiModelProperty("流程标题")
    private String processTitle;

    @ApiModelProperty("流程事件类型")
    private Integer processEventType;

    @ApiModelProperty("流程内容")
    private String processContent;

    @ApiModelProperty("流程状态，同任务状态")
    private Integer processState;

    @ApiModelProperty("流程子状态，同任务子状态")
    private String subState;

    @ApiModelProperty("任务子状态中的二级状态：6-过期")
    private Integer subStateSecondState;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间，格式：yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdOn;

    @ApiModelProperty("创建用户ID")
    private Long createdBy;

}
