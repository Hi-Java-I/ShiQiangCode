package com.drstrong.health.third.party.face.tencent.properties;

import com.drstrong.health.common.web.RequestContextHolderUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/1 15:36
 */
@Component
@Data
@Slf4j
public class TencentProperties {
    @Value("${tencent.ticket.url}")
    private String ticketUrl;

    @Value("${tencent.token.url}")
    private String tokenUrl;

    @Value("${tencent.face.url}")
    private String faceUrl;

    @Value("${tencent.query.face.url}")
    private String queryFaceUrl;

    @Value("${tencent.version}")
    private String version;

    @Value("${tencent.app.id}")
    private String appId;

    @Value("${tencent.secret}")
    private String secret;

    @Value("${tencent.app.new.id}")
    private String appNewId;

    @Value("${tencent.new.secret}")
    private String newSecret;

    @Value("${tencent.expire.time:1200}")
    private Integer expireTime;

    @Value("${lin-long.read-timeout:60000}")
    private Integer readTimeout;


    @Value("${tencent.limit.version}")
    private String limitVersion;

    public static final String API_TICKET_KEY = "TENCENT:TICKET";

    public static final String API_NEW_TICKET_KEY = "TENCENT:TICKET:NEW";

    public String getApiTicketCacheKey() {
        if (Boolean.TRUE.equals(checkOldVersion())) {
            return API_TICKET_KEY;
        } else {
            return API_NEW_TICKET_KEY;
        }
    }

    public String getAppId() {
        if (Boolean.TRUE.equals(checkOldVersion())) {
            return appId;
        } else {
            return appNewId;
        }
    }

    public String getSecret() {
        if (Boolean.TRUE.equals(checkOldVersion())) {
            return secret;
        } else {
            return newSecret;
        }
    }

    /**
     * 兼容腾讯云账号迁移
     * @return
     */
    private Boolean checkOldVersion() {
        String v = RequestContextHolderUtil.getRequest().getHeader("_v");
        if (StringUtils.isBlank(v)) {
            log.warn("腾讯云三方账号版本控制开关获取不到版本请求头");
            return Boolean.FALSE;
        }
        String replace = v.replace(".", "");
        int version = Integer.parseInt(replace);
        if (version >= Integer.parseInt(limitVersion)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }
}
