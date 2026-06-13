package com.naiterui.ehp.bs.emr.entity.mongo;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

public class ImgFile implements Serializable {

    private static final long serialVersionUID = 343535215756104156L;
    private String uuid;

    private String url;

    public ImgFile() {
    }

    public ImgFile(String uuid, String url) {
        this.uuid = uuid;
        this.url = url;
    }

    public String getUuid() {
        return this.uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public String getUrl() {
        return this.url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
