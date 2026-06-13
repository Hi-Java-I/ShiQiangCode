package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/23
 */
@Data
public class ContractAgreementTemplateRequest {

    @ApiModelProperty("模板名称")
    @NotNull(message = "模板名称不能为空")
    private String templateName;

    @ApiModelProperty("模板编号")
    private String templateCode;

    @ApiModelProperty("类型（0：未知，1：协议，2：合同）")
    @NotNull(message = "模板类型不能为空")
    private Integer templateType;

    @ApiModelProperty("模板URL")
    @NotNull(message = "模板URL不能为空")
    private String templateUrl;

    @ApiModelProperty("场景类型 1: 委托授权协议 2:亲属卡协议")
    @NotNull(message = "场景类型不能为空")
    private Integer sceneType;

}
