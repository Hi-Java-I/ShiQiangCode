package com.drstrong.health.common.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 公共的分页入参
 *
 * @author liuqiuyi
 * @date 2022/9/16 17:41
 */
@Data
@ApiModel("分页请求对象")
public class PageRequestDTO implements Serializable {
	private static final long serialVersionUID = -2847454155419084991L;

	private static final int DFT_CUR_PAGE = 1;
	private static final int DFT_PAGE_SIZE = 10;

	@ApiModelProperty("分页页码，从1开始")
	private Integer pageNo = DFT_CUR_PAGE;

	@ApiModelProperty("分页大小，默认每页10条记录")
	private Integer pageSize = DFT_PAGE_SIZE;
}