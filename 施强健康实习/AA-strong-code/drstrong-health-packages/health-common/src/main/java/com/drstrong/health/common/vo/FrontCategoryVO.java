package com.drstrong.health.common.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("分类信息 响应值")
public class FrontCategoryVO {
    private static final long serialVersionUID = 572638940147912756L;

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("关联的分类ID")
    private String backstageCategoryId;

    @ApiModelProperty("分类类型：1-西药,4-健康")
    private Integer categoryType;

    @ApiModelProperty("分类名")
    private String name;

    @ApiModelProperty("分类级别：以1开始")
    private Integer level;

    @ApiModelProperty("icon图标")
    private String icon;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("排序字段")
    private Integer sort;

    private List<FrontCategoryVO> childrenCategoryVO;

}
