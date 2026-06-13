package com.drstrong.health.assistant.mq.service.Impl.prescription;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.drstrong.health.assistant.model.request.PrescriptionDeniedEventRequest;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.constants.WorkOrderSource;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.PRESCRIPTION_RECOM_DENIED_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @author zhangzhenwu
 * @since 2024/06/13
 */
@Slf4j
@Component(PRESCRIPTION_RECOM_DENIED_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class PrescriptionRecomDeniedCreateDealImpl implements IDealEventStrategy {
    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Value("${doctor.img-url.prefix}")
    private String doctorHeadUrlPrefix;

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        PrescriptionDeniedEventRequest deniedEventRequest = new ObjectMapper().convertValue(request.getRequest(), PrescriptionDeniedEventRequest.class);
        SaleCreateEventReq req = new SaleCreateEventReq();
        req.setExtraInfo(fillExtraInfo(deniedEventRequest));
        req.setBelongUserErpSn(deniedEventRequest.getErpId());
        req.setPriority(WorkOrderPriority.NORMAL.getCode());
        req.setEventName(request.getEventName());
        req.setSource(WorkOrderSource.USER.getCode());
        req.setRequestId(IdWorker.getId());
        req.setProcessTitle(DoctorAssistantConstant.RECOM_PRESCRIPTION_NOT_PASS_PROCESS_TITLE);
        log.info("发送推荐处方审核未通过事件处理类：{}", JSONUtil.toJsonStr(req));
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo fillExtraInfo(PrescriptionDeniedEventRequest deniedEventRequest) {
        log.info("发送推荐处方审核未通过处理类request:{}", JSONUtil.toJsonStr(deniedEventRequest));
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setUcDoctorId(deniedEventRequest.getUcDoctorId());
        healthExtraInfo.setDoctorId(deniedEventRequest.getDoctorId());
        healthExtraInfo.setUcDoctorName(deniedEventRequest.getUcDoctorName());
        healthExtraInfo.setUcBDId(deniedEventRequest.getUcBDId());
        healthExtraInfo.setUcBDName(deniedEventRequest.getUcBDName());
        healthExtraInfo.setWorkOrderTask(getWorkOrderTask(deniedEventRequest));
        healthExtraInfo.setPrescriptionRecomId(deniedEventRequest.getPrescriptionRecomId());
        healthExtraInfo.setPrescriptionRecomSn(deniedEventRequest.getPrescriptionRecomSn());
        log.info("healthExtraInfo:{}", JSONUtil.toJsonStr(healthExtraInfo));
        return healthExtraInfo;
    }

    private String getWorkOrderTask(PrescriptionDeniedEventRequest deniedEventRequest) {
        String getMsgTxt = String.format(DoctorAssistantConstant.RECOM_PRESCRIPTION_NOT_PASS_REASON_TASK_DESC, deniedEventRequest.getUcDoctorName());
        if (StrUtil.isNotEmpty(deniedEventRequest.getAuditRemark())) {
            getMsgTxt = getMsgTxt + String.format(DoctorAssistantConstant.RECOMMENDED_PRESCRIPTION_NOT_PASS_REASON, deniedEventRequest.getAuditRemark());
        }
        return getMsgTxt;
    }

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return null;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {

    }
}