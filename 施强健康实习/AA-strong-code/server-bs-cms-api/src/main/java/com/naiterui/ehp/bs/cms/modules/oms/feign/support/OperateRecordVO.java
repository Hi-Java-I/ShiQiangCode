package com.naiterui.ehp.bs.cms.modules.oms.feign.support;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel
public class OperateRecordVO {
    @ApiModelProperty("操作人id")
    private Long userId;

    @ApiModelProperty("操作人姓名")
    private String name;

    @ApiModelProperty("操作内容")
    private String content;

    @ApiModelProperty("操作时间")
    private String operateTime;

    @ApiModelProperty("erpId")
    private String erpId;
}
