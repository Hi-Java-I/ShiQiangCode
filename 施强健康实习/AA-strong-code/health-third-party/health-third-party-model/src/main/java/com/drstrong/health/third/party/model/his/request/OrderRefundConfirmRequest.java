package com.drstrong.health.third.party.model.his.request;

import com.drstrong.health.payment.model.request.BaseRefundNotifyBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2023/2/9 11:23
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel("4.1.16机构退款确认")
public class OrderRefundConfirmRequest implements Serializable, BaseRefundNotifyBO {
	private static final long serialVersionUID = 8921055765968424550L;

	@ApiModelProperty("外部退款流水号，到时候查询退款结果根据此订单号可以进行查询，每个机构内保证唯一")
	@NotEmpty(message = "退款流水号不能为空")
	private String out_refund_no;

	@ApiModelProperty("退款流水号")
	private String refund_trace_id;

	@ApiModelProperty("支付渠道退款流水号")
	private String pay_chnl_refund_sn;

	@ApiModelProperty("支付渠道流水号")
	private String pay_chnl_ord_sn;

	@ApiModelProperty("交易状态")
	private String trade_status;

	@ApiModelProperty("结算时间（yyyy-MM-dd HH:mm:ss）")
	private String setl_time;
}
