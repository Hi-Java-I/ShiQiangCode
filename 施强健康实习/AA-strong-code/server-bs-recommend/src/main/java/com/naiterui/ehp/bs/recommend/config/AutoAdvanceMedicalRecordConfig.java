package com.naiterui.ehp.bs.recommend.config;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * 自动审核预病历的配置
 *
 * @author liuqiuyi
 * @date 2025/11/18 20:30
 */
@Component
@Data
public class AutoAdvanceMedicalRecordConfig {
    /**
     * 自动审核预病历的规则，格式为：1001:skuCode1,skuCode2 | 1002:skuCode3,skuCode4
     * <p/> 1001 - 医生的ucUserId
     * <p/> skuCode1,skuCode2 - 自动审核预病历的商品SKU编码
     */
    @Value("#{'${autoAdvanceMedicalRecord.rule.str:}'.split('\\|')}")
    private List<String> autoAdvanceMedicalRecordRule;

    public Boolean checkAutoAdvanceMedicalRecord(Long ucDoctorUserId, Set<String> skuCodes) {
        // 未开启自动审核预病历功能
        if (CollectionUtils.isEmpty(autoAdvanceMedicalRecordRule)) {
            return false;
        }
        // 解析自动审核预病历的规则
        for (String rule : autoAdvanceMedicalRecordRule) {
            String[] ruleParts = rule.split(":");
            if (ruleParts.length != 2 || ObjectUtil.notEqual(Long.parseLong(ruleParts[0]), ucDoctorUserId)) {
                continue;
            }
            Set<String> ruleSkuCodes = CollUtil.newHashSet(ruleParts[1].split(","));
            // 商品SKU编码匹配，需要满足个数、编码完全一致
            if (CollectionUtils.isEqualCollection(skuCodes, ruleSkuCodes)) {
                return true;
            }
        }
        return false;
    }
}
