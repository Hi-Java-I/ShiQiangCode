package com.drstrong.health.assistant.mq.service.Impl.prescriptionNoPayNum;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.PrescriptionWaitPurchaseNumCreateEventReq;
import cn.strong.letao.work.order.model.request.create.agreementprescription.AgreementApprovalCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.PrescriptionPurchaseNumReminderMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Set;

import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

@Data
@Component(WorkOrderEventConstant.PRESCRIPTION_WAIT_PURCHASE_NUM_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class PrescriptionWaitPurchaseNumCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    private static final String WORK_ORDER_CONTENT = "您所服务的医生名下目前有%s个处方未完成购买，请及时联系患者购买，处方有效时间72小时。";

    private static final String TITLE = "处方待购数提醒";

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        PrescriptionPurchaseNumReminderMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), PrescriptionPurchaseNumReminderMqMsg.class);
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdInfoByUcUserId(msg.getBdUcId());
        if (Objects.isNull(bsUserInfoVO)) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setUcBDId(bsUserInfoVO.getUcUserId());
        healthExtraInfo.setUcBDName(bsUserInfoVO.getUserName());
        healthExtraInfo.setReminderType(AccountTypeEnum.ASSISTANT.getValue());
        healthExtraInfo.setReminder(bsUserInfoVO.getUserName());
        healthExtraInfo.setErpSn(bsUserInfoVO.getErpId());
        PrescriptionWaitPurchaseNumCreateEventReq req = new PrescriptionWaitPurchaseNumCreateEventReq();
        req.setTitle(TITLE);
        req.setNum(msg.getNum());
        req.setBelongUserId(bsUserInfoVO.getUcUserId());
        req.setBdUcId(bsUserInfoVO.getUcUserId());
        req.setEventName(WorkOrderEventConstant.PRESCRIPTION_WAIT_PURCHASE_NUM_CREATE_EVENT);
        req.setTenantId(DockingConstant.TENANT_ID);
        req.setRequestId(IdWorker.getId());
        req.setPriority(WorkOrderPriority.NORMAL.getCode());
        req.setSource(WorkOrderSource.SYSTEM.getCode());
        healthExtraInfo.setWorkOrderTask(String.format(WORK_ORDER_CONTENT, msg.getNum()));
        req.setExtraInfo(healthExtraInfo);
        req.setProcessTitle(TITLE);
        return (JSONObject) JSONObject.toJSON(req);
    }

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {

    }
}
