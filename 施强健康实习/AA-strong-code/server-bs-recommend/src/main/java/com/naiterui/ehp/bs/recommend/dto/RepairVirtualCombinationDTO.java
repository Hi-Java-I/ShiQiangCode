package com.naiterui.ehp.bs.recommend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/8/28 15:15
 * @ClassName: RepairVirtualCombinationDTO
 * @Description : 修复虚拟推荐方DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class RepairVirtualCombinationDTO {

    @ApiModelProperty("虚拟推荐方SN")
    private String virtualCombinationSn;

    @ApiModelProperty("治疗方案父SN")
    private String parentInstanceSn;

    @ApiModelProperty("关联推荐方SN")
    private String combinationSn;
}
