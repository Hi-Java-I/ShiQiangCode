/**
 * Copyright (c) 2019, zhonglian . All rights reserved. Use is subject to license terms.
 */
package com.drstrong.health.common.model;

import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
public class EventUser implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty("用户类型")
	private Integer userType = 0;

	@ApiModelProperty("用户ID")
	private Long userId = 0L;

	@ApiModelProperty("用户erpSn")
	private String userSn = StrUtil.EMPTY;

	@ApiModelProperty("领导erpID")
	private String leaderSn = StrUtil.EMPTY;

	@ApiModelProperty("姓名")
	private String userName = StrUtil.EMPTY;

	@ApiModelProperty("领导姓名")
	private String leaderName = StrUtil.EMPTY;

	@ApiModelProperty("部门Id")
	private Long dptId = 0L;

	@ApiModelProperty("部门名称")
	private String dptName = StrUtil.EMPTY;

	@ApiModelProperty(value = "架构层级")
	private String content = StrUtil.EMPTY;

	@ApiModelProperty(value = "岗位类型")
	private Long jobType = 0L;

	@ApiModelProperty(value = "BD部门")
	private Integer bdDepart = 0;

}
