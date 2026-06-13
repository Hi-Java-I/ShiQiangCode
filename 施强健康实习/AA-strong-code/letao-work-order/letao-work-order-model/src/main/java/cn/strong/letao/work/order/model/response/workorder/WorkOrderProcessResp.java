package cn.strong.letao.work.order.model.response.workorder;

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
@ApiModel(value = "工单处理过程响应对象")
public class WorkOrderProcessResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("处理过程ID")
    private Long id;

    @ApiModelProperty("工单ID")
    private Long workorderId;

    @ApiModelProperty("工单类型：1001-BD；1002-医助")
    private Integer workorderType;

    @ApiModelProperty("流程标题")
    private String processTitle;

    @ApiModelProperty("流程事件类型")
    private Integer processEventType;

    @ApiModelProperty("流程状态，同任务状态")
    private Integer processState;

    @ApiModelProperty("流程内容")
    private String content;

    @ApiModelProperty("创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdOn;

}
