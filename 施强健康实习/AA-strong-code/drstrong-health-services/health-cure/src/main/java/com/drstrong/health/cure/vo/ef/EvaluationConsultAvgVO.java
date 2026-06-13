package com.drstrong.health.cure.vo.ef;

import com.drstrong.health.common.model.PageResult;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zws
 * 医生端、销售端评价列表
 * 含平均分
 */
@Data
@AllArgsConstructor
public class EvaluationConsultAvgVO {
    @ApiModelProperty("平均分")
    private BigDecimal avgScore;
    @ApiModelProperty("评价分页列表")
    private PageResult<EvaluationConsultVO> pageResult;
}
