package com.drstrong.health.im.domain.message;


import lombok.Data;

import java.io.Serializable;

@Data
public class MessageBody implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 消息类型
     */
    private Integer type;

}
