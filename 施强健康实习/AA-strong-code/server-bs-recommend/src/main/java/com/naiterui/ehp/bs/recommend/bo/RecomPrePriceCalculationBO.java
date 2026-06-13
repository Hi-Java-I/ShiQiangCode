package com.naiterui.ehp.bs.recommend.bo;

import com.drstrong.health.product.model.dto.product.MedicinePriceInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RecomPrePriceCalculationBO {

    @ApiModelProperty("推荐处方编码")
    private String prescriptionSn;

    @ApiModelProperty("推荐处方数量")
    private Integer quantity;

    @ApiModelProperty("药品信息")
    private List<MedicinePriceInfoVO> medicinePriceInfoVOS;

}
