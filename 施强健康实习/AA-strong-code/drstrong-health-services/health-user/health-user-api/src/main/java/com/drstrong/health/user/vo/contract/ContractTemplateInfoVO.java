package com.drstrong.health.user.vo.contract;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 合同模板基础信息
 *
 * @author liuqiuyi
 * @date 2022/9/16 17:10
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("合同模板基础信息")
@AllArgsConstructor
@NoArgsConstructor
public class ContractTemplateInfoVO implements Serializable {

	private static final long serialVersionUID = 5541272773762069025L;

	@ApiModelProperty("模板编号")
	private String templateCode;

	@ApiModelProperty("模板名称")
	private String templateName;
}
