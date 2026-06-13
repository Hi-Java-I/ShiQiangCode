package com.drstrong.health.message.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 消息内容对象
 *
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/2
 */
@Data
public class NoticeContent implements Serializable {

    private static final long serialVersionUID = -7533609645020248472L;

    @ApiModelProperty(value = "消息内容,type=1或type=4 文本消息或富文本消息")
    private String content;

    @ApiModelProperty(value = "图片消息urls,type=3")
    private List<String> images;
}
