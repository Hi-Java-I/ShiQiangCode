package com.drstrong.health.assistant.controller.toDoWork.factory;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;

/**
 * @ClassName: DataDealFactory
 * @Description:
 * @Author: yaofeng
 * @create: 2024-08-12 20:13
 **/

public interface WorkOrderDataDealHandle {

    /**
     * 处理工单数据
     *
     * @param workOrderResp
     * @param workOrderBusinessType
     * @return void
     * @date 2024/8/12 20:18
     **/

    void doWork(WorkOrderInfoResp workOrderResp, WorkOrderBusinessType workOrderBusinessType);

    /**
     * 调用乐淘创建代办方法
     *
     * @return void
     * @date 2024/8/12 20:18
     **/
    void create();
}
