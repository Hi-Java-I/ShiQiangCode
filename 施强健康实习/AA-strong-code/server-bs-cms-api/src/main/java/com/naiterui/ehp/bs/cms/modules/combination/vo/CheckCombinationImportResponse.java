package com.naiterui.ehp.bs.cms.modules.combination.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/1/15 17:54
 * @ClassName: CheckCombinationImportResponse
 * @Description : 校验结果类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CheckCombinationImportResponse {

    @ApiModelProperty("最终结果:默认FALSE")
    private Boolean finalResult = Boolean.FALSE;

    @ApiModelProperty("生成的任务ID")
    private String taskId;

}
