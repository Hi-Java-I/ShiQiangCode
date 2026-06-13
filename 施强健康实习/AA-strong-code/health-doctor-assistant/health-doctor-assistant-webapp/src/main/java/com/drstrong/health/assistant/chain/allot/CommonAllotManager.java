package com.drstrong.health.assistant.chain.allot;

import cn.hutool.core.collection.CollUtil;
import cn.strong.common.base.SortedPageRequest;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.workorder.GroupToBeAllocateNumRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.drstrong.health.assistant.bo.AllotDoctorAssistantWorkOrderBO;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.WorkOrderStateTypeEnum;
import com.drstrong.health.common.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liping
 * @version 1.0
 * @title CommonAllotManager
 * @description 常规梯队工单分配管理类
 * @create 2023/11/2
 */
@Component
@Slf4j
public class CommonAllotManager extends WorkOrderAllotManager {

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private IWorkOrderService workOrderService;

    @Value(value = "${doctor.assistant.first.echelon.workorder.type}")
    protected String firstEchelon;

    @Value(value = "${doctor.assistant.second.echelon.workorder.type}")
    protected String secondEchelon;

    @Value(value = "${doctor.assistant.third.echelon.workorder.type}")
    protected String thirdEchelon;

    @Override
    public void handleAllot(AllotDoctorAssistantWorkOrderBO bo) {
        log.info("CommonAllotManager handleAllot start");
        // 获取所有未分配工单类型的数量
        Set<Integer> firstEchelonTypeSet = echelonStrConvertToSet(firstEchelon);
        Set<Integer> secondEchelonTypeSet = echelonStrConvertToSet(secondEchelon);
        Set<Integer> thirdEchelonTypeSet = echelonStrConvertToSet(thirdEchelon);
        List<Integer> businessTypeList = new ArrayList<>();
        businessTypeList.addAll(firstEchelonTypeSet);
        businessTypeList.addAll(secondEchelonTypeSet);
        businessTypeList.addAll(thirdEchelonTypeSet);

        if (CollUtil.isEmpty(businessTypeList)) {
            nextManager.handleAllot(bo);
            return;
        }

        List<GroupToBeAllocateNumRespDto> groupToBeAllocateNumRespDtoList = workOrderCenterFeignPlus.getGroupToBeAllocateNum(businessTypeList);

        // 第一梯队工单数
        Long firstEchelonTypeNum = getEchelonTypeNum(firstEchelonTypeSet, groupToBeAllocateNumRespDtoList);
        if (firstEchelonTypeNum != 0 && Objects.equals(bo.getAllotEndFlag(), Boolean.FALSE)) {
            dealBoWorkOrderListByEchelonTypeSet(bo, firstEchelonTypeSet);
            workOrderService.workOrderPreAllotToPool(bo, bo.getFormalAllotBo());
            workOrderService.workOrderPreAllotToPool(bo, bo.getTestAllotBo());
            bo.buildAllotEndFlag();
        }

        // 第二梯队工单数
        Long secondEchelonTypeNum = getEchelonTypeNum(secondEchelonTypeSet, groupToBeAllocateNumRespDtoList);
        if (secondEchelonTypeNum != 0 && Objects.equals(bo.getAllotEndFlag(), Boolean.FALSE)) {
            dealBoWorkOrderListByEchelonTypeSet(bo, secondEchelonTypeSet);
            workOrderService.workOrderPreAllotToPool(bo, bo.getFormalAllotBo());
            workOrderService.workOrderPreAllotToPool(bo, bo.getTestAllotBo());
            bo.buildAllotEndFlag();
        }

        // 第三梯队工单数
        Long thirdEchelonTypeNum = getEchelonTypeNum(thirdEchelonTypeSet, groupToBeAllocateNumRespDtoList);
        if (thirdEchelonTypeNum != 0 && Objects.equals(bo.getAllotEndFlag(), Boolean.FALSE)) {
            dealBoWorkOrderListByEchelonTypeSet(bo, thirdEchelonTypeSet);
            workOrderService.workOrderPreAllotToPool(bo, bo.getFormalAllotBo());
            workOrderService.workOrderPreAllotToPool(bo, bo.getTestAllotBo());
            bo.buildAllotEndFlag();
        }

        if (Objects.equals(Boolean.TRUE, bo.getAllotEndFlag())) {
            log.info("CommonAllotManager handleAllot end -> save result");
            workOrderService.dealWorkOrderBufferPool(bo);
        } else {
            nextManager.handleAllot(bo);
        }
    }

    private void dealBoWorkOrderListByEchelonTypeSet(AllotDoctorAssistantWorkOrderBO bo, Set<Integer> echelonTypeSet) {
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setBusinessTypes(echelonTypeSet);
        req.setState(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode());
        req.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        req.setBelongUserId(0L);
        LinkedHashMap<String, SortedPageRequest.Direction> sortMap = new LinkedHashMap<>();
        sortMap.put("id", SortedPageRequest.Direction.ASC);
        req.setSortMap(sortMap);
        req.setLimit(bo.getQueryWorkOrderLimit());
        List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
        buildWorkOrderBoList(bo, workOrderInfoRespList);
    }

    private Long getEchelonTypeNum(Set<Integer> echelonTypeSet, List<GroupToBeAllocateNumRespDto> groupToBeAllocateNumRespDtoList) {
        Long echelonTypeWorkOrderSum = 0L;
        for (GroupToBeAllocateNumRespDto dto : groupToBeAllocateNumRespDtoList) {
            if (echelonTypeSet.contains(dto.getBusinessType())) {
                echelonTypeWorkOrderSum += dto.getToBeAllocateNum();
            }
        }
        log.info("getEchelonTypeNum：{}，{}", echelonTypeSet, echelonTypeWorkOrderSum);
        return echelonTypeWorkOrderSum;
    }

    private Set<Integer> echelonStrConvertToSet(String echelon) {
        Set<Integer> echelonSet = new HashSet<>();
        if (!StringUtils.isEmpty(echelon)) {
            echelonSet = Arrays.stream(echelon.split(",")).map(Integer::parseInt).collect(Collectors.toSet());
        }
        return echelonSet;
    }

}
