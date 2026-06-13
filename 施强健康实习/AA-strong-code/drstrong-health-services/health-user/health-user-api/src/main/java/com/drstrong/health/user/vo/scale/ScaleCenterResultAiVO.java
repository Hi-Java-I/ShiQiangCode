package com.drstrong.health.user.vo.scale;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/24 14:05
 * @ClassName: ScaleCenterResultAiVO
 * @Description : 量表测评结果AI话术VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterResultAiVO {

    @ApiModelProperty("AI温暖话术")
    private String warmContent;

    @ApiModelProperty("药品推荐理由")
    private String drugRecommendReason;
}
