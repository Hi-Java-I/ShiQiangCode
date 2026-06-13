package com.drstrong.health.third.party.letao.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/12 11:17
 */
@Data
@Component
public class LetaoProperties implements Serializable {

    @Value("${letao.appId:letao_202403211601125349}")
    private String appId;

    @Value("${letao.orgRootId:1}")
    private Integer orgRootId;

    @Value("${letao.useFeign:0}")
    private Integer useFeign;

    @Value("${letao.closeSwitch:1}")
    private Integer closeSwitch;
}
