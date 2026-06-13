package com.drstrong.health.user.vo.scale;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/21 18:44
 * @ClassName: ScaleIntroduceInfoVO
 * @Description : 量表基本介绍VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("量表基本介绍VO类")
public class ScaleIntroduceInfoVO {

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("内容")
    private String content;
}
