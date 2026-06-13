package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.WesternMedicineVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel(value = "推荐方西药替换VO")
public class PrescriptionRecomWesternMedicineReplaceVO implements Serializable {
    private static final long serialVersionUID = 5912572829440098346L;

    @NotNull(message = "原药品ID不能为空")
    @ApiModelProperty(value = "原药品ID")
    private Long originalMedicineId;
    @ApiModelProperty(value = "替换药品")
    private WesternMedicineVO medicine;
}
