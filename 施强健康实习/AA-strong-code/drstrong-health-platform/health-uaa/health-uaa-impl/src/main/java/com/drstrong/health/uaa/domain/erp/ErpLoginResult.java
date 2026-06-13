package com.drstrong.health.uaa.domain.erp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;

@Data
public class ErpLoginResult implements Serializable {
    @JSONField(name = "success")
    private Boolean success;
    @JSONField(name = "message")
    private String message;
    @JSONField(name = "code")
    private Integer code;
    @JSONField(name = "signInfo")
    private SignInfo signInfo;
}
