package com.drstrong.health.user.dto.request.source;

import com.drstrong.health.user.enums.UserSceneEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Optional;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
@Data
@ApiModel(value = "来源统一入参")
public class SourceCommonRequest {

    /**
     * @see com.drstrong.health.common.enums.AccountTypeEnum
     */
    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    /**
     * @see com.drstrong.health.user.enums.UcUserSourceEnum
     */
    @ApiModelProperty(value = "来源")
    private Integer source;

    @ApiModelProperty(value = "动态参数")
    private String payload;

    /**
     * 映射字段
     */
    private Integer userScene;

    public Integer getUserScene() {
        return UserSceneEnum.fromSource(source);
    }
}