package com.drstrong.health.common.request.im;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Accessors(chain = true)
@Data
public class ImMessageSearchRequest {

    @ApiModelProperty("消息IDs")
    @NotEmpty(message = "消息IDs 不能为空")
    private List<Long> msgIdList;

    @ApiModelProperty("用户中心id （searchReaderInfo = 1 时 必传）")
//    @NotNull(message = "用户中心id不能为空（查询已读未读时 必传）")
    private Long userId;

    @ApiModelProperty("用户角色（searchReaderInfo = 1 时 必传）")
//    @NotNull(message = "用户角色不能为空")
    private Integer role;

    @ApiModelProperty("是否查询已读未读消息（考虑查询效率） 0-否 1-是")
    private Integer searchReaderInfoFlag = 0;

}


