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
 * @date 2023/2/9 11:18
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel("4.1.12退款申请")
public class OrderRefundRequest extends HisApiRequestCommon implements Serializable {
	private static final long serialVersionUID = 6002915239426450630L;

	@ApiModelProperty("机构交易订单号")
	private String org_trace_no;

	@ApiModelProperty("退款原因")
	private String refund_reason;

	@ApiModelProperty("外部退款流水号，到时候查询退款结果根据此订单号可以进行查询，每个机构内保证唯一")
	private String out_refund_no;

	@ApiModelProperty("机构退款流水号（自行调用机构系统进行退款后机构的退款订单号）")
	private String org_refund_sn;
}
