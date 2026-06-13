package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author zzw
 * @Create 2024/10/30
 * @ClassName: ImImgMsgInfoVO
 * @Description : IM图片消息VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImImgMsgInfoVO {

    @ApiModelProperty("消息ID")
    private String msgId;

    @ApiModelProperty("图片URL")
    private String url;

    @ApiModelProperty("消息时间戳")
    private Long timestamp;
}
