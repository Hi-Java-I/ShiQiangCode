package com.drstrong.health.common.mq.wechat;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/22 11:31
 */
@Data
public class CustomMessageDTO implements Serializable {

    private String touser;

    private String msgtype = "miniprogrampage";

    private MiniProgramCustomMessageDTO miniprogrampage;
}
