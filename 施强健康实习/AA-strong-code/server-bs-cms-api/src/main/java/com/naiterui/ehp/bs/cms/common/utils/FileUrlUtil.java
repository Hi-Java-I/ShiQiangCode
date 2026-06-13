package com.naiterui.ehp.bs.cms.common.utils;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

/**
 * @author JiaoYuSheng
 * @date 2022-03-15 09:41
 * @program server-bs-cms-api
 */
@Service
@Getter
public class FileUrlUtil   {

    @Autowired
    private Environment environment;

    @Value("${file.url.prefix.base}")
    private String serverHost;

    @Value("${strong.storage.config.domain}")
    private String qiniuDomain;

    @Value("${strong.storage.upload.oldServer}")
    private boolean upload2OldServer;

    public String getHost(String key){
        return environment.getProperty(key,String.class,"");
    }
}
