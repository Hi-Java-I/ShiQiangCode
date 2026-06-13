package com.naiterui.ehp.bs.recommend.service.properties;

import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/10/19 11:41
 */
@Component
@Data
@Slf4j
public class CompatibleVersionProperties {
    @Value("${version.oct.treatment.optimization:3.18.0}")
    private String versionOfOctTreatmentOptimization;

    /**
     * 十月诊疗版本优化
     */
    public boolean checkVersionOfOctTreatmentOptimization() {
        boolean flag = false;
        try {
            String version = RequestContextHolderUtil.getRequest().getHeader(HeaderConstant.HEADER_VERSION);
            log.info("推荐处方version：{}, settingVersion:{}", version, versionOfOctTreatmentOptimization);
            if (!StringUtils.isEmpty(version)) {
                flag = VersionUtil.compareGteVersion(version, versionOfOctTreatmentOptimization);
            }
        } catch (Exception e) {
            log.error("中医诊断升级兼容-获取版本号异常：msg:{}", e.getMessage());
        }
        return flag;
    }
}
