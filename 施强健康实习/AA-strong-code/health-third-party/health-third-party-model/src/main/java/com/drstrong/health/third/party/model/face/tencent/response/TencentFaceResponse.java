package com.drstrong.health.third.party.model.face.tencent.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/10/31 10:24
 */
@Data
public class TencentFaceResponse implements Serializable {
    private static final long serialVersionUID = -7512225368534162292L;
    private String bizSeqNo;

    private String transactionTime;

    private String oriCode;

    private String optimalDomain;
    // 刷脸ID
    private String faceId;

    // 订单号，合作方订单唯一标识
    private String orderNo;

    // 与服务端生成签名的随机数保持一致
    private String nonce;

    // 服务端计算的签名
    private String sign;
}
