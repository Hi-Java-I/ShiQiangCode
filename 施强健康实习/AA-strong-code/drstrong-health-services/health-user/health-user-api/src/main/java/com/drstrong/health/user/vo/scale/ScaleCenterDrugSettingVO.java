package com.drstrong.health.user.vo.scale;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Author Zan
 * @Create 2025/10/15 14:38
 * @ClassName: ScaleCenterDrugSettingVO
 * @Description : 量表中心关联推荐药品配置VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("量表中心关联推荐药品配置VO类")
public class ScaleCenterDrugSettingVO {

    @ApiModelProperty("Id")
    private Long id;

    @ApiModelProperty("量表中心ID")
    private Long scaleCenterId;

    @ApiModelProperty("关联推荐方ID")
    private Long combinationId;

    @ApiModelProperty("关联药品类型")
    private Integer businessType;

    @ApiModelProperty("关联药品Code")
    private String businessCode;

    @ApiModelProperty("关联药品名称")
    private String businessName;

    @ApiModelProperty("关联药品描述")
    private String businessDesc;

    @ApiModelProperty("关联药品图片")
    private String businessImg;

    @ApiModelProperty("关联药品跳转路径（详情）")
    private String businessUrl;

    @ApiModelProperty("关联药品单价")
    private BigDecimal businessPrice;

    /**
     * 目前都是默认1，后续有需求改
     */
    @ApiModelProperty("关联药品数量")
    @Builder.Default
    private Integer businessNum = 1;
}
