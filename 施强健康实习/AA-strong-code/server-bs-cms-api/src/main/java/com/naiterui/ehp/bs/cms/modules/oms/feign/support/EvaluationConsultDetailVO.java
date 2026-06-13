package com.naiterui.ehp.bs.cms.modules.oms.feign.support;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel
public class EvaluationConsultDetailVO extends EvaluationConsultVO {

    @ApiModelProperty("操作日志")
    private List<OperateRecordVO> opsList;
}
