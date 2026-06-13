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
 * @date 2023/2/9 11:32
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("4.1.13查询退款结果 响应值")
public class QueryRefundResultVO extends HisApiResponseCommonVO implements Serializable {
	private static final long serialVersionUID = -7233568917352593084L;

	@ApiModelProperty("退款流水号")
	private String refund_trace_id;

	@ApiModelProperty("支付渠道退款流水号")
	private String pay_chnl_refund_sn;

	@ApiModelProperty("支付渠道流水号")
	private String pay_chnl_ord_sn;

	@ApiModelProperty("计算状态")
	private String trade_status;

	@ApiModelProperty("结算时间（yyyy-MM-dd HH:mm:ss）")
	private String setl_time;
}
