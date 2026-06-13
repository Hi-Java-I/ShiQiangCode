package com.drstrong.health.third.party.model.letao.request;

import cn.hutool.http.Method;
import lombok.Data;


/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/24 15:13
 */
@Data
public class ComponentDataRequest {
    private Long componentId;

    private String componentData;

    private Method method;
}
