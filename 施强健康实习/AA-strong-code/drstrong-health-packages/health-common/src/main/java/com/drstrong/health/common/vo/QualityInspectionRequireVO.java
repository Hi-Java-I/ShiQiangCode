package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2024/11/15 14:50
 * @ClassName: QualityInspectionRequireVO
 * @Description : 复诊提醒工单痕迹/触达所需的规则VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QualityInspectionRequireVO {

    @ApiModelProperty("计算规则配置ID")
    private Long calculateConfigId;

    @ApiModelProperty("规则类别，1 IM，2 虚拟电话，3 短信")
    private Integer calculateRuleType;

    @ApiModelProperty("计算规则详情，IM触达 1 次、虚拟电话触达 1 次 ")
    private String calculateRuleDetail;

    @ApiModelProperty("计算规则限制次数")
    private Integer calculateRuleCount;

    @ApiModelProperty("计算规则完成次数")
    private Integer calculateFinishCount;

    @ApiModelProperty("已完成true or 未完成false")
    private Boolean hasInspectionFinish = Boolean.FALSE;
}
