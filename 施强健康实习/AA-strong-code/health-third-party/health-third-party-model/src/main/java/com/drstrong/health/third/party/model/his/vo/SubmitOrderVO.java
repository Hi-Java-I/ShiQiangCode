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
 * @date 2023/2/9 10:08
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("HIS 下单接口返回值")
public class SubmitOrderVO extends HisApiResponseCommonVO implements Serializable {
	private static final long serialVersionUID = -1263971034756254693L;

	@ApiModelProperty("平台订单号")
	private String order_id;

	@ApiModelProperty("医疗机构id")
	private String orgId;
}
