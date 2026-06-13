package com.drstrong.health.assistant.mq.service.Impl.tomorrowClinic;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.dto.CureReserveBDNumDTO;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.dto.cure.CureReserveDoctorNumDTO;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 明日就诊工单创建事件
 */
@Slf4j
@Component("tomorrowClinicCreateEventDeal")
public class TomorrowClinicCreateEventDealImpl implements IDealEventStrategy {

    @Autowired
    WorkOrderEventParent workOrderEventParent;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        CureReserveBDNumDTO dto = new ObjectMapper().convertValue(request.getRequest(), CureReserveBDNumDTO.class);
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdInfo(dto.getBusinessId());
        if (bsUserInfoVO == null) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        healthExtraInfo.setUcBDId(bsUserInfoVO.getUcUserId());
        healthExtraInfo.setUcBDName(bsUserInfoVO.getUserName());
        healthExtraInfo.setCureReserveDate(LocalDateTime.now().plusDays(1));
        healthExtraInfo.setWorkOrderTask(String.format(WorkOrderEventConstant.TOMORROW_CLINIC_CREATE_EVENT_WORK_ORDER_TAST, dto.getCureReserveNum()));
        SaleCreateEventReq saleCreateEventReq = new SaleCreateEventReq();
        saleCreateEventReq.setEventName(WorkOrderEventConstant.TOMORROW_CLINIC_CREATE_EVENT);
        saleCreateEventReq.setTenantId(DockingConstant.TENANT_ID);
        saleCreateEventReq.setRequestId(IdWorker.getId());
        saleCreateEventReq.setBelongUserErpSn(bsUserInfoVO.getErpId());
        saleCreateEventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        saleCreateEventReq.setSource(WorkOrderSource.USER.getCode());
        saleCreateEventReq.setProcessTitle(String.format(WorkOrderEventConstant.TOMORROW_CLINIC_CREATE_EVENT_PROCESS_TITLE, dto.getCureReserveNum()));
        saleCreateEventReq.setExtraInfo(healthExtraInfo);
        return (JSONObject) JSONObject.toJSON(saleCreateEventReq);
    }

}
