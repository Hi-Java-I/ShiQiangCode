package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Set;

@Accessors(chain = true)
@Data
public class FilterMemberInGroupsVO {

    @ApiModelProperty(value = "在群聊里面", required = true)
    private Set<String> inGroupIds;

    @ApiModelProperty(value = "不在群聊里面", required = true)
    private Set<String> notInGroupIds;
}
