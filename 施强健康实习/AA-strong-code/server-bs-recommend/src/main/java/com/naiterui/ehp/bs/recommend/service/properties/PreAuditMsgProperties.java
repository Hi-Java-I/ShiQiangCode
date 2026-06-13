package com.naiterui.ehp.bs.recommend.service.properties;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
@Slf4j
public class PreAuditMsgProperties {

    @Value("${pre.audit.msg.version:5.0.2}")
    private String preAuditMsgVersion;

    @Deprecated
    public boolean checkPreAuditMsgVersion(String version) {
        boolean flag = false;
        try {
            if (StrUtil.isEmpty(version)) {
                version = RequestContextHolderUtil.getRequest().getHeader(HeaderConstant.HEADER_VERSION);
            }
            log.info("当前版本version：{}, 处方审核通知版本version:{}", version, preAuditMsgVersion);
            if (!StringUtils.isEmpty(version)) {
                flag = VersionUtil.compareGteVersion(version, preAuditMsgVersion);
            }
        } catch (Exception e) {
            log.error("获取版本号异常：msg:{}", e.getMessage());
        }
        return flag;
    }

}
