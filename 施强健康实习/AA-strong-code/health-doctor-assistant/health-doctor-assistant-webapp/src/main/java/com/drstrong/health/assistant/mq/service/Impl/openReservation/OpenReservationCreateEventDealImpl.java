package com.drstrong.health.assistant.mq.service.Impl.openReservation;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.OPEN_RESERVATION_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 开通预约工单创建事件
 */
@Slf4j
@Component(OPEN_RESERVATION_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class OpenReservationCreateEventDealImpl implements IDealEventStrategy {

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
        Long doctorId = (Long) request.getRequest();
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        DoctorVO doctorVO = workOrderEventParent.getDoctorInfoById(doctorId);
        healthExtraInfo.setUcDoctorId(doctorVO.getUcUserId());
        healthExtraInfo.setDoctorId(doctorVO.getId());
        healthExtraInfo.setUcDoctorName(doctorVO.getName());
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByOldDoctorId(doctorId);
        if (bsUserInfoVO == null) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        healthExtraInfo.setUcBDId(bsUserInfoVO.getUcUserId());
        healthExtraInfo.setUcBDName(bsUserInfoVO.getUserName());
        healthExtraInfo.setIcon(Optional.ofNullable(doctorVO).map(DoctorVO::getHeadUrl).orElse(StringUtils.EMPTY));
        healthExtraInfo.setWorkOrderTask(String.format(WorkOrderEventConstant.OPEN_RESERVATION_CREATE_EVENT_WORK_ORDER_TAST, doctorVO.getName()));
        SaleCreateEventReq saleCreateEventReq = new SaleCreateEventReq();
        saleCreateEventReq.setEventName(WorkOrderEventConstant.OPEN_RESERVATION_CREATE_EVENT);
        saleCreateEventReq.setTenantId(DockingConstant.TENANT_ID);
        saleCreateEventReq.setRequestId(IdWorker.getId());
        saleCreateEventReq.setBelongUserErpSn(bsUserInfoVO.getErpId());
        saleCreateEventReq.setPriority(WorkOrderPriority.NORMAL.getCode());
        saleCreateEventReq.setSource(WorkOrderSource.USER.getCode());
        saleCreateEventReq.setProcessTitle(String.format(WorkOrderEventConstant.OPEN_RESERVATION_CREATE_EVENT_PROCESS_TITLE, doctorVO.getName()));
        saleCreateEventReq.setExtraInfo(healthExtraInfo);
        return (JSONObject) JSONObject.toJSON(saleCreateEventReq);
    }

}
