package com.drstrong.health.order.model.request.order;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/2/12 14:47
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("查询订单扩展信息的入参对象")
public class QueryOrderExtendRequest implements Serializable {
	private static final long serialVersionUID = -3326637292248539527L;

	@ApiModelProperty("用户id，非必填，本期迭代中是为了兼容蓝绿发布")
	private Long ucUserId;

	@ApiModelProperty("虚拟父订单编号")
	private Set<String> orderCombineSnList;
}
