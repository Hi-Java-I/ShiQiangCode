package com.naiterui.ehp.bs.jinshuju.bean;

import java.io.Serializable;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

/**
 * 金数据表单数据回调VO
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class JinshujuCallback implements Serializable {

    private static final long serialVersionUID = -7354539348008194208L;

    private String uid;
    private String formId;
    private String bizId;
    private String openId;
    private String form;
    @JsonProperty(value = "form_name")
    private String formName;
    private Map<String, Object> entry;

}
