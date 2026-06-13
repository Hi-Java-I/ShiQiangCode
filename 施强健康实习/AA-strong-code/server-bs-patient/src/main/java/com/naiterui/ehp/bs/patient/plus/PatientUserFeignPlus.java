package com.naiterui.ehp.bs.patient.plus;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.PatientFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/22 14:08
 */
@Component
@Slf4j
public class PatientUserFeignPlus {
    @Resource
    private PatientFacade patientFacade;

    public Boolean isImprovedInformation(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            Result<Boolean> improvedInformation = patientFacade.isImprovedInformation(ucUserId);
            if (null != improvedInformation && improvedInformation.isSuccess()) {
                return improvedInformation.getData();
            } else {
                log.error("查询是否完善信息失败, result:{}", improvedInformation);
                return false;
            }
        } catch (Exception e) {
            log.error("查询患者完善信息失败", e);
            return false;
        }
    }

}
