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
 * @date 2023/2/9 09:52
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@ApiModel("支付下单 DTO")
public class SubmitOrderRequest extends HisApiRequestCommon implements Serializable {
	private static final long serialVersionUID = -1335259899837614750L;

	@ApiModelProperty("院内证件类型")
	private String his_cust_type;

	@ApiModelProperty("院内证件号")
	private String his_cust_id;

	@ApiModelProperty("用户手机号")
	private String phone;

	@ApiModelProperty("应用类型(见字典)")
	private String app_type;

	@ApiModelProperty("医疗机构订单号（通过这个单号来回查该订单的待结算信息）")
	private String org_trace_no;

	@ApiModelProperty("用户名")
	private String patient_name;

	@ApiModelProperty("证件类型")
	private String id_type;

	@ApiModelProperty("证件号")
	private String id_no;

	@ApiModelProperty("金额（单位元）")
	private String amount;

	@ApiModelProperty("科室名称")
	private String dept_name;

	@ApiModelProperty("科室编码")
	private String dept_code;

	@ApiModelProperty("医生姓名")
	private String dr_name;

	@ApiModelProperty("医生编码")
	private String dr_no;

	@ApiModelProperty("插件授权获取的token")
	private String psn_token;
}
