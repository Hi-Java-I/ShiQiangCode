package com.drstrong.health.third.party.model.his.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
 * @date 2023/2/9 11:16
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("4.1.15 订单支付结果查询")
public class HisPayResultVO extends HisApiResponseCommonVO implements Serializable {
	private static final long serialVersionUID = -3820148178982975823L;

	@ApiModelProperty("机构交易订单号")
	private String org_trace_no;

	@ApiModelProperty("交易状态(见字典)")
	private String trade_status;

	@ApiModelProperty("支付平台订单号")
	private String order_id;
}
