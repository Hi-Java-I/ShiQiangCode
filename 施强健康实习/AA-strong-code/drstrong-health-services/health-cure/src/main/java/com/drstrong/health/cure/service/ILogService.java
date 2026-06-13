package com.drstrong.health.cure.service;

import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.dto.cure.ConsultFeeConfigSaveDTO;
import com.drstrong.health.cure.request.cure.SaveOrUpdatePatientConsultFeeRequest;
import com.drstrong.health.cure.request.cure.UpdateGlobalConsultFeeRequest;

import java.util.List;

/**
 * @author zws
 * 服务记录
 */
public interface ILogService {

    /**
     * 在线问诊
     */
    void pushOnlineInquiryLog(CureConsult cureConsult);

    /**
     * 预约挂号服务记录
     */
    void pushAppointmentRegisterLog(CureReserveOrder cureReserveOrder, Integer operationType, Long uploadUcId, Integer uploadType);

    void sendSaveOrUpdateConsultFeeConfigLog(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto, Long consultFeeConfigId);

    void sendUpdateGlobalConsultFeeStatusLog(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest);

    void sendDeleteGlobalConsultFeeLog(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest);

    void sendDeletePatientConsultFee(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest);

    void sendSaveOrUpdatePatientConsultFeeConfigLog(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest, List<Long> logConfigIds);
}
