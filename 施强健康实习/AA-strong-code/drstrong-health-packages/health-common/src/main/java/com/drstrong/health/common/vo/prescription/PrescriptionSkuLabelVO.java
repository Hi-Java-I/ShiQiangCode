package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author zhangzhenwu
 */
@Data
public class PrescriptionSkuLabelVO implements Serializable {

    private static final long serialVersionUID = -273302561821324109L;

    @ApiModelProperty("标签 id")
    private Long id;

    @ApiModelProperty("标签名称")
    private String labelName;

    @ApiModelProperty("店铺id")
    private Long storeId;

    @ApiModelProperty("标签类型,和sku的类型字段一致")
    private Integer labelType;

    @ApiModelProperty("标签icon")
    private String icon;

    @ApiModelProperty("后台品类ID")
    private Long backstageCategoryId;

    @ApiModelProperty("后台品类名称/一级")
    private String backstageCategoryName;

    @ApiModelProperty("是否为系统默认：1-系统默认值，2-自定义 @see SystemFlagEnum")
    private Integer systemFlag;
}
