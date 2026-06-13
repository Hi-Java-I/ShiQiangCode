package com.naiterui.ehp.bs.cms.modules.agency.param;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

@Data
@ApiModel(value = "屏蔽商品保存入参")
public class OffGoodsParam implements Serializable {
    private static final long serialVersionUID = 977682720845663642L;
    @ApiModelProperty(value = "互联网医院ID")
    @NotNull(message = "互联网医院ID不能为空")
    private Long id;
    @ApiModelProperty(value = "合作药店ID")
    @NotNull(message = "合作药店ID不能为空")
    private Long pharmacyId;
    @ApiModelProperty(value = "skuId列表")
    private Set<Long> skuIdList;
}
