package com.drstrong.health.third.party.model.letao.request;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/10 19:46
 */
@Data
public class MessageLinkDTO implements Serializable {
    private String link;

    private String linkName;

    private String linkType;
}
