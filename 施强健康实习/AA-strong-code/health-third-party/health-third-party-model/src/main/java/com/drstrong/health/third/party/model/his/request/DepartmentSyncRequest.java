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
 * @date 2023/2/8 16:16
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("部门信息同步 DTO")
public class DepartmentSyncRequest extends HisApiRequestCommon implements Serializable {
	private static final long serialVersionUID = -1716809815956079237L;

	@ApiModelProperty("科室编码")
	private String dept_id;

	@ApiModelProperty("科室名称")
	private String dept_name;
}
