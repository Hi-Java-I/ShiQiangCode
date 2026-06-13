package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/4/11
 */
@Data
public class UserSearchPageRequest extends UserSearchRequest{

    @ApiModelProperty("每页条数")
    private Integer pageSize = 10;

    @ApiModelProperty("页数")
    private Integer currPage = 1;



}
