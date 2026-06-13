package com.naiterui.ehp.bs.cms.modules.inventory.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description PharmacyInventoryVO
 * @since 2023/9/5
 */
@Data
public class PharmacyInventoryVO implements Serializable {

    public static final Integer RECOMTYPE_MEDICINE = 1;

    public static final Integer RECOMTYPE_HEALTH = 3;

    @ApiModelProperty(value = "三方药店sku编码")
    private String number;

    @ApiModelProperty(value = "sku名称")
    private String skuName;

    @ApiModelProperty(value = "skuID")
    private Long skuId;

    @ApiModelProperty(value = "sku编码")
    private String skuCode;

    @ApiModelProperty(value = "处方类型")
    private Integer recomType;

    @ApiModelProperty(value = "三方库存数量")
    private Integer pharmacyInventory = 0;

    @ApiModelProperty(value = "未入库数量")
    private Integer notPutStorageInventory;

}
