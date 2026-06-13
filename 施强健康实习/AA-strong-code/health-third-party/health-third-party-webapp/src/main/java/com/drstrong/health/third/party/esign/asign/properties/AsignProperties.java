package com.drstrong.health.third.party.esign.asign.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/18
 */
@Data
@Component
public class AsignProperties {

    @Value("${esign.asign.appkey}")
    private String appKey;

    @Value("${esign.asign.privatekey}")
    private String privateKey;

    @Value("${esign.asign.apiurl}")
    private String addr;

    @Value("#{${esign.asign.templateNoMap}}")
    private Map<String,String> templateNoMap;

    @Value("${esign.asign.sq.account}")
    private String sqAccount;

    @Value("${esign.asign.publicKey}")
    private String publicKey;

}
