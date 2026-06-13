package com.drstrong.health.common.mq.wechat;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/22 11:29
 */
@Data
public class MiniProgramCustomMessageDTO implements Serializable {
    private String title;

    private String appid;

    private String pagepath;

    private String thumb_media_id;
}
