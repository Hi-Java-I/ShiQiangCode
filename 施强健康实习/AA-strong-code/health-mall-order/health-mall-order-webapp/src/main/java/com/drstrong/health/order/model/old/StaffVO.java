package com.drstrong.health.order.model.old;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2022/9/21 15:52
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StaffVO implements Serializable {
	private static final long serialVersionUID = -1080394178009743233L;

	@ApiModelProperty("部门Id")
	private Long dptId;

	@ApiModelProperty("部门名称")
	private String dptName;
}
