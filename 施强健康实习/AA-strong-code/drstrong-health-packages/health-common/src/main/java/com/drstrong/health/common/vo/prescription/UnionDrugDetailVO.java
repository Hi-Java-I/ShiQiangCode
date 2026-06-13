package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.dto.prescription.UsageDosageDTO;
import com.drstrong.health.common.vo.mall.MedicationDefaultUsageVO;
import com.drstrong.health.common.vo.recom.PackageInfoDTO;
import com.drstrong.health.common.vo.recom.ProductListInfoVO;
import com.drstrong.health.common.vo.recom.SkuCanStockDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author zhangzhenwu
 */
@Data
public class UnionDrugDetailVO {

    @ApiModelProperty("联合用药编码")
    private String unionDrugCode;

    @ApiModelProperty("联合用药名称")
    private String unionDrugName;

    @ApiModelProperty("联合用药数量")
    private Integer unionDrugNum;

    @ApiModelProperty("联合用药类型")
    private Integer unionDrugType;

    @ApiModelProperty("用法用量(拼接)")
    private String usageInfo;

    @ApiModelProperty("用法用量")
    private UsageDosageVO usageDosage;

    @ApiModelProperty("联合用药明细")
    private List<SkuInfoVO> skuInfoVOList;

    @ApiModelProperty("状态")
    private Integer state;

    /**
     * 上下架、失效、库存不足
     */
    @ApiModelProperty("状态描述")
    private String stateDesc;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("药品明细信息")
    public static class SkuInfoVO implements Serializable {

        @ApiModelProperty("skuID")
        private Long skuId;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("sku状态")
        private Integer skuStatus;

        @ApiModelProperty("sku图片")
        private String imageUrl;

        @ApiModelProperty("药品数量")
        private Integer quantity;

        @ApiModelProperty("药品价格")
        private BigDecimal price;

        @ApiModelProperty("默认用法用量")
        private MedicationDefaultUsageVO medicationDefaultUsageVO;

        @ApiModelProperty("用法用量(拼接)")
        private String usageInfo;

        @ApiModelProperty("sku库存信息")
        private List<SkuCanStockDTO> skuCanStockDTOList;

        @ApiModelProperty("sku标签信息")
        private List<SkuLabelInfoVO> skuLabelInfoVOList;

        @ApiModelProperty("sku套餐信息")
        private List<PackageInfoDTO> skuPackageInfoDTOList;

        @ApiModelProperty("互联网医院ID")
        private Integer agencyId;

    }

}
