package com.drstrong.health.message.tccc.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/9
 */
@Data
@ApiModel("通话记录数据导出Request")
public class CdrDataExportRequest {

    @ApiModelProperty(value = "查询开始时间")
    private String startTime;

    @ApiModelProperty(value = "查询结束时间")
    private String endTime;

    @ApiModelProperty(value = "用户类型 3：BD，4：健管 ")
    private Integer accountType;

    @ApiModelProperty(value = "部门ID")
    private List<Long> dptIds;
}
