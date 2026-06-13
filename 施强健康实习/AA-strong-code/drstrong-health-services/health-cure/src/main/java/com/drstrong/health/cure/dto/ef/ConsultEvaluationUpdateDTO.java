package com.drstrong.health.cure.dto.ef;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * @author lx
 * @date 2022/4/2 10:50
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class ConsultEvaluationUpdateDTO {

    @ApiModelProperty("评价id")
    @NotNull(message = "评价id")
    private Long evaluationId;

    @ApiModelProperty("评价分值，5分制")
    @NotNull(message = "评价分值不能为空")
    private BigDecimal score;


    @ApiModelProperty("评价内容")
    private String content;
}
