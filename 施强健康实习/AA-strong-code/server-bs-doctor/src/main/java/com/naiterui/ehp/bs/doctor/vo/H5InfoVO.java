package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;

/**
 * <pre>返回给客户端的H5包信息</pre>
 * @author gongbaoqiang
 * @date 2019/7/15 17:00
 * @since 1.0.0
 */
@ApiModel(value = "H5InfoVO", description = "H5包信息 vo")
public class H5InfoVO implements Serializable {
    private static final long serialVersionUID = 1578062080422890502L;

    private String zip;

    private String h5V;

    public String getZip() {
        return zip;
    }

    public void setZip(String zip) {
        this.zip = zip;
    }

    public String getH5V() {
        return h5V;
    }

    public void setH5V(String h5V) {
        this.h5V = h5V;
    }
}
