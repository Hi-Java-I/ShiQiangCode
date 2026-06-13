package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

@Accessors(chain = true)
@Data
public class FilterGroupMembersDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "医生id",required = true)
    @NotEmpty(message = "群聊ID")
    private Set<String> groupIds;

    @ApiModelProperty(value = "医助id",required = true)
    @NotNull(message = "医生助理id不能为空")
    private Long ucUserId;

    @ApiModelProperty(value = "群成员类型不能为空 0-患者 1-医生 6-BD 7-健管 8-医生辅助号",required = true)
    @NotNull(message = "群成员类型不能为空")
    private Integer identityType;

}
