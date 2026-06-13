package com.drstrong.health.user.properties.usercenter;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;

@Data
@RefreshScope
@Component
@ConfigurationProperties(prefix = "health.user.source")
public class UcUserSourceProperties {

    @Value("#{'${health.user.source.scanRecordSourceList}'.split(',')}")
    private List<Integer> scanRecordSourceList;

    @Value("${health.user.source.registerRecordExpire}")
    private Integer registerRecordExpire;

    public Integer getRegisterRecordExpire() {
        return null == registerRecordExpire ? 86400 : registerRecordExpire;
    }

    public List<Integer> getScanRecordSourceList() {
        return null == scanRecordSourceList ? new LinkedList<>() : scanRecordSourceList;
    }
}
