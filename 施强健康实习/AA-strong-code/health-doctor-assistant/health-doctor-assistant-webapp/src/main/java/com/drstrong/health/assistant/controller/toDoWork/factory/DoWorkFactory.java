package com.drstrong.health.assistant.controller.toDoWork.factory;

import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import com.drstrong.health.assistant.service.toDoWork.ToDoWorkStrategyService;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * @ClassName: DoWorkFactory
 * @Description:
 * @Author: yaofeng
 * @create: 2024-08-12 20:30
 **/
@Service
@Slf4j
public class DoWorkFactory {
    private static Map<WorkOrderBusinessType, WorkOrderDataDealHandle> factory = Maps.newConcurrentMap();

    public static void registService(WorkOrderBusinessType workOrderBusinessType, WorkOrderDataDealHandle toDoWorkStrategyService) {
        factory.put(workOrderBusinessType, toDoWorkStrategyService);
    }

    public static WorkOrderDataDealHandle getHandler(WorkOrderBusinessType workOrderBusinessType) {
        if (Objects.isNull(workOrderBusinessType)) {
            return null;
        }
        WorkOrderDataDealHandle workOrderDataDealHandle = factory.get(workOrderBusinessType);
        if (Objects.isNull(workOrderDataDealHandle)) {
            log.warn("暂不支持该待办类型");
        }
        return workOrderDataDealHandle;
    }
}
