package com.drstrong.health.user.vo.scale;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/10/16 11:07
 * @ClassName: ScaleCenterResultSceneVO
 * @Description : 量表中心填写结果场景VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterResultSceneVO {

    @ApiModelProperty("按钮是否展示，0-不展示，1-展示")
    private Integer buttonDisplay;

    @ApiModelProperty("按钮文案")
    private String buttonText;

    @ApiModelProperty("场景状态文案")
    private String sceneStatusText;
}
