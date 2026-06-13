package com.drstrong.health.message.tccc.service.strategy;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.message.remote.UserRemotePlus;
import com.drstrong.health.message.tccc.dto.UserDTO;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import com.drstrong.health.message.tccc.util.ImgUtil;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/12
 */
@Slf4j
@Service
public class DoctorStrategy extends UserStrategy {

    @Autowired
    private UserRemotePlus userRemotePlus;

    @Resource
    private ImgUtil imgUtil;

    @Override
    public AccountTypeEnum getAccountTypeEnum() {
        return AccountTypeEnum.DOCTOR;
    }

    @Override
    public void buildCallerUserInfo(Long userId, CallDetailRecord callDetailRecord) {
        DoctorVO doctorVO = userRemotePlus.selectDoctorByUcUserId(userId);

        callDetailRecord.setCallerId(doctorVO.getId());
        // 医生无erpId
        callDetailRecord.setCallerErpId("");
        callDetailRecord.setCallerName(doctorVO.getName());
    }

    @Override
    public UserDTO buildCalleeUserInfo(Long userId, CallDetailRecord callDetailRecord) {
        DoctorVO doctorVO = userRemotePlus.selectDoctorByUcUserId(userId);

        callDetailRecord.setCalleeId(doctorVO.getId());
        // 医生无erpId
        callDetailRecord.setCalleeErpId("");
        callDetailRecord.setCalleeName(doctorVO.getName());

        return new UserDTO(doctorVO.getPhone(), imgUtil.getUrl(doctorVO.getHeadUrl()));

    }

    @Override
    public List<RegisterSeatRequest> buildRegisterSeatRequest(List<Long> ucUserIds) {
        throw new BusinessException("暂不支持");
    }
}
