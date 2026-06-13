package com.drstrong.health.order.remote.outer.plus;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class ImRemotePlus {

    @Resource
    private ImServiceApi imServiceApi;

    public PatientGroupChatIdDTO getPatientGroupChatId(Long ucPatientId, Long ucDoctorId) {
        try {
            CommonResponse<PatientGroupChatIdDTO> result = imServiceApi.getPatientGroupChatId(ucPatientId, ucDoctorId);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取群聊信息失败");
                }
                return result.getData();
            } else {
                log.error("[IM服务调用异常:imServiceApi-getPatientGroupChatId] ucPatientId,:{},ucDoctorId :{},result:{}", ucPatientId, ucDoctorId, result.getMsg());
                return null;
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imServiceApi-getPatientGroupChatId]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
