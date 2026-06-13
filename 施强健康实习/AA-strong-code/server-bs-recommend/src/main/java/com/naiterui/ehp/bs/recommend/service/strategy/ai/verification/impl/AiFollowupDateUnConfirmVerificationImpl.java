package com.naiterui.ehp.bs.recommend.service.strategy.ai.verification.impl;

import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.naiterui.ehp.bs.recommend.bo.ai.AiCheckPreVerificationBO;
import com.naiterui.ehp.bs.recommend.remote.plus.CureFeignPlus;
import com.naiterui.ehp.bs.recommend.service.strategy.ai.verification.IAiPreVerificationStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @ClassName 复诊日期-未确认校验
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/17 9:57
 */
@Slf4j
@Component("followupDateUnConfirm_issuance_verification")
public class AiFollowupDateUnConfirmVerificationImpl implements IAiPreVerificationStrategy {

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Override
    public Boolean checkPreVerification(AiCheckPreVerificationBO bo) {
        //是否存在待确认的预约单
        CureReserveInfoResponse cureRecently = cureFeignPlus.selectCureRecently(bo.getUcPatientId(), bo.getUcDoctorId());
        if (Objects.isNull(cureRecently)) {
            return Boolean.FALSE;
        }
        if (!Objects.equals(cureRecently.getReserveState(), CureReserveConstant.RESERVE_STATE_PATIENT)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }
}
