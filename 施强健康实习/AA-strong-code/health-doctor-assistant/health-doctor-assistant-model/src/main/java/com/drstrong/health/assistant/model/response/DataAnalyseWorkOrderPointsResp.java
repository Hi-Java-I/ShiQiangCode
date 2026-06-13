package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class DataAnalyseWorkOrderPointsResp extends LeTaoWorkOrderVO{
    @ApiModelProperty("积分数量")
    private Integer pointsNum;

}
