package com.drstrong.health.common.im;

import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/5/24 15:47
 */
@Data
public class TeamLeaderReadMsg implements Serializable {

    /**
     * 团长名称
     */
    private String teamLeaderName;

    /**
     * 团长头像
     */
    private String teamLeaderHeadUrl;

    /**
     * 消息内容
     */
    private String msgContent;

}
