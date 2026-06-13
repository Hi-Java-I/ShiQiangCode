package com.naiterui.ehp.bs.cms.modules.recommend.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class PrescriptionRecomLogicDeleteRequest {

    @ApiModelProperty(value = "推荐处方ID")
    Long prescriptionRecomId;

    @ApiModelProperty(value = "推荐处方ID列表")
    List<Long> prescriptionRecomIds;

}
