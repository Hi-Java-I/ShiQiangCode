package com.naiterui.ehp.bs.recommend.service.strategy.ai.verification.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.naiterui.ehp.bs.recommend.bo.ai.AiCheckPreVerificationBO;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.service.strategy.ai.verification.IAiPreVerificationStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @ClassName 处方待购规则校验
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/17 9:57
 */
@Slf4j
@Component("prescription_issuance_verification")
public class AiPrePrescriptionVerificationImpl implements IAiPreVerificationStrategy {

    @Resource
    private PrescriptionInstanceRelationMapper instanceRelationMapper;

    @Override
    public Boolean checkPreVerification(AiCheckPreVerificationBO bo) {
        List<String> parentSn = instanceRelationMapper.getWaitBuyParentSnByUcPatientIdIdAndUcDoctorId(bo.getUcPatientId(), bo.getUcDoctorId());
        if (CollectionUtils.isEmpty(parentSn)){
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }
}
