package com.drstrong.health.user.vo.scale;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/9/26 9:43
 * @ClassName: ScaleDepartmentVO
 * @Description : 量表科室分类VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "量表科室分类VO")
public class ScaleDepartmentVO {

    @ApiModelProperty("科室ID")
    private Long departmentId;

    @ApiModelProperty("科室名称")
    private String departmentName;

    @ApiModelProperty("当前科室是否展示（不隐藏），true展示，false隐藏到更多科室")
    private Boolean showFlag;
}
