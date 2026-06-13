package com.drstrong.health.mybatis.crypt;

import com.drstrong.health.mybatis.properties.MybatisPluginProperties;

public class EncryptLoader {

    /**
     * 加载所有加密方式实现类
     */

    public void loadCrypt(MybatisPluginProperties properties) {
        EncryptContext.setEncrypt(EncryptTypeEnum.AES, new AESEncryptImpl(properties));
    }
}
