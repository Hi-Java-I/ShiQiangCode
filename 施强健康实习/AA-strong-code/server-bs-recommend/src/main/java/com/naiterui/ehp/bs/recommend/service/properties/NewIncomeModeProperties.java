package com.naiterui.ehp.bs.recommend.service.properties;

import cn.hutool.core.util.NumberUtil;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2025/01/10
 */
@Component
@Data
@Slf4j
public class NewIncomeModeProperties {

    /**
     * 政策费用计算比例配置
     */
    @Value("${policy.ratio.base.value.config:0.8}")
    private BigDecimal policyRatioBaseValueConfig;

    @Value("${new.income.mode.version:4.8.7}")
    private String newIncomeModeVersion;

    @Value("${min.medicine.fee:0.01}")
    private BigDecimal minMedicineFee;

    @Value("${prescription.new.expire.time.second:259200}")
    private Integer prescriptionNewExpireTimeSecond;

    @Value("${prescription.sku.policy.robot.url}")
    public String prescriptionSkuPolicyRobotUrl;

    public BigDecimal getCalculationPolicyRatio(BigDecimal policy) {
        if (policy == null) {
            throw new IllegalArgumentException("Policy cannot be null");
        }
        return NumberUtil.div(policy, policyRatioBaseValueConfig, 4);
    }

    public boolean checkNewIncomeModeVersion() {
        boolean flag = false;
        try {
            String version = RequestContextHolderUtil.getRequest().getHeader(HeaderConstant.HEADER_VERSION);
            log.info("当前版本version：{}, 新收入模式version:{}", version, newIncomeModeVersion);
            if (!StringUtils.isEmpty(version)) {
                flag = VersionUtil.compareGteVersion(version, newIncomeModeVersion);
            }
        } catch (Exception e) {
            log.error("获取版本号异常：msg:{}", e.getMessage());
        }
        return flag;
    }

    public boolean checkByServicePolicyEntityVersion(Integer version) {
        return NumberUtil.equals(version, 1);
    }

}
