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
 * @date 2023/2/9 17:11
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("4.1.17 费用结算对总账")
public class CheckTradeRequest extends HisApiRequestCommon implements Serializable {
	private static final long serialVersionUID = 7436162874302365983L;

	@ApiModelProperty("对账开始日期（yyyy-MM-dd）")
	private String bill_date_start;

	@ApiModelProperty("对账结束日期（yyyy-MM-dd）")
	private String bill_date_end;

	@ApiModelProperty("账单类型\n" +
			"(账单类型,可选项:\n" +
			"ALL 全部对账单\n" +
			"REFUND退款对账单\n" +
			"CONSUME 消费对账单\n" +
			")")
	private String bill_type;

	@ApiModelProperty("交易总笔数")
	private String trade_num;

	@ApiModelProperty("退款中笔数")
	private String refund_num;

	@ApiModelProperty("交易总金额")
	private String trade_amt;

	@ApiModelProperty("退款中金额")
	private String refund_amt;
}
