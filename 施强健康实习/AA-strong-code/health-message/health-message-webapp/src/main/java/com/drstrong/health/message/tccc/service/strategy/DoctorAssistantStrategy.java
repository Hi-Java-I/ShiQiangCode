package com.drstrong.health.message.tccc.service.strategy;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.message.remote.UserRemotePlus;
import com.drstrong.health.message.tccc.dto.UserDTO;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/12
 */
@Slf4j
@Service
public class DoctorAssistantStrategy extends UserStrategy {

    @Autowired
    private UserRemotePlus userRemotePlus;

    @Override
    public AccountTypeEnum getAccountTypeEnum() {
        return AccountTypeEnum.DOCTOR_ASSISTANT;
    }

    @Override
    public void buildCallerUserInfo(Long userId, CallDetailRecord callDetailRecord) {
        DaDoctorAssistantVO daDoctorAssistantVO = userRemotePlus.selectDoctorAssistantByUcUserId(userId);

        callDetailRecord.setCallerId(daDoctorAssistantVO.getId());
        callDetailRecord.setCallerErpId(daDoctorAssistantVO.getErpId());
        callDetailRecord.setCallerName(daDoctorAssistantVO.getRealName());
    }

    @Override
    public UserDTO buildCalleeUserInfo(Long userId, CallDetailRecord callDetailRecord) {
        DaDoctorAssistantVO daDoctorAssistantVO = userRemotePlus.selectDoctorAssistantByUcUserId(userId);

        callDetailRecord.setCalleeId(daDoctorAssistantVO.getId());
        callDetailRecord.setCalleeErpId(daDoctorAssistantVO.getErpId());
        callDetailRecord.setCalleeName(daDoctorAssistantVO.getRealName());

        //医生助手暂无电话
        return new UserDTO("", null);
    }

    @Override
    public List<RegisterSeatRequest> buildRegisterSeatRequest(List<Long> ucUserIds) {
        List<DaDoctorAssistantVO> daDoctorAssistantVOS = userRemotePlus.selectDoctorAssistantByUcUserIds(ucUserIds);
        return daDoctorAssistantVOS.stream().map(o -> new RegisterSeatRequest(o.getUcUserId(), AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), o.getErpId(), o.getRealName(), "")).collect(Collectors.toList());
    }
}
