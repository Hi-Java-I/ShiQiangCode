package com.drstrong.health.third.party.push.getui.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/14 20:45
 */
@Data
@Component
public class GeTuiPushProperties {

    @Value("${ge-tui.push.intent:intent://com.drstrong.push/launch?#Intent;scheme=pushscheme;launchFlags=0x4000000;package=com.drstrong.hospital;component=com.drstrong.hospital/com.naiterui.ehp.activity.LoadActivity;S.gttask=;S.payload=%s;end}")
    private String intent;

    @Value("${ge-tui.push.badgeClass:com.naiterui.ehp.activity.LoadActivity}")
    private String badgeClass;

}
