package com.drstrong.health.third.party.storage.qniu.config;

import cn.strong.storage.client.StorageClient;
import cn.strong.storage.qiniu.client.QiniuCloudStorageClient;
import cn.strong.storage.springboot.config.StrongStorageConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(StrongStorageConfiguration.class)
public class StorageClientConfig {

    @Bean
    @ConditionalOnMissingBean({StorageClient.class})
    @ConditionalOnProperty(value = {"strong.storage.config.client"},havingValue = "qiniu")
    public StorageClient storageClient(StrongStorageConfiguration strongStorageConfiguration){
        return new QiniuCloudStorageClient(strongStorageConfiguration.getDomain(),
                strongStorageConfiguration.getAccessKey(),
                strongStorageConfiguration.getSecretKey(),
                strongStorageConfiguration.getBucket());
    }
}
