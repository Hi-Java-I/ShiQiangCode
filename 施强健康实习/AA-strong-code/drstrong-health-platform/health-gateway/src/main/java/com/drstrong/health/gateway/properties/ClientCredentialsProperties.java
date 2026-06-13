package com.drstrong.health.gateway.properties;


import com.drstrong.health.common.constant.GlobalConstant;
import lombok.Data;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@RefreshScope
@Component
public class ClientCredentialsProperties {
    private String header = "Authorization";

    private String secret = GlobalConstant.GATEWAY_VALUE;

    private List<String> resourceList;
}
