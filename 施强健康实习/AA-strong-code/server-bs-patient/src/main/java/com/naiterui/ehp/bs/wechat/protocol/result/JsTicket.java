package com.naiterui.ehp.bs.wechat.protocol.result;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author zhoupeipei
 * @date 2019-07-02 16:18
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
public class JsTicket extends BaseResult implements Serializable {
    private static final long serialVersionUID = 9214829479235994622L;
    private String ticket;
    @JsonProperty("expires_in")
    private Long expires;
}
