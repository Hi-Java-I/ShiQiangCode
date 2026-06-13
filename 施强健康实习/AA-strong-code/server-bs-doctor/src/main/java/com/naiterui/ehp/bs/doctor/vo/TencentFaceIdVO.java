package com.naiterui.ehp.bs.doctor.vo;

import lombok.Builder;
import lombok.Data;

/**
 * @author guoyongxiang
 * @date 2020/4/30 14:29
 * @since 1.0.0
 */
@Builder
@Data
public class TencentFaceIdVO {

    private String bizSeqNo;
    private String faceId;
    private String agreementNo;
    private String openApiNonce;
    private String openApiUserId;
    private String openApiSign;
}
