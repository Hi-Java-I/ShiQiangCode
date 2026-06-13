package com.drstrong.health.common.vo.combination;

import com.drstrong.health.common.vo.recom.PackageInfoDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/15 14:53
 * @ClassName: CalculateCombinationTotalPriceVO
 * @Description : 计算组合方价格VO返回
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CalculateCombinationTotalPriceVO {

    @ApiModelProperty("是否使用套餐")
    private Boolean activityPackageFlag = Boolean.FALSE;

    @ApiModelProperty("套餐明细")
    private List<PackageInfoDTO> packageInfoDTOList;

    @ApiModelProperty("总价")
    private BigDecimal totalPrice;

}
