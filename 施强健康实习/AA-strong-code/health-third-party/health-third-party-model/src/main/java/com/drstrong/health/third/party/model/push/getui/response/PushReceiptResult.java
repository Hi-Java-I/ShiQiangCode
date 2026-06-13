package com.drstrong.health.third.party.model.push.getui.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description PushReceiptResult
 * @since 2025/6/23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("个推回执结果消息体")
public class PushReceiptResult implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("应用ID")
    private String appid;

    @ApiModelProperty("接收人CID")
    private String cid;

    @ApiModelProperty("任务ID（即 ContentID）")
    private String taskid;

    @ApiModelProperty("消息ID")
    private String msgid;

    @ApiModelProperty("结果码")
    private String code;

    @ApiModelProperty("推送结果描述")
    private String desc;

    @ApiModelProperty("Sign=MD5（appid+cid+taskid+msgid+masterSecret）")
    private String sign;

    @ApiModelProperty("回执 ID")
    private String actionId;

    @ApiModelProperty("回执上传时间")
    private Long recvtime;

    @ApiModelProperty("根据配置返回")
    private String alias;
}
