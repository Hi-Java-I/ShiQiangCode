package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.SignForInvalidEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import jodd.util.StringUtil;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author wangjie
 * 2023/7/1 17:58
 */
@Api("签收工单失效处理器")
@Component
public class SignForInvalidEventHandler extends InvalidCommonEventHandler<SignForInvalidEventReq,Object>{
    @Override
    public SignForInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,SignForInvalidEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<SignForInvalidEventReq, Object> event) {
        checkParam(event);
        //查询工单列表
        List<WorkorderInfo> workOrderInfoList=querySignForWorkOrderInfo(event.request());
        assistantCommonInvalidDeal(workOrderInfoList,WorkOrderEventType.SIGN_FOR_INVALID_EVENT);
//        event.response(WorkOrderResp.builder().workOrderIds(CollectionUtils.convertToSet(workOrderInfoList, WorkorderInfo::getId)).build());
        // 优化上述代码
        Set<Long> bdWorkOrderIds = workOrderInfoList.stream()
                .filter(e -> WorkOrderType.BD_REPLY.getCode().equals(e.getType()))
                .map(WorkorderInfo::getId).collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(bdWorkOrderIds)) {
            event.response(WorkOrderResp.builder().workOrderIds(bdWorkOrderIds).build());
        }
        eventRecordService.saveBatchEventRecord(createBusinessEventRecordReqList(workOrderInfoList, event.request().getReason()));
    }

    private void checkParam(WorkOrderEvent<SignForInvalidEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        SignForInvalidEventReq request=event.request();
        Asserts.notNull(event.request(),"签收工单失效参数不能为空");
        Asserts.notNull(request.getUcPatientId(), "用户中心患者id不能为空");
    }
    private List<WorkorderInfo> querySignForWorkOrderInfo(SignForInvalidEventReq request) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId",request.getUcPatientId());
        if(request.getUcDoctorId()!=null){
            queryWrapper.eq("extra_info_ucDoctorId",request.getUcDoctorId());
        }
        if(StringUtil.isNotBlank(request.getSerialNumber())){
            queryWrapper.eq("extra_info->'$.serialNumber'",request.getSerialNumber());
        }
        queryWrapper.eq("business_type", WorkOrderBusinessType.SIGN_FOR.getCode());
        queryWrapper.in("state",globalCommonEventHandler.getNoCompleteState());
        if (request.getAssistantStatus()){
            queryWrapper.eq("type",WorkOrderType.DA_FOLLOW.getCode());
        }
        return workorderInfoService.list(queryWrapper);
    }
}
