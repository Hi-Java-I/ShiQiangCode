package com.drstrong.health.user.vo.scale;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/11/21 18:42
 * @ClassName: ScaleCenterFillVO
 * @Description : 量表填写基本信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("量表填写基本信息")
public class ScaleCenterFillVO {

    @ApiModelProperty("量表中心ID")
    private Long scaleCenterId;

    @ApiModelProperty("量表ID")
    private Long scaleId;

    @ApiModelProperty("量表名称")
    private String scaleName;

    @ApiModelProperty("量表基本介绍")
    private List<ScaleIntroduceInfoVO> scaleIntroduceInfoVOList;

    @ApiModelProperty("量表评分标准")
    private String scaleScoreInfo;

    @ApiModelProperty("量表测评结果")
    private ScaleFillResultVO scaleFillResultVO;

    @ApiModelProperty("是否推荐药品")
    private Boolean recommendDrug;

    @ApiModelProperty("推荐药品信息")
    private List<ScaleCenterDrugSettingVO> scaleCenterDrugSettingVOList;
}

