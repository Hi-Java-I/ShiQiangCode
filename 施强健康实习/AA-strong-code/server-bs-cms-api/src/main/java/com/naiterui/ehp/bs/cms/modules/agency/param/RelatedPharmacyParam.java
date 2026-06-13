package com.naiterui.ehp.bs.cms.modules.agency.param;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel(value = "关联药店入参")
public class RelatedPharmacyParam implements Serializable {
    private static final long serialVersionUID = 977682720845663642L;
    @ApiModelProperty(value = "互联网医院ID")
    @NotNull(message = "互联网医院ID不能为空")
    private Long id;
    @ApiModelProperty(value = "待关联药店ID列表")
    @NotEmpty(message = "待关联药店ID列表不能为空")
    private List<Long> pharmacyIdList;
}
