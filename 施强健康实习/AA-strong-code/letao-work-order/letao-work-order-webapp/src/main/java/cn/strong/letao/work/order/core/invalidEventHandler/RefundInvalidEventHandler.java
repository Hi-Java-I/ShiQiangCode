package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.createEventHandler.RefundCreateEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.invalid.RefundInvalidEventReq;
import cn.strong.permission.enums.IsDeleteEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import jodd.util.StringUtil;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;

/**
 * @author wangjie
 * 售后单取消--签收工单失效，处理中的-自动完成
 */
@Api("售后单取消事件")
@Component
public class RefundInvalidEventHandler extends InvalidCommonEventHandler<RefundInvalidEventReq,Object>{

    @Override
    public RefundInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,RefundInvalidEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<RefundInvalidEventReq, Object> event) {
        checkParam(event);
        WorkorderInfo workorderInfo=getWorkOrderBySerialNumber(event.request().getSerialNumber());
        if(workorderInfo==null){
            return;
        }
        assistantCommonInvalidDeal(Collections.singletonList(workorderInfo),WorkOrderEventType.REFUND_INVALID_EVENT);
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, event.request().getReason());
    }

    private WorkorderInfo getWorkOrderBySerialNumber(String serialNumber) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("business_type", WorkOrderBusinessType.SIGN_FOR.getCode());
        queryWrapper.eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode());
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.in("state",globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("extra_info->'$.serialNumber'", serialNumber);
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void addWorkOrderInfoExtra(WorkorderInfo workorderInfo,RefundInvalidEventReq request) {
        HealthExtraInfo extraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
        if(StringUtil.isNotBlank(request.getAfterSaleNumber())){
            extraInfo.setAfterSaleNumber(request.getAfterSaleNumber());
        }
        if(request.getFollUpPlanId()!=null){
            extraInfo.setFollUpPlanId(request.getFollUpPlanId());
        }
        workorderInfo.setExtraInfo(JsonUtils.toJSONString(extraInfo));
    }


    private void checkParam(WorkOrderEvent<RefundInvalidEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        RefundInvalidEventReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notNull(request.getSerialNumber(),"处方编号不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
    }
}
