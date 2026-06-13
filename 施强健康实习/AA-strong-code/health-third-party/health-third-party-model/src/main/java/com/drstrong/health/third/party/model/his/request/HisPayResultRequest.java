package com.drstrong.health.third.party.model.his.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2023/2/9 11:14
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ApiModel("4.1.15 订单支付结果查询")
public class HisPayResultRequest implements Serializable {
	private static final long serialVersionUID = -6066172598451751971L;

	@ApiModelProperty("机构交易订单号")
	private String org_trace_no;

	@ApiModelProperty("支付平台订单号（org_trace_no和order_id必有一个不能为空）")
	private String order_id;

	@ApiModelProperty("就诊凭证类型")
	private String mdtrt_cert_type;

	@ApiModelProperty("就诊凭证编号")
	private String mdtrt_cert_no;
}
