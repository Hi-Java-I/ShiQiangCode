package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.health.ReminderInvalidTypeEnum;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.ReminderInvalidEventReq;
import cn.strong.permission.enums.IsDeleteEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author wangjie
 */
@Api("复诊提醒失效处理器")
@Component
public class ReminderInvalidEventHandler extends InvalidCommonEventHandler<ReminderInvalidEventReq,Object>{

    @Override
    public ReminderInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,ReminderInvalidEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<ReminderInvalidEventReq, Object> event) {
        checkParam(event);
        //查询失效的工单列表
        List<WorkorderInfo> workOrderInfoList=queryInvalidWorkOrderInfoList(event.request());
        assistantCommonInvalidDeal(workOrderInfoList,WorkOrderEventType.REMINDER_INVALID_EVENT);
        eventRecordService.saveBatchEventRecord(createBusinessEventRecordReqList(workOrderInfoList, event.request().getReason()));
    }

    private List<WorkorderInfo> queryInvalidWorkOrderInfoList(ReminderInvalidEventReq request) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("business_type", WorkOrderBusinessType.REMINDER.getCode());
        queryWrapper.eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode());
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.in("state",globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("extra_info_ucPatientId", request.getUcPatientId());
        //虚拟电话-不需要查询医生信息
        if(!ReminderInvalidTypeEnum.PHONE_COMMUNICATE.getCode().equals(request.getInvalidType())){
            queryWrapper.eq("extra_info_ucDoctorId", request.getUcDoctorId());
        }
        if(request.getPrescriptionId()!=null){
            queryWrapper.eq("extra_info_prescriptionId", request.getPrescriptionId());
        }
        if(ReminderInvalidTypeEnum.MEDICATION_PLAN.getCode().equals(request.getInvalidType())){
            queryWrapper.lt("extra_info->'$.medicationEndTime'", request.getMedicationEndTime());
        }
        return workorderInfoService.list(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<ReminderInvalidEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        ReminderInvalidEventReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notNull(request.getInvalidType(),"失效类型不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
        if(ReminderInvalidTypeEnum.PHONE_COMMUNICATE.getCode().equals(request.getInvalidType())){
            Asserts.notNull(request.getUcPatientId(),"用户中心患者id不能为空");
        }
        Asserts.notNull(request.getUcDoctorId(),"用户中心医生id不能为空");
        if(ReminderInvalidTypeEnum.MEDICATION_PLAN.getCode().equals(request.getInvalidType())){
            Asserts.notNull(request.getMedicationEndTime(),"新增用药计划时间不能为空");
        }
    }
}
