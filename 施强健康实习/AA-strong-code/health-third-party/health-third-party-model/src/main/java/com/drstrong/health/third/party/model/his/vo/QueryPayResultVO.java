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
 * @date 2023/2/9 11:10
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("4.1.14 结算结果查询 响应值")
public class QueryPayResultVO extends HisApiResponseCommonVO implements Serializable {
	private static final long serialVersionUID = -8379528131272795252L;

	@ApiModelProperty("机构交易订单号")
	private String org_trace_no;

	@ApiModelProperty("交易状态")
	private String trade_status;
}
