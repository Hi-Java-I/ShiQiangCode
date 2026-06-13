package cn.strong.letao.work.order.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author wangjie
 * 2023/7/6 9:31
 * 待购工单处理情况
 */
@Data
public class ToBePayDealDto {
    @ApiModelProperty("工单id")
    private Long workOrderId;

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("处方编号")
    private String serialNumber;

    @ApiModelProperty("是否处理 0:未处理 1:已处理")
    private Integer isDeal=0;
}
