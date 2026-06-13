package com.drstrong.health.assistant.model.response.requireFollow;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName RequireFollowListVO
 * @Description
 * @Author xuchenkang
 * @Date 2024/11/14 17:21
 */
@Data
public class RequireFollowNavigationVO implements Serializable {
    private static final long serialVersionUID = 202411151123523523L;

    @ApiModelProperty("导航栏内容")
    private String  title;

}
