package com.naiterui.ehp.bs.cms.modules.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("p_product_apply_attribute")
@ApiModel(description = "商品申请属性")
public class ProductApplyAttribute extends BaseEntity {
	
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("商品申请ID")
    private Long applyId;
    
    @ApiModelProperty("分类属性项ID")
    private Long attributeItemId;
    
    @ApiModelProperty(value = "属性值")
    private String attributeValue;
    
}
