package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description IM公共配置
 * @since 2024/7/1
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel
public class ImCommonConfigVO implements Serializable {

    @ApiModelProperty("当前账户角色的已读未读是否开启")
    private Boolean readUnreadSwitch;

    @ApiModelProperty("BD AI知识库权限")
    private Boolean bdAIKnowledgePermission;

}
