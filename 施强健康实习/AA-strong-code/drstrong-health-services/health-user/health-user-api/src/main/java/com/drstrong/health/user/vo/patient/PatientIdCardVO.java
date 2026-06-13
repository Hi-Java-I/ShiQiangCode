package com.drstrong.health.user.vo.patient;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * @author Mars
 * @description 患者VO
 * @createDate 2021/9/1 20:56
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class PatientIdCardVO extends PatientVO implements Serializable {
	private static final long serialVersionUID = -3140903660927106413L;

	@ApiModelProperty("身份证号")
	private String idCard;
}
