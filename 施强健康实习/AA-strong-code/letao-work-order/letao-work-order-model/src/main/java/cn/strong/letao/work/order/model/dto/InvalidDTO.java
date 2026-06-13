package cn.strong.letao.work.order.model.dto;

import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author wangjie
 * 2023/3/21 15:00
 */
@Data
@ApiModel("工单失效DTO")
public class InvalidDTO implements Serializable {

    @ApiModelProperty(value = "失效的工单id", required = true)
    private Long workOrderId;

    @ApiModelProperty(value = "失效子状态")
    private Integer secondState;

    @ApiModelProperty(value = "失效事件类型")
    private Integer eventType;

    @ApiModelProperty("流程标题")
    private String processTitle;

    @ApiModelProperty(value = "工单内容", required = true)
    private WorkOrderContent content;

}
