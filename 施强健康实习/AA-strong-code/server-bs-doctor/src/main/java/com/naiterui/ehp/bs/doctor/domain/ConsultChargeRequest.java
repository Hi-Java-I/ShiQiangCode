package com.naiterui.ehp.bs.doctor.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * 医生问诊诊费获取入参
 *
 * @author liuqiuyi
 * @date 2022/3/29 11:43
 */
@Data
@ApiModel("医生问诊诊费获取入参")
public class ConsultChargeRequest implements Serializable {
	private static final long serialVersionUID = -3654025448401195481L;

	@ApiModelProperty("医生 id,注意是老的医生 id,不是用户中心的 uid")
	private Set<Long> doctorIds;

	@ApiModelProperty("患者 id,注意是用户中心的 uid")
	private Long patientId;
}
