package com.drstrong.health.common.dto.postsale;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zzw
 */
@Data
@ApiModel("处方售后信息DTO")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PrescriptionPostsaleInfoDTO implements Serializable {

    private static final long serialVersionUID = -5249969136433862497L;

    @ApiModelProperty(value = "订单编号")
    private String orderSn;

    @ApiModelProperty(value = "售后单ID")
    private Long salesId;

    @ApiModelProperty(value = "处方id")
    private Long recomId;

    @ApiModelProperty(value = "售后编号")
    private String salesSn;

    @ApiModelProperty(value = "售后类型(0:未收货，仅退款,1:已收货，仅退款,2:已收货，退款退货")
    private Integer salesType;

    @ApiModelProperty(value = "售后状态(0:待收货,1:待退款,2:已退款,3:已取消)")
    private Integer salesStatus;

    @ApiModelProperty(value = "退款总额(分)")
    private Integer salesPay;

    @ApiModelProperty(value = "邮费(分)")
    private Integer freight;

    @ApiModelProperty(value = "售后单商品明细")
    private List<PostSaleOrderItemDTO> postSaleOrderItemList;
}
