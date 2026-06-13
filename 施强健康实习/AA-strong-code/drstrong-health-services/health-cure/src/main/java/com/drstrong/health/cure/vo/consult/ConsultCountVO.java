package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lx
 * @date 2021/12/22 15:53
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class ConsultCountVO {

    @ApiModelProperty("待接诊数量")
    private Integer toBeAcceptedCnt;

    @ApiModelProperty("问诊中数量")
    private Integer consultingCnt;

    @ApiModelProperty("总数量")
    private Integer totalCnt;
}
