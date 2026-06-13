package com.drstrong.health.user.dto.request.activity;

import com.drstrong.health.common.model.PageRequestDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
public class ActivityOrgQueryRequest extends PageRequestDTO {

    @ApiModelProperty("开始时间")
    private Date startTime;

    @ApiModelProperty("结束时间")
    private Date endTime;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("当前的账号id")
    private Long operatorId;
}
