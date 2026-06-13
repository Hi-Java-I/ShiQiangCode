package com.drstrong.health.common.response.hospital.followup;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/7/1 16:06
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FollowupOrgConfigResponse implements Serializable {

    /**
     * 主键id
     */
    @ApiModelProperty("主键id")
    private Long id;

    /**
     * 机构id
     */
    @ApiModelProperty("机构id")
    private Long orgId;

    /**
     * 配置类型
     */
    @ApiModelProperty("配置类型")
    private String configType;

    /**
     * 配置编码
     */
    @ApiModelProperty("配置编码")
    private String configCode;

    /**
     * 配置值
     */
    @ApiModelProperty("配置值")
    private String configValue;
}
