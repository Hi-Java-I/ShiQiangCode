package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/1/30
 */
@Data
public class PrescriptionOperationLogDetailVO {

    @ApiModelProperty(value = "推荐方")
    private PrescriptionRecomDetailVO prescriptionRecomDetailVO;

    @ApiModelProperty(value = "协定方")
    private PrescriptionVO prescriptionVO;
}
