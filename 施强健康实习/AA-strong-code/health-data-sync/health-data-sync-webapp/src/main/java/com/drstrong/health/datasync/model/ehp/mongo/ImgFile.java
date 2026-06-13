package com.drstrong.health.datasync.model.ehp.mongo;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;

@Data
public class ImgFile implements Serializable {

    private String uuid;

    private String url;

    public ImgFile() {
    }

    public ImgFile(String uuid, String url) {
        this.uuid = uuid;
        this.url = url;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
