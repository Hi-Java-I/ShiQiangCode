package com.drstrong.health.common.request.followup;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/7/1 16:03
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FollowupOrgConfigRequest implements Serializable {

    /**
     * 配置编码
     */
    @ApiModelProperty("配置编码")
    private String configCode;

    /**
     * 配置编码
     */
    @ApiModelProperty("配置编码")
    private List<String> configCodes;

    /**
     * 机构id
     */
    @ApiModelProperty("机构id")
    private Long orgId;

    /**
     * 机构id
     */
    @ApiModelProperty("机构id")
    private List<Long> orgIds;

    /**
     * 配置类型
     */
    @ApiModelProperty("配置类型")
    private String configType;

    /**
     * 配置值
     */
    @ApiModelProperty("配置值")
    private String configValue;

    /**
     * 配置值
     */
    @ApiModelProperty("配置值")
    private List<String> configValues;
}
