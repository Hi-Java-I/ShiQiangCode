package com.naiterui.ehp.bs.recommend.vo.bs;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * @author fangguanhong
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CmsB2cOrderDetailDataVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 3737027409072875786L;
    private String msg;
    private CmsB2cOrderDetailPageVO data;
    private Integer code;

    public String getMsg() {
        return this.msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Integer getCode() {
        return this.code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public CmsB2cOrderDetailPageVO getData() {
        return this.data;
    }

    public void setData(CmsB2cOrderDetailPageVO data) {
        this.data = data;
    }
}
