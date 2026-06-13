package com.naiterui.ehp.bs.cms.modules.pharmacy.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 三方药店合作商品
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_pharmacy_goods")
public class PharmacyGoods extends BaseEntity {

    private static final long serialVersionUID = -1514822640687344825L;

    /**
     * 是否冻结  正常
     */
    public static final int STATUS_NORMAL = 0;

    /**
     * 是否冻结  停用
     */
    public static final int STATUS_DISABLE = 1;
    /**
     * 三方药店ID
     */
    @ApiModelProperty(value = "三方药店ID")
    private Long pharmacyId;

    @ApiModelProperty(value = "商品 ID")
    private Long productId;

    @ApiModelProperty(value = "SKU ID")
    private Long skuId;

    @ApiModelProperty(value = "stock_num")
    private Integer stockNum;
    /**
     * 状态:是否停用 0:启用。1:停用
     */
    @Dict(type = "system_status")
    @ApiModelProperty(value = "状态:是否停用 0:启用。1:停用,描述使用statusDescribe")
    private Integer status;
}
