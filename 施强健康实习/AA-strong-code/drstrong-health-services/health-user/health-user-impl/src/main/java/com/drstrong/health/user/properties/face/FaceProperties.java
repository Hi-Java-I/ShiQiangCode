package com.drstrong.health.user.properties.face;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/7 11:42
 */
@Data
@Component
public class FaceProperties implements Serializable {
    private static final long serialVersionUID = -9162184909413515526L;

    @Value("#{'${health.face.white.list:}'.split(',')}")
    private List<Long> faceWhiteList = new ArrayList<>();

    @Value("${health.face.record.switch:true}")
    private Boolean recordSwitch;

    @Value("${health.face.sign.switch:true}")
    private Boolean signSwitch;

    @Value("${health.face.valid.switch:true}")
    private Boolean validSwitch;

    @Value("${health.face.limit.expire.time:1800}")
    private Long faceLimitExpireTime;

    @Value("${health.face.order.no.expire.time:1800}")
    private Long faceOrderNoExpireTime;

    @Value("${health.face.limit.max:30}")
    private Long faceLimitMax;

    @Value("${health.face.limit.version:370}")
    private Integer faceLimitVersion;
}
