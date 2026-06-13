package com.drstrong.health.uaa.wechat.result;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author zhoupeipei
 * @date 2019-05-08 11:14
 * @since 1.0.0
 */
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ToString
@Data
public class Code2Session extends BaseResult implements Serializable {
    private static final long serialVersionUID = 2510234211781662485L;
    @JsonProperty("openid")
    private String openId;
    @JsonProperty("session_key")
    private String sessionKey;
    @JsonProperty("unionid")
    private String unionid;
}
