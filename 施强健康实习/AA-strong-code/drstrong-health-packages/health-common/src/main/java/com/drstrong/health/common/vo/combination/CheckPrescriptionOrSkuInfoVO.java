package com.drstrong.health.common.vo.combination;

import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.recom.MedicineDetailInfoDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/1/15 20:32
 * @ClassName: CheckPrescriptionOrSkuInfoVO
 * @Description : 协定方 | SKU 信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CheckPrescriptionOrSkuInfoVO {

    @ApiModelProperty("sku类型，参照ProductTypeEnum")
    private Integer skuType;

    @ApiModelProperty("协定方明细")
    private PrescriptionVO prescriptionVO;

    @ApiModelProperty("商品明细")
    private MedicineDetailInfoDTO skuInfoVO;
}
