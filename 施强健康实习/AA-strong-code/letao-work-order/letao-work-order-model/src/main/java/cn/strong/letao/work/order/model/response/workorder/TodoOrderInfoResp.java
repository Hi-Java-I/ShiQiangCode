package cn.strong.letao.work.order.model.response.workorder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;


/**
 * @author wuheng
 *
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@ApiModel(value = "待办工单返回信息")
public class TodoOrderInfoResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "工单id")
    private Long workOrderId;

    @ApiModelProperty(value = "工单完成时间")
    private LocalDateTime completeTime;

    @ApiModelProperty(value = "工单状态")
    private Integer workOrderStatus;

    @ApiModelProperty(value = "待办工单id")
    private Long toDoworkOrderId;

}
