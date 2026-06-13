package com.naiterui.ehp.bs.jinshuju.service;

import java.util.Map;

import com.naiterui.ehp.bs.jinshuju.bean.JinshujuCallback;
import com.naiterui.ehp.bs.jinshuju.bean.JinshujuForm;
import com.naiterui.ehp.bs.jinshuju.bean.JinshujuInfo;
import com.naiterui.ehp.bs.jinshuju.exception.JinshujuException;
import com.naiterui.ehp.bs.jinshuju.properties.JinshujuProperties;

/**
 *
 */
public interface JinshujuService {

    JinshujuProperties.JinshujuConfig getJinshujuConfigStorage(String uid);

    void setJinshujuConfigStorage(Map<String, JinshujuProperties.JinshujuConfig> jinshujuConfigStorageMap);

    JinshujuInfo convertToInfo(JinshujuCallback jinshujuCallback) throws JinshujuException;

    JinshujuForm getAndFlushForm(String uid, String formId) throws JinshujuException;
}
