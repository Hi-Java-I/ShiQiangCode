package com.naiterui.ehp.bs.patient.handler.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author gaoliangliang
 * @date 2019-07-12 14:51
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMsgData {

    private int msgType;
    private String msgId;
    private String mediaId;
    private String thumbMediaId;
    private String openId;
    private String content;
    private String picUrl;
    private String extId;
}