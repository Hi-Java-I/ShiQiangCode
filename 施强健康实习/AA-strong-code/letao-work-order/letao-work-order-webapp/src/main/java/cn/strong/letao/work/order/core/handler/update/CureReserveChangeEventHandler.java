package cn.strong.letao.work.order.core.handler.update;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.health.CureReserveChangeTypeEnum;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.core.invalidEventHandler.InvalidCommonEventHandler;
import cn.strong.letao.work.order.core.invalidEventHandler.ToBeReceivedInvalidEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.update.CureReserveChangeEventReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.task.utils.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author 预约单变更事件
 */
@Api("预约单变更事件")
@Component
@Slf4j
public class CureReserveChangeEventHandler implements WorkOrderEventHandler<CureReserveChangeEventReq,Object> {

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;

    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private ToBeReceivedInvalidEventHandler toBeReceivedInvalidEventHandler;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public CureReserveChangeEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,CureReserveChangeEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<CureReserveChangeEventReq, Object> event) {
        checkParam(event);
        //查询工单集合
        List<WorkorderInfo> workOrderInfoList=queryList(event.request());
        //预约单取消处理
        doCureReserveCancel(event.request(),workOrderInfoList);
        //预约单核销处理--判断是否处理过
        doCureReserveWriteOff(event.request(),workOrderInfoList);

    }

    private void doCureReserveWriteOff(CureReserveChangeEventReq request, List<WorkorderInfo> workOrderInfoList) {
        if((!CureReserveChangeTypeEnum.WRITE_OFF.getCode().equals(request.getChangeType()))||CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        toBeReceivedInvalidEventHandler.assistantCommonInvalidDeal(workOrderInfoList, WorkOrderEventType.CURE_RESERVE_WRITE_OFF);
        // 自动完成埋点
        eventRecordService.saveBatchEventRecord(workOrderInfoList, BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT, request.getReason());
    }

    private void doCureReserveCancel(CureReserveChangeEventReq request, List<WorkorderInfo> workOrderInfoList) {
        if((!CureReserveChangeTypeEnum.CANCEL.getCode().equals(request.getChangeType()))||CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        toBeReceivedInvalidEventHandler.assistantCommonInvalidDeal(workOrderInfoList, WorkOrderEventType.CURE_RESERVE_CANCEL);
        // 失效埋点
        eventRecordService.saveBatchEventRecord(workOrderInfoList, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, request.getReason());
    }

    /**
     * 查询工单列表（复诊未确认，复诊不同意，复诊核销，复诊跟踪工单）
     * @param request 参数
     * @return 工单列表
     */
    private List<WorkorderInfo> queryList(CureReserveChangeEventReq request) {
        //根据预约单id查询给工单信息(复诊未确认，复诊不同意，复诊跟踪工单)
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("extra_info_cureReserveId",request.getCureReserveId());
        queryWrapper.in("state",globalCommonEventHandler.getNoCompleteState());
        queryWrapper.in("business_type",getBusinessType());
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        queryWrapper.eq("is_deleted", Boolean.FALSE);
        List<WorkorderInfo> workOrderInfoList= workorderInfoService.list(queryWrapper);

        //查询复诊核销工单
        QueryWrapper<WorkorderInfo> query=new QueryWrapper<>();
        query.eq("extra_info_ucDoctorId", request.getUcDoctorId());
        query.eq("extra_info_ucPatientId", request.getUcPatientId());
        query.in("state",globalCommonEventHandler.getNoCompleteState());
        query.eq("business_type",WorkOrderBusinessType.EFFECTIVE_SCAN_CODE.getCode());
        query.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        query.eq("is_deleted", Boolean.FALSE);
        List<WorkorderInfo> queryList= workorderInfoService.list(query);

        List<WorkorderInfo> list=new ArrayList<>();
        if(CollectionUtils.isNotEmpty(workOrderInfoList)){
            list.addAll(workOrderInfoList);
        }
        if(CollectionUtils.isNotEmpty(queryList)){
            list.addAll(queryList);
        }
       return list;
    }

    private List<Integer> getBusinessType(){
        //复诊未确认，复诊不同意，复诊跟踪工单
        List<Integer> businessType=new ArrayList<>();
        businessType.add(WorkOrderBusinessType.FOLLOWUP_DATE_DISAGREE.getCode());
        businessType.add(WorkOrderBusinessType.FOLLOWUP_DATE_UN_CONFIRM.getCode());
        businessType.add(WorkOrderBusinessType.FOLLOWUP_TRACK.getCode());
        return businessType;
    }

    private void checkParam(WorkOrderEvent<CureReserveChangeEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        CureReserveChangeEventReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.notNull(request.getChangeType(), "变更类型不能为空");
        Asserts.notNull(request.getCureReserveId(), "预约单id不能为空");
        Asserts.notNull(request.getUcDoctorId(),"用户中心医生id不能为空");
        Asserts.notNull(request.getUcPatientId(),"用户中心患者ID不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }
}
