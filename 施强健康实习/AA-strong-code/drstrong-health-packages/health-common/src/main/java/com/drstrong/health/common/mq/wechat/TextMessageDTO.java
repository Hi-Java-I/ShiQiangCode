package com.drstrong.health.common.mq.wechat;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/22 17:52
 */
@Data
public class TextMessageDTO implements Serializable {

    private String touser;

    private String msgtype = "text";

    private String pagePath;

    private String linkMsg;

    private TextDetailMessageDTO text;
}
