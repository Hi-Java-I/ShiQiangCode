package com.drstrong.health.user.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @ClassName ActivityProjectOrgFromVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/8 13:38
 */
@Data
public class ActivityProjectOrgFromVO {

    @ApiModelProperty("表单内容")
    private List<FormFieldDefinitionVO> formFieldDefinitionVOS;

    @ApiModelProperty("背景、按钮")
    private ActivityProjectOrgBannerVO bannerVO;

}
