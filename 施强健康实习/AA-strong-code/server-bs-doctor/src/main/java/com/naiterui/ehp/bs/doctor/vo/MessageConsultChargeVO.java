package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2022/3/28 16:12
 */
@Data
@ApiModel("医生图文诊费返回值")
public class MessageConsultChargeVO implements Serializable {
	private static final long serialVersionUID = -4818667772928962191L;

	@ApiModelProperty("医生 id,指的是老系统中的 id,注意不是用户中心的 id")
	private Long doctorId;

	@ApiModelProperty("患者 id,指的是老系统中的 id,注意不是用户中心的 id")
	private Long patientId;

	@ApiModelProperty("医生图文诊费(分)")
	private Integer price;
}
