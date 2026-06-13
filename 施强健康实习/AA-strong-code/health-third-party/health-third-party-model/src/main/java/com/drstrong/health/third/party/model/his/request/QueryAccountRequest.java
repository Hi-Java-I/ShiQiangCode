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
 * @date 2023/2/9 10:23
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel("查询患者账户信息")
public class QueryAccountRequest implements Serializable {
	private static final long serialVersionUID = 2991782454758790464L;

	@ApiModelProperty("就诊凭证类型（固定为 02 身份证）")
	private String mdtrt_cert_type;

	@ApiModelProperty("就诊凭证编号（身份证）")
	private String mdtrt_cert_no;

	@ApiModelProperty("证件号（身份证 ）")
	@NotEmpty(message = "证件号不能为空")
	private String cert_no;

	@ApiModelProperty("帐户类型（见字典）")
	private String account_type;

	@ApiModelProperty("操作员")
	private String operator_id;

	@ApiModelProperty("操作员姓名")
	private String operator_name;
}
