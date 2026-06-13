package com.naiterui.ehp.bs.patient.vo.message;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;


/**
 * 离线消息 推送公众号模板消息
 * @author zkp
 */
@Data
@Builder
public class OfflineTemplateMessage implements Serializable {

    /**
     * 平台id
     */
    private Integer platformId;

    /**
     *消息类型
     */
    private Integer msgType;

    /**
     *模板参数对象
     */
    private Object paramData;

}
