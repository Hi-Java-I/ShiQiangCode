package com.drstrong.health.order.model.response.order;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/2/12 14:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("订单扩展信息")
public class OrderExtendResponse implements Serializable {
	private static final long serialVersionUID = -8121170237043594495L;

	@ApiModelProperty("西药处方详情")
	private List<RecommDetailResponse> westernRecommDetailResponseList;
}
