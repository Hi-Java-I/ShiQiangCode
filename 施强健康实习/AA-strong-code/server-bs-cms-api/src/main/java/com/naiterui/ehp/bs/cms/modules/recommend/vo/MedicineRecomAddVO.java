package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel(value = "药品推荐添加VO")
public class MedicineRecomAddVO implements Serializable {
    private static final long serialVersionUID = 390667535253247893L;
    @NotNull(message = "互联网医院ID不能为空")
    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    private Integer agencyId;
    @NotNull(message = "内部药品ID不能为空")
    @ApiModelProperty(value = "内部药品ID")
    private Long innerMedicineId;
    @NotEmpty(message = "关联药品列表不能为空")
    @ApiModelProperty(value = "关联药品列表")
    private List<String> relatedMedicines;

}
