package com.drstrong.health.message.tccc.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author lx
 * @date 2023/2/1 10:40
 */
@Data
@ApiModel("通话记录按日期分组VO")
public class CdrGroupVO {

    @ApiModelProperty("日期字符串")
    private String dateString;

    @ApiModelProperty("总时长，单位秒")
    private Long totalSeconds;

    @ApiModelProperty("通话记录列表")
    private List<CdrVO> cdrList;
}
