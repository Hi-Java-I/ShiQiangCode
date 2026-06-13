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
 * @date 2023/2/8 16:31
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("频次信息同步 DTO")
public class FrequencySyncRequest extends HisApiRequestCommon implements Serializable {
	private static final long serialVersionUID = -6613195038670921753L;

	@ApiModelProperty("频次编码")
	private String frqu_id;

	@ApiModelProperty("频次名称，例如：一天一次/一天两次")
	private String frqu_name;
}
