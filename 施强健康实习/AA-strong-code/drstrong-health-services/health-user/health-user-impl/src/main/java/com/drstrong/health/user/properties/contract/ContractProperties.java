package com.drstrong.health.user.properties.contract;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/22
 */
@Data
@Component
public class ContractProperties {

    @Value("${user.information.authentication.topic}")
    private String authenticationTopic;

    @Value("${user.information.authentication.tag}")
    private String authenticationTag;

    @Value("${user.information.authentication.group}")
    private String authenticationGroup;

    @Value("${user.sign.protocol.topic}")
    private String protocolTopic;

    @Value("${user.sign.protocol.tag}")
    private String protocolTag;

    @Value("${user.sign.protocol.group}")
    private String protocolGroup;

}
