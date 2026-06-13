package com.drstrong.health.cure.request.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/10/29 21:08
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("更新图文咨询配置的参数")
public class UpdateGlobalConsultFeeRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("咨询配置ID")
    @NotNull(message = "咨询配置ID不能为空")
    private Long consultFeeConfigId;
    @ApiModelProperty("启用状态 0-未启用,1-启用")
    private Integer configStatus;
    @ApiModelProperty("操作人Id")
    private Long operatorId;
    @ApiModelProperty("操作人Id类型")
    private Integer operatorRole;
}
