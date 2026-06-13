package com.drstrong.health.third.party.letao.request;

import com.drstrong.health.sleuth.utils.SpringContextUtil;
import com.drstrong.health.third.party.letao.properties.LetaoUrlProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/20 9:44
 */
@Data
@Slf4j
@NoArgsConstructor
@Component
public class LetaoRquest {
    private static final long serialVersionUID = -7412016485189615601L;

    private LetaoUrlProperties letaoUrlProperties;

    private String url;

    private Map<String,Object> params;

    public LetaoRquest(String url, Map<String, Object> params) {
        this.url = url;
        this.params = params;
    }

    public LetaoUrlProperties getLetaoUrlProperties() {
        return SpringContextUtil.getBean(LetaoUrlProperties.class);
    }

    public String getUrl() {
        return getLetaoUrlProperties().getLetaoBaseUrl() + url;
    }
}
