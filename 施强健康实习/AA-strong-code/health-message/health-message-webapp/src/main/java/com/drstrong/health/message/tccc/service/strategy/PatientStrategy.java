package com.drstrong.health.message.tccc.service.strategy;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.message.remote.UserRemotePlus;
import com.drstrong.health.message.tccc.dto.UserDTO;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/12
 */
@Slf4j
@Service
public class PatientStrategy extends UserStrategy {

    @Autowired
    private UserRemotePlus userRemotePlus;

    @Override
    public AccountTypeEnum getAccountTypeEnum() {
        return AccountTypeEnum.PATIENT;
    }

    @Override
    public void buildCallerUserInfo(Long userId, CallDetailRecord callDetailRecord) {
        PatientVO patientVO = userRemotePlus.selectPatientByUcUserId(userId);

        callDetailRecord.setCallerId(patientVO.getId());
        // 患者无erpId
        callDetailRecord.setCallerErpId("");
        callDetailRecord.setCallerName(StringUtils.isNotEmpty(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
    }

    @Override
    public UserDTO buildCalleeUserInfo(Long userId, CallDetailRecord callDetailRecord) {
        String phone = callDetailRecord.getTcccCallee();
        String headUrl = "";
        PatientVO patientVO = null;
        if (Objects.nonNull(userId) && userId > 0) {
            //存在ucId 则走原逻辑
            patientVO = userRemotePlus.selectPatientByUcUserId(userId);
            phone = patientVO.getPhone();
        } else if (StrUtil.isNotBlank(phone)) {
            patientVO = userRemotePlus.getPatientInfoByPhone(callDetailRecord.getTcccCallee());
        }

        if (patientVO != null) {
            callDetailRecord.setCalleeId(patientVO.getId());
            // 患者无erpId
            callDetailRecord.setCalleeErpId("");
            callDetailRecord.setCalleeName(StringUtils.isNotEmpty(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
            callDetailRecord.setCalleeUcUserId(patientVO.getUcUserId());
            headUrl = patientVO.getHeadUrl();
        } else {
            callDetailRecord.setCalleeName("未知用户 — " + callDetailRecord.getTcccCallee());
        }

        //清除提前赋值的tcccCallee字段信息
        callDetailRecord.setTcccCallee("");
        return new UserDTO(phone, headUrl);
    }

    @Override
    public List<RegisterSeatRequest> buildRegisterSeatRequest(List<Long> ucUserIds) {
        throw new BusinessException("暂不支持");
    }
}
