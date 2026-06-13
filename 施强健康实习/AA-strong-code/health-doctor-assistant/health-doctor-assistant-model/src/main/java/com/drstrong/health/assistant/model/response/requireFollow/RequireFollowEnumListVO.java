package com.drstrong.health.assistant.model.response.requireFollow;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName RequireFollowListVO
 * @Description
 * @Author xuchenkang
 * @Date 2024/11/14 17:21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RequireFollowEnumListVO implements Serializable {
    private static final long serialVersionUID = 202411141749523523L;

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("内容")
    private String  name;

}
