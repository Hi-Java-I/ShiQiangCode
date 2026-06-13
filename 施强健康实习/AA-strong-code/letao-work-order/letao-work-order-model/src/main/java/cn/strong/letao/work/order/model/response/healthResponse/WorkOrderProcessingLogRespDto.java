package cn.strong.letao.work.order.model.response.healthResponse;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 工单处理过程
 */
@ApiModel("工单处理过程")
@Data
public class WorkOrderProcessingLogRespDto implements Serializable {

    @ApiModelProperty("操作时间")
    private Date operationTime;

    @ApiModelProperty("操作人")
    private String operateAccount;

    @ApiModelProperty("操作人ERP档案号")
    private String operateErpSn;

    @ApiModelProperty("操作行为")
    private Integer operateAction;

    @ApiModelProperty("流转对象")
    private String processorName;

    @ApiModelProperty("详情")
    private String detail;

    @ApiModelProperty("流程ID")
    private Long processId;

    @ApiModelProperty("流程标题")
    private String processTitle;

    @ApiModelProperty("创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdOn;

    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("工单类型")
    private Integer workorderType;

    @ApiModelProperty("流程事件类型")
    private Integer processEventType;

}
