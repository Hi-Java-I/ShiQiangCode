package com.drstrong.health.order.model.vo;

import com.drstrong.health.order.constants.enums.CanNotOrderReasonEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @ClassName: OrderAuditControlVO
 * @Author:fant
 * @Description: 人工审核控制vo
 * @Date:Create in 13:55 2022/11/11
 * @version: v1.0
 */
@EqualsAndHashCode(callSuper = false)
@Data
@ApiModel("人工审核控制")
public class OrderAuditControlVO implements Serializable {
    private static final long serialVersionUID = 6342817352702056314L;

    @ApiModelProperty("操作类型")
    @NotNull
    private Integer operateType;

    @ApiModelProperty("操作人")
    private Long operator;

    @ApiModelProperty("操作人名称")
    private String operatorName;

    @ApiModelProperty("操作原因")
    private String reason;

    @NotBlank
    @ApiModelProperty("订单编号")
    private String orderSn;

}
