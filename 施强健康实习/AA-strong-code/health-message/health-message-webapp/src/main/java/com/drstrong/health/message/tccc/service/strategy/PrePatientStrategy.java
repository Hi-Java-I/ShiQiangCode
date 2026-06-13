package com.drstrong.health.message.tccc.service.strategy;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.response.patient.PrePatientResponse;
import com.drstrong.health.message.remote.PrePatientFeignPlus;
import com.drstrong.health.message.tccc.dto.UserDTO;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 预患者策略
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:16 2026/1/6
 * @description ：预患者策略
 */
@Slf4j
@Service
public class PrePatientStrategy extends UserStrategy {

    @Resource
    private PrePatientFeignPlus prePatientFeignPlus;

    @Override
    public AccountTypeEnum getAccountTypeEnum() {
        return AccountTypeEnum.PRE_PATIENT;
    }

    @Override
    public void buildCallerUserInfo(Long userId, CallDetailRecord callDetailRecord) {
        return;
    }

    @Override
    public UserDTO buildCalleeUserInfo(Long userId, CallDetailRecord callDetailRecord) {
        String phone = callDetailRecord.getTcccCallee();
        callDetailRecord.setCalleeUcUserId(null);
        PrePatientResponse prePatient = prePatientFeignPlus.getPrePatientById(userId);
        if (Objects.nonNull(prePatient)) {
            callDetailRecord.setCalleeId(prePatient.getId());
            callDetailRecord.setCalleeErpId("");
            callDetailRecord.setCalleeName(prePatient.getName());
            phone = prePatient.getPhone();
        } else {
            callDetailRecord.setCalleeName("未知用户-" + callDetailRecord.getTcccCallee());
        }
        //清除提前赋值的tcccCallee字段信息
        callDetailRecord.setTcccCallee("");
        return new UserDTO(phone, "");
    }

    @Override
    public List<RegisterSeatRequest> buildRegisterSeatRequest(List<Long> ucUserIds) {
        throw new BusinessException("暂不支持");
    }
}
