package com.drstrong.health.third.party.letao.request;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/25 9:07
 */
@Data
@NoArgsConstructor
public class CommonRequest {
    private static final long serialVersionUID = -7412016485189615601L;

    private String url;

    private Map<String,Object> params;

    public CommonRequest(String url, Map<String, Object> params) {
        this.url = url;
        this.params = params;
    }

}
