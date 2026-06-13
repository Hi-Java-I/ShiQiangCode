package com.naiterui.ehp.bs.cms.modules.wms.vo;

import java.util.List;

import lombok.Data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 *
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-06-11 15:54
 * @since 1.0.0
 */
@Data
@ApiModel(description = "SKU管理VO")
public class SkuManageVO implements java.io.Serializable {

    private static final long serialVersionUID = -6928661499982001777L;
    /**
     * 药品相关信息
     */
    @ApiModelProperty(value = "药品相关信息")
    private MedicineVO medicine;

    /**
     * sku 列表
     */
    @ApiModelProperty(value = "sku 列表")
    private List<SkuVO> list;
}
