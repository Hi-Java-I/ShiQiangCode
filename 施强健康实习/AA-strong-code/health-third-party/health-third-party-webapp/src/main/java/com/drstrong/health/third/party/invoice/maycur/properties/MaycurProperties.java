package com.drstrong.health.third.party.invoice.maycur.properties;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/09/01 10:00
 */
@Component
@Data
@Slf4j
public class MaycurProperties {

    @Value("${maycur.auth.login.url}")
    private String authLoginUrl;

    @Value("${maycur.application_oa_batch.url}")
    private String applicationOaBatchUrl;

    @Value("${maycur.invoice.invoice_printing.url}")
    private String invoicePrintingUrl;

    @Value("${maycur.invoice.qd_invoice_attachment.query.url}")
    private String invoiceAttachmentQueryUrl;

    @Value("${maycur.app.secret}")
    private String appSecret;

    @Value("${maycur.app.code}")
    private String appCode;

    @Value("${maycur.ent.code}")
    private String entCode;

    @Value("${tencent.expire.time:1500}")
    private Integer expireTime;

    @Value("${tencent.expire.time:86400}")
    private Integer callbackExpireTime;

    public static final String API_TICKET_KEY = "MAYCUR:TOKEN";

    public String getSecret(Long timestamps) {
        return DigestUtils.sha256Hex(appSecret + ":" + appCode + ":" + timestamps);
    }
}
