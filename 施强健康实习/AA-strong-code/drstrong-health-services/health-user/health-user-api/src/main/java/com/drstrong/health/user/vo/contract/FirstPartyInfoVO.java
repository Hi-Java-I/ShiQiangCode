package com.drstrong.health.user.vo.contract;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 甲方基础信息
 *
 * @author liuqiuyi
 * @date 2022/9/16 17:04
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("甲方基础信息")
@AllArgsConstructor
@NoArgsConstructor
public class FirstPartyInfoVO implements Serializable {
	private static final long serialVersionUID = 5363745730472963648L;

	@ApiModelProperty("集团ID（0：集团性质，1：海南互联网医院，2：桐庐互联网医院）")
	private Integer agencyId;

	@ApiModelProperty("甲方名称")
	private String firstParty;
}
