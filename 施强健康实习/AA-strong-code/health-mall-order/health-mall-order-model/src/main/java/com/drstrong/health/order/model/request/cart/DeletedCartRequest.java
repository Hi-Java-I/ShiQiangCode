package com.drstrong.health.order.model.request.cart;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * 删除购物车入参
 *
 * @author liuqiuyi
 * @date 2021/12/7 14:08
 */
@Data
@ApiModel("删除购物车入参")
public class DeletedCartRequest implements Serializable {
	private static final long serialVersionUID = 6416884317227490943L;

	@ApiModelProperty("购物车 id")
	private Set<Long> shopCartIdList;

	@ApiModelProperty("健康辅助方 id")
	private Set<Long> prescriptionIdList;

	@ApiModelProperty(value = "用户 id", hidden = true)
	private Long userId;
}
