package cn.strong.letao.work.order.model.request.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/8/26 18:58
 */
@Data
public class SubWorkOrder {
    @ApiModelProperty("子任务id")
    private Long id;
    @ApiModelProperty("父任务id")
    private Long parentTaskId;
    @ApiModelProperty("预约单ids")
    private String cureReserveIds;
    @ApiModelProperty("患者id")
    private Long ucPatientId;
    @ApiModelProperty("患者姓名")
    private String ucPatientName;
    @ApiModelProperty("状态")
    private Integer taskStatus;
}
