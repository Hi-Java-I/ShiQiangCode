package com.drstrong.health.common.response.im;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ImSearchMsgMediaResponse {

    @ApiModelProperty("年月类型日期 格式：2025年12月")
    private String yearMonthDate;

    @ApiModelProperty("图片视频消息内容")
    private List<ChatRecordVO> messageSimpleInfoResponse;

}


