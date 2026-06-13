package com.drstrong.health.common.vo.recom;

import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.prescription.SkuLabelInfoVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/2/12 17:31
 * @ClassName: MedicineDetailInfoDTO
 * @Description : 商品明细
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MedicineDetailInfoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("skuID")
    private Long skuId;

    @ApiModelProperty("skuID")
    private Long oldSkuId;

    @ApiModelProperty("商品编码")
    private String skuCode;

    @ApiModelProperty("老的商品编码")
    private String oldSkuCode;

    @ApiModelProperty("商品名称")
    private String skuName;

    @ApiModelProperty("互联网医院ID")
    private Long agencyId;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("价格(分)")
    private Long price;

    @ApiModelProperty("商品类型")
    private Integer skuType;

    @ApiModelProperty("sku状态")
    private Integer skuStatus;

    @ApiModelProperty("sku图片")
    private String imageUrl;

    @ApiModelProperty("sku库存信息")
    private List<SkuCanStockDTO> skuCanStockDTOList;

    @ApiModelProperty("sku标签信息")
    private List<SkuLabelInfoVO> skuLabelInfoVOList;

    @ApiModelProperty("sku对应的套餐信息")
    private List<PackageInfoDTO> packageInfoVOList;

    @ApiModelProperty("用法用量")
    private UsageDetailDTO usageDetailVO;

    @ApiModelProperty("用法用量(拼接)")
    private String usageInfo;

    @ApiModelProperty("规格")
    private String packingSpec;

    @ApiModelProperty("有效率/治愈率")
    private EffectiveRateVO effectiveRateVO;

}

