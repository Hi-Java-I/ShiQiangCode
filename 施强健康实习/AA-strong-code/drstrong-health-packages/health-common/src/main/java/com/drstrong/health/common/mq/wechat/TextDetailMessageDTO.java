package com.drstrong.health.common.mq.wechat;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/22 17:53
 */
@Data
public class TextDetailMessageDTO implements Serializable {
    private String content;
}
