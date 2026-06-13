package com.drstrong.health.assistant.chain.allot;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.bo.AllotDoctorAssistantWorkOrderBO;
import com.drstrong.health.assistant.bo.AllotWorkOrderBO;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author liping
 * @version 1.0
 * @title WorkOrderAllotManager
 * @description
 * @create 2023/11/2
 */
public abstract class WorkOrderAllotManager {

    /**
     * 下一个分配工单处理类
     */
    protected WorkOrderAllotManager nextManager;

    /**
     * 设置下一个分配工单处理类
     */
    public void setNextManager(WorkOrderAllotManager nextManager) {
        this.nextManager = nextManager;
    }

    /**
     * 分配工单处理方法
     */
    public abstract void handleAllot(AllotDoctorAssistantWorkOrderBO bo);

    /**
     * List格式转换，测试工单/正式工单分流
     * @param bo
     * @param workOrderInfoRespList
     * @return
     */
    protected static void buildWorkOrderBoList(AllotDoctorAssistantWorkOrderBO bo, List<WorkOrderInfoResp> workOrderInfoRespList) {
        Set<Long> testUcDoctorIdSet = bo.getTestUcDoctorIdSet();
        List<AllotWorkOrderBO> workOrderBoList = new ArrayList<>(workOrderInfoRespList.size());
        List<AllotWorkOrderBO> testWorkOrderBoList = new ArrayList<>();
        for (WorkOrderInfoResp workOrderInfo : workOrderInfoRespList) {
            // 解析拓展字段
            HealthExtraInfo info = JSON.parseObject(workOrderInfo.getExtraInfo(), HealthExtraInfo.class);
            AllotWorkOrderBO allotWorkOrderBo = buildAllotWorkOrderBo(workOrderInfo, info);
            if (testUcDoctorIdSet.contains(info.getUcDoctorId())) {
                testWorkOrderBoList.add(allotWorkOrderBo);
            } else {
                workOrderBoList.add(allotWorkOrderBo);
            }
        }
        bo.getFormalAllotBo().setAllotWorkOrderList(workOrderBoList);
        bo.getTestAllotBo().setAllotWorkOrderList(testWorkOrderBoList);
    }

    private static AllotWorkOrderBO buildAllotWorkOrderBo(WorkOrderInfoResp workOrderInfo, HealthExtraInfo info) {
        AllotWorkOrderBO allotWorkOrderBo = new AllotWorkOrderBO();
        allotWorkOrderBo.setWorkOrderId(workOrderInfo.getId());
        allotWorkOrderBo.setPreAllotDoctorAssistantLetaoUserId(workOrderInfo.getBelongUserId());
        allotWorkOrderBo.setPreAllotDoctorAssistantErpId(info.getErpSn());
        allotWorkOrderBo.setUcDoctorId(info.getUcDoctorId());
        allotWorkOrderBo.setUcPatientId(info.getUcPatientId());
        allotWorkOrderBo.setAllocateTag(info.getAllocateTag());
        allotWorkOrderBo.setHasTransmit(info.getTransferFlag() == 0 ? Boolean.FALSE : Boolean.TRUE);
        return allotWorkOrderBo;
    }

}
