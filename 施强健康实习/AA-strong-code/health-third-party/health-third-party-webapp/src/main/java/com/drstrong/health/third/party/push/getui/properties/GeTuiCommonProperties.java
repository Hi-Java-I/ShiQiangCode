package com.drstrong.health.third.party.push.getui.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/18 14:41
 */
@Data
@Component
public class GeTuiCommonProperties {
    @Value("${getui.http-client.timeout:60}")
    private Integer httpClientTimeout;

    @Value("${getui.alarm-debug:false}")
    private Boolean alarmDebug;

}
