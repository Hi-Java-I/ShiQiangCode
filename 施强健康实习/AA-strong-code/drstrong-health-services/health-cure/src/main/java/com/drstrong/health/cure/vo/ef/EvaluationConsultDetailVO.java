package com.drstrong.health.cure.vo.ef;

import com.drstrong.health.cure.vo.oper.OperateRecordVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author lx
 * @date 2022/4/2 10:33
 */
@Data
@ApiModel
public class EvaluationConsultDetailVO extends EvaluationConsultVO {

    @ApiModelProperty("操作日志")
    private List<OperateRecordVO> opsList;
}
