package com.drstrong.health.user.vo.scale;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/9/16 15:53
 * @ClassName: ScaleSimpleVO
 * @Description : 量表简易VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "量表简易VO类")
public class ScaleSimpleVO {

    @ApiModelProperty("量表中心量表ID")
    private Long scaleCenterId;

    @ApiModelProperty("类型（1-健康老随访量表，2-中台量表中心，3-项目量表）")
    private Integer scaleType;

    @ApiModelProperty("量表中心模板ID（老随访量表模板ID or 中台量表模板ID）")
    private Long scaleId;

    @ApiModelProperty("量表名称")
    private String scaleName;

    @ApiModelProperty("量表副标题")
    private String scaleSubtitle;

    @ApiModelProperty("量表封面图")
    private String scaleCoverImg;

    @ApiModelProperty("量表使用次数")
    private Long scaleUsageCount;

    @ApiModelProperty("自拟题目")
    private String selfDesignName;

    @ApiModelProperty("量表排序值")
    private Integer scaleSort;

    @ApiModelProperty("量表发送次数")
    @Builder.Default
    private Integer sendCount = 0;
}
