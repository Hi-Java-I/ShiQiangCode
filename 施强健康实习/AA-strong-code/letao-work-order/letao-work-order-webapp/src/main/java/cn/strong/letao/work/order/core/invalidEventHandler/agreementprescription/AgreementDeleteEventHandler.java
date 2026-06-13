package cn.strong.letao.work.order.core.invalidEventHandler.agreementprescription;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.invalidEventHandler.InvalidCommonEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.AgreementDeleteEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.task.utils.CollectionUtil;
import cn.strong.permission.enums.IsDeleteEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 协定方删除事件:协定方待审核、协定方医生审核不通过 工单失效
 * @author wangjie
 */
@Api("协定方删除事件")
@Component
public class AgreementDeleteEventHandler extends InvalidCommonEventHandler<AgreementDeleteEventReq,Object> {

    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    EventRecordService eventRecordService;

    private static final String PROCESS_TITLE="协定方删除，工单失效";

    @Override
    public AgreementDeleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, AgreementDeleteEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<AgreementDeleteEventReq, Object> event) {
        checkParam(event);
        AgreementDeleteEventReq request=event.request();
        //查询失效工单
        List<WorkorderInfo> workOrderInfoList=queryAgreementWorkOrderList(request);
        //失效工单处理
        invalidBatchCommonDeal(workOrderInfoList,PROCESS_TITLE,WorkOrderEventType.AGREEMENT_DELETE_EVENT.getCode());
        //埋点
        eventRecordService.saveBatchEventRecord(workOrderInfoList, BuriedPointEventType.WORK_ORDER_COMPLETE_EVENT, request.getReason());
        event.response(setResult(workOrderInfoList));
    }

    /**
     * 设置返回值
     */
    private WorkOrderResp setResult(List<WorkorderInfo> workOrderInfoList) {
        if(workOrderInfoList==null){
            workOrderInfoList=new ArrayList<>();
        }
        return WorkOrderResp.builder().workOrderIds(workOrderInfoList.stream().map(WorkorderInfo::getId).collect(Collectors.toSet())).build();
    }


    private void checkParam(WorkOrderEvent<AgreementDeleteEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        AgreementDeleteEventReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notEmpty(request.getOrderSn(),"orderSn不能为空");
        Asserts.notNull(request.getUcDoctorId(),"ucDoctorId不能为空");
        Asserts.notNull(request.getUcDoctorName(),"ucDoctorName不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
    }

    /**
     * 查询 协定方待审核/医生审核不通过的工单
     * 理论上同时只会存在一个工单
     * @param request 请求参数
     * @return 工单
     */
    private List<WorkorderInfo> queryAgreementWorkOrderList(AgreementDeleteEventReq request) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode());
        queryWrapper.in("business_type", getBusinessType());
        queryWrapper.in("state",globalCommonEventHandler.getNoCompleteState());
        queryWrapper.in("extra_info_orderSn",getOrderSnList(request.getOrderSn()));
        queryWrapper.eq("extra_info_ucDoctorId",request.getUcDoctorId());
        return workorderInfoService.list(queryWrapper);
    }

    /**
     * orderSn增加双引号
     */
    private List<String> getOrderSnList(List<String> orderSn) {
        List<String> list=new ArrayList<>();
        for(String sn:orderSn){
            list.add("\""+sn+"\"");
        }
        return list;
    }

    private Set<Integer> getBusinessType() {
        Set<Integer> typeSet=new HashSet<>();
        typeSet.add(WorkOrderBusinessType.AGREEMENT_APPROVAL.getCode());
        typeSet.add(WorkOrderBusinessType.AGREEMENT_DOCTOR_FAIL.getCode());
        return typeSet;
    }
}
