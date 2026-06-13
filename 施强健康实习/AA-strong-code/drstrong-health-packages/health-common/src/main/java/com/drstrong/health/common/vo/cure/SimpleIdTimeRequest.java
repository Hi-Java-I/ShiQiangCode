package com.drstrong.health.common.vo.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author liping
 * @since 2022/8/31
 */
@Data
public class SimpleIdTimeRequest {

    private List<SimpleIdRequest> idList;

    @ApiModelProperty("开始时间")
    private Date startDate;

    @ApiModelProperty("结束时间")
    private Date endDate;

}
