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
 * @date 2023/2/9 10:31
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("HIS 查询患者账户信息返回值")
public class QueryAccountVO extends HisApiResponseCommonVO implements Serializable {
	private static final long serialVersionUID = 772598140828325173L;

	@ApiModelProperty("就诊凭证类型")
	private String mdtrt_cert_type;

	@ApiModelProperty("就诊凭证号码")
	private String mdtrt_cert_no;

	@ApiModelProperty("患者费别")
	private String patient_type;

	@ApiModelProperty("余额(元)")
	private String balance;

	@ApiModelProperty("证件类型")
	private String psn_cert_type;

	@ApiModelProperty("证件号")
	private String cert_no;

	@ApiModelProperty("人员姓名")
	private String psn_name;

	@ApiModelProperty("账户类型")
	private String account_type;

	@ApiModelProperty("用户手机号")
	private String phone;
}
