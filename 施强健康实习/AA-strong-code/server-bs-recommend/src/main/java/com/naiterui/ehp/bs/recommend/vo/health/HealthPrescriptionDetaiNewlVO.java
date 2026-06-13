package com.naiterui.ehp.bs.recommend.vo.health;

import com.drstrong.health.postsale.old.domain.vo.OrderInfoVO;
import com.drstrong.health.postsale.old.domain.vo.PostSaleRelatedVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "健康辅助方详情")
public class HealthPrescriptionDetaiNewlVO {

    @ApiModelProperty(value = "订单信息")
    private List<OrderInfoVO> orderInfoVOS;

    @ApiModelProperty(value = "售后信息")
    private List<PostSaleRelatedVO> postSaleVOS;

}
