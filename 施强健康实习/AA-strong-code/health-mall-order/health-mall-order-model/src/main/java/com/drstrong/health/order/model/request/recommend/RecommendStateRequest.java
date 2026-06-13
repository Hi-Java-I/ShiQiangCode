package com.drstrong.health.order.model.request.recommend;

import com.drstrong.health.common.enums.InstanceBuyStateEnum;
import com.drstrong.health.order.constants.constant.PrescriptionOperateConstant;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Objects;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2025/8/11 14:59
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("处方状态变动 请求对象")
public class RecommendStateRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("处方id")
    private Set<Long> recommendIds;

    @ApiModelProperty("健康处方id")
    private Set<Long> healthRecommendIds;

    @ApiModelProperty("处方状态 0-未购，1-已全部购买，2-已下单（未回调）")
    @NotNull(message = "处方状态不能为空")
    private Integer recommendStatus;

    /**
     * 转换为处方实例关联表的支付状态
     *
     * @author liuqiuyi
     * @date 2025/8/11 16:32
     */
    public Integer convertInstanceBuyState() {
        if (Objects.equals(PrescriptionOperateConstant.NO_BUY, recommendStatus)) {
            return InstanceBuyStateEnum.UN_PURCHASED.getValue();
        } else if (Objects.equals(PrescriptionOperateConstant.ALL_BUY, recommendStatus)) {
            return InstanceBuyStateEnum.ALL_PURCHASE.getValue();
        } else if (Objects.equals(PrescriptionOperateConstant.WAIT_PAY, recommendStatus)) {
            return InstanceBuyStateEnum.HAS_ORDER_NO_PAY.getValue();
        }
        throw new RuntimeException("转换处方实例关联表的支付状态异常");
    }
}
