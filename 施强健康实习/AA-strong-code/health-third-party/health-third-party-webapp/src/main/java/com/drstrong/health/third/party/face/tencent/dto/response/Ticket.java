package com.drstrong.health.third.party.face.tencent.dto.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/1 18:08
 */
@Data
public class Ticket implements Serializable {
    private static final long serialVersionUID = 997257805038462416L;
    private String value;

    private String expireTime;

    private String expireIn;
}
