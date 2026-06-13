package com.drstrong.health.cure.dto.ef;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssistantServiceEvaluationDTO {

    @ApiModelProperty("评价分值，5分制")
    private BigDecimal score;

    @ApiModelProperty("群聊Id")
    @NotNull(message = "群聊id不能为空")
    private Long groupId;

}
