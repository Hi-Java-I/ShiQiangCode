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
 * @Create 2025/9/17 9:44
 * @ClassName: ScaleCategoryVO
 * @Description : 量表分类VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "量表分类VO类")
public class ScaleCategoryVO {

    @ApiModelProperty("分类ID")
    private Long categoryId;

    @ApiModelProperty("分类类型，TOPIC-主题，MODEL-模块，SECTION-板块，自定义等")
    private String categoryType;

    @ApiModelProperty("分类编码")
    private String categoryCode;

    @ApiModelProperty("分类名称")
    private String categoryName;

    @ApiModelProperty("分类副标题")
    private String categorySubtitle;

    @ApiModelProperty("分类图标")
    private String categoryIcon;

    @ApiModelProperty("分配排序")
    private Integer sortOrder;

    @ApiModelProperty("子级分类")
    private List<ScaleCategoryVO> scaleCategoryVOList;

    @ApiModelProperty("量表简易VO信息")
    private List<ScaleSimpleVO> scaleSimpleVOList;

}
