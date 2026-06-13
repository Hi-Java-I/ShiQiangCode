package com.drstrong.health.third.party.model.face.tencent.response;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/2 14:51
 */
@Data
public class TencentQueryFaceResponse implements Serializable {
    private static final long serialVersionUID = 2921736215731006146L;

    private String orderNo;

    private String liveRate;

    private String similarity;

    private String occurredTime;

    private String appId;

    private String photo;

    private String video;

    private String bizSeqNo;

    private String sdkVersion;

    private String trtcFlag;
}
