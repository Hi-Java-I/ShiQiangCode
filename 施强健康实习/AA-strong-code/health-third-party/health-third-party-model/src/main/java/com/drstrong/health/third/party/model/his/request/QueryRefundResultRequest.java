package com.drstrong.health.third.party.model.his.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2023/2/9 11:30
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel("4.1.13 查询退款结果")
public class QueryRefundResultRequest extends HisApiRequestCommon implements Serializable {
	private static final long serialVersionUID = -2556913644476562955L;

	@ApiModelProperty("外部退款流水号，到时候查询退款结果根据此订单号可以进行查询，每个机构内保证唯一")
	private String out_refund_no;
}
