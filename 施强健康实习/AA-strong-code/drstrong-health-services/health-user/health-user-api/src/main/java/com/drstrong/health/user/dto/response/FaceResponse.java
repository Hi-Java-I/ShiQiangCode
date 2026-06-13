package com.drstrong.health.user.dto.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/7 10:44
 */
@Data
public class FaceResponse implements Serializable {
    private static final long serialVersionUID = 3413050957375054964L;
    private String bizSeqNo;

    private String transactionTime;

    private String oriCode;

    private String optimalDomain;

    private String faceId;

    private String orderNo;

    private String nonce;

    private String sign;

    private Long userId;

    private boolean needFace = false;
}
