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
 * @date 2023/2/9 17:13
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("4.1.18 费用结算对明细账")
public class CheckTradeDetRequest extends HisApiRequestCommon implements Serializable {
	private static final long serialVersionUID = 6845672408062183654L;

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
}
