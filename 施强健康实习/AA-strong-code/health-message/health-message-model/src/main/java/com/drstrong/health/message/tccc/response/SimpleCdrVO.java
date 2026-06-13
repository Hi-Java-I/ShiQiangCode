package com.drstrong.health.message.tccc.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lx
 * @date 2023/2/1 10:31
 */
@Data
@ApiModel("通话记录响应VO")
public class SimpleCdrVO {

    @ApiModelProperty("通话记录ID")
    private Long cdrId;

    @ApiModelProperty("通话记录明细")
    private String cdrInfo;

    public SimpleCdrVO(Long cdrId, String cdrInfo) {
        this.cdrId = cdrId;
        this.cdrInfo = cdrInfo;
    }
}
