package com.drstrong.health.message.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 状态枚举值
 *
 * @author liuqiuyi
 * @date 2022/9/20 11:36
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel("状态信息")
@AllArgsConstructor
@NoArgsConstructor
public class StatusVO implements Serializable {
	private static final long serialVersionUID = 750262799555308849L;

	@ApiModelProperty("状态code")
	private String code;

	@ApiModelProperty("状态值")
	private String value;
}
