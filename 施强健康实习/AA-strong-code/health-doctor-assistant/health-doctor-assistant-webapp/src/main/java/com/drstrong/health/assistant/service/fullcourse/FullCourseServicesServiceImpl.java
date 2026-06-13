package com.drstrong.health.assistant.service.fullcourse;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.PendingWholePatientServiceCreateEventReq;
import cn.strong.letao.work.order.model.request.invalid.PendingWholePatientServiceInvalidEventReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.assistant.feign.pro.UserFeignPlus;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/7 9:59
 */
@Service
@Slf4j
public class FullCourseServicesServiceImpl implements IFullCourseServicesService {
    @Resource
    private FullCourseServicesCacheManager fullCourseServicesCacheManager;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Value("${fullCourseServices.workOrderTaskName:%s（患者）未加入全病程管理服务，请尽快确认}")
    private String workOrderTaskName;

    @Override
    public void wholePatientServiceCreateEvent(boolean isYesterday) {
        log.info("=====================开始生成全病程工单========================");

        // 1. 获取数据库中需要生成工单的Key
        List<String> notNeedWordOrderKey = getNotNeedWordOrderKey();

        // 2. 获取缓存中需要生成工单的Key
        List<String> needWorkOrderKey = fullCourseServicesCacheManager.rangeFullCourseServicesFlag(isYesterday);
        if (CollUtil.isEmpty(needWorkOrderKey)) {
            return;
        }

        // 3. 生成工单
        createWorkOrder(notNeedWordOrderKey, needWorkOrderKey);
        log.info("=====================结束生成全病程工单========================");
    }

    private void createWorkOrder(List<String> notNeedWordOrderKey, List<String> needWorkOrderKey) {
        needWorkOrderKey.forEach(x -> {
            if (!notNeedWordOrderKey.contains(x)) {
                List<String> list = CharSequenceUtil.split(x, "-");
                wholePatientServiceCreateWorkOrder(Long.parseLong(list.get(0)), Long.parseLong(list.get(1)));
            }
        });
    }

    private List<String> getNotNeedWordOrderKey() {
        List<FullCourseRecordResponse> join = patientFeignPlus.getFullCourseServicesByFlag(YesNoEnum.YES.getValue());

        List<String> notNeedWorkOrderKey = Lists.newArrayList();
        if (CollUtil.isNotEmpty(join)) {
            notNeedWorkOrderKey = join.stream().map(x -> String.format("%s-%s", x.getUcDoctorId(), x.getUcPatientId())).collect(Collectors.toList());

        }
        return notNeedWorkOrderKey;
    }

    @Override
    public void wholePatientServiceInvalidEvent(Long ucDoctorId, Long ucPatientId) {
        wholePatientServiceInvalidWorkOrder(ucDoctorId, ucPatientId);
    }

    @Override
    public void wholePatientServiceCreateWorkOrder(Long ucDoctorId, Long ucPatientId) {
        PendingWholePatientServiceCreateEventReq pendingWholePatientServiceCreateEventReq = new PendingWholePatientServiceCreateEventReq();
        pendingWholePatientServiceCreateEventReq.setEventName(WorkOrderEventType.PENDING_WHOLE_PATIENT_SERVICE_CREATE_EVENT.getName());
        pendingWholePatientServiceCreateEventReq.setTenantId(DockingConstant.TENANT_ID);
        pendingWholePatientServiceCreateEventReq.setSource(1);
        pendingWholePatientServiceCreateEventReq.setRequestId(IdWorker.getId());

        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setUcPatientId(ucPatientId);
        healthExtraInfo.setUcDoctorId(ucDoctorId);
        healthExtraInfo.setReminderType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
        healthExtraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        PatientVO patientVO = workOrderEventParent.getPatientInfoByUcIdV2(ucPatientId);
        DoctorVO doctorVO = workOrderEventParent.getDoctorInfoByUcIdV2(ucDoctorId);
        healthExtraInfo.setUcPatientName(CharSequenceUtil.isNotEmpty(patientVO.getName()) ? patientVO.getName() : String.format("患者%s", ucPatientId));
        healthExtraInfo.setPatientId(patientVO.getId());
        healthExtraInfo.setUcDoctorName(doctorVO.getName());
        healthExtraInfo.setIcon(CharSequenceUtil.isNotEmpty(patientVO.getHeadUrl()) ? patientVO.getHeadUrl() : CharSequenceUtil.EMPTY);

        healthExtraInfo.setWorkOrderTask(String.format(workOrderTaskName, userFeignPlus.getUserNameByAccountTypeAndUcUserId(AccountTypeEnum.PATIENT.getValue(), ucPatientId)));
        pendingWholePatientServiceCreateEventReq.setExtraInfo(healthExtraInfo);
        //异步调用创建全病程服务工单
        log.info("异步调用创建全病程服务工单 req:{}", JSON.toJSONString(pendingWholePatientServiceCreateEventReq));
        workOrderCenterFeignClient.sendEventHandleAsync((JSONObject) JSON.toJSON(pendingWholePatientServiceCreateEventReq));
    }

    @Override
    public void wholePatientServiceInvalidWorkOrder(Long ucDoctorId, Long ucPatientId) {
        PendingWholePatientServiceInvalidEventReq pendingWholePatientServiceInvalidEventReq = new PendingWholePatientServiceInvalidEventReq();
        pendingWholePatientServiceInvalidEventReq.setEventName(WorkOrderEventType.PENDING_WHOLE_PATIENT_SERVICE_INVALID_EVENT.getName());
        pendingWholePatientServiceInvalidEventReq.setTenantId(DockingConstant.TENANT_ID);
        pendingWholePatientServiceInvalidEventReq.setRequestId(IdWorker.getId());
        pendingWholePatientServiceInvalidEventReq.setUcPatientId(ucPatientId);
        pendingWholePatientServiceInvalidEventReq.setUcDoctorId(ucDoctorId);

        //调用失效全病程服务工单
        log.info("调用失效全病程服务工单 req:{}", JSON.toJSONString(pendingWholePatientServiceInvalidEventReq));
        workOrderCenterFeignClient.sendEventHandle((JSONObject) JSON.toJSON(pendingWholePatientServiceInvalidEventReq));
    }
}
