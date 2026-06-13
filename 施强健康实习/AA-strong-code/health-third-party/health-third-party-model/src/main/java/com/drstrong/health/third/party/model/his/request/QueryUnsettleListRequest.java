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
 * @date 2023/2/9 10:36
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ApiModel("4.1.10 查询患者待缴费费用列表")
public class QueryUnsettleListRequest implements Serializable {
	private static final long serialVersionUID = -2484657686632751921L;

	@ApiModelProperty("医疗机构订单号")
	private String org_trace_no;

	@ApiModelProperty("就诊凭证类型（见字典）")
	private String mdtrt_cert_type;

	@ApiModelProperty("就诊凭证编号")
	private String mdtrt_cert_no;

	@ApiModelProperty("证件号")
	@NotEmpty(message = "证件号不能为空")
	private String cert_no;

	@ApiModelProperty("患者院内证件号")
	private String his_cust_id;

	@ApiModelProperty("患者院内证件类型")
	private String his_cust_type;

	@ApiModelProperty("参考账户类型字典")
	private String account_type;

	@ApiModelProperty("查询开始日期（可空,处方日期yyyy-MM-dd）")
	private String begin_date;

	@ApiModelProperty("查询截止日期（可空,处方日期yyyy-MM-dd）")
	private String end_date;
}
