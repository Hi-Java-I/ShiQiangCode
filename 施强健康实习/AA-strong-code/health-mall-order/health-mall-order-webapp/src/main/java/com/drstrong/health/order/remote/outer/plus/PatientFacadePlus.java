package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

@Slf4j
@Component
public class PatientFacadePlus {

    @Resource
    private PatientFacade patientFacade;

    public PatientVO selectByUcUserId(Long ucUserId) {
        if (Objects.isNull(ucUserId)) {
            return null;
        }
        try {
            Result<PatientVO> result = patientFacade.selectByUcUserId(ucUserId);
            log.info("PatientFacadePlus.selectByUcUserId() result:{}", result);
            if (ObjectUtil.isNotNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("PatientFacadePlus.selectByUcUserId() an exception occurred !!!", e);
            return null;
        }
    }
}
