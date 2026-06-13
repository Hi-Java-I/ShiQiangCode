package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author lx
 * @date 2021/11/2 17:42
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GroupVO implements Serializable {

    private static final long serialVersionUID = 2166116392023674227L;
    @ApiModelProperty(value = "群组id")
    private String groupId;

}
