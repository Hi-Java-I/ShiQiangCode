package com.drstrong.health.message.tccc.service.strategy;

import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.message.remote.UserRemotePlus;
import com.drstrong.health.message.tccc.dto.UserDTO;
import com.drstrong.health.message.tccc.entity.CallDetailRecord;
import com.drstrong.health.message.tccc.entity.TcccSeat;
import com.drstrong.health.message.tccc.request.RegisterSeatRequest;
import com.drstrong.health.message.tccc.service.ITcccSeatService;
import com.drstrong.health.user.vo.BsUserInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/6/12
 */
@Slf4j
@Service
public class AssistantStrategy extends UserStrategy {

    @Autowired
    private UserRemotePlus userRemotePlus;

    @Autowired
    private ITcccSeatService tcccSeatService;

    @Override
    public AccountTypeEnum getAccountTypeEnum() {
        return AccountTypeEnum.ASSISTANT;
    }

    @Override
    public void buildCallerUserInfo(Long userId, CallDetailRecord callDetailRecord) {
        BsUserInfoVO bsUserInfoVO = userRemotePlus.selectAssistantByUcUserId(userId);

        callDetailRecord.setCallerId(bsUserInfoVO.getId());
        callDetailRecord.setCallerErpId(bsUserInfoVO.getErpId());
        callDetailRecord.setCallerName(bsUserInfoVO.getUserName());
    }

    @Override
    public UserDTO buildCalleeUserInfo(Long userId, CallDetailRecord callDetailRecord) {
        BsUserInfoVO bsUserInfoVO = userRemotePlus.selectAssistantByUcUserId(userId);

        callDetailRecord.setCalleeId(bsUserInfoVO.getId());
        callDetailRecord.setCalleeErpId(bsUserInfoVO.getErpId());
        callDetailRecord.setCalleeName(bsUserInfoVO.getUserName());

        //优先查询坐席电话
        TcccSeat tcccSeat = tcccSeatService.getInfoBySeatUcUserIdAndSeatType(bsUserInfoVO.getUcUserId(), AccountTypeEnum.ASSISTANT.getValue());
        return new UserDTO(tcccSeat == null ? bsUserInfoVO.getPhone() : tcccSeat.getSeatPhone(), null);
    }

    @Override
    public List<RegisterSeatRequest> buildRegisterSeatRequest(List<Long> ucUserIds) {
        throw new BusinessException("暂不支持");
    }
}
