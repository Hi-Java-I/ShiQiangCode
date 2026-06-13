package com.drstrong.health.third.party.model.his.request;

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
 * @date 2023/2/9 11:08
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel("4.1.14 结算结果查询")
public class QueryPayResultRequest implements Serializable {
	private static final long serialVersionUID = -4353049930799964089L;

	@ApiModelProperty("机构交易订单号")
	@NotEmpty(message = "机构交易订单号不能为空")
	private String org_trace_no;

	@ApiModelProperty("就诊凭证类型")
	private String mdtrt_cert_type;

	@ApiModelProperty("就诊凭证编号")
	private String mdtrt_cert_no;
}
