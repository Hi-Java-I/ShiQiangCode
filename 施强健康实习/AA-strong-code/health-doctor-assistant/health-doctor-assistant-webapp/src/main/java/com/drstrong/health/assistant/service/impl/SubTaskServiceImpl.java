package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.enums.SubTaskBusinessTypeEnum;
import com.drstrong.health.assistant.enums.SubTaskStatusEnum;
import com.drstrong.health.assistant.enums.SubTaskTipEnum;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.SubTaskRecordVO;
import com.drstrong.health.assistant.model.request.subTask.CompleteSubTaskRequest;
import com.drstrong.health.assistant.model.request.subTask.SubTaskUpdateRequest;
import com.drstrong.health.assistant.model.response.subTask.AdSubTaskRecordResponse;
import com.drstrong.health.assistant.model.response.subTask.ReserveSubTaskQueryListResponse;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskQueryListResponse;
import com.drstrong.health.assistant.service.IAdSubTaskRecordService;
import com.drstrong.health.assistant.service.ISubTaskService;
import com.drstrong.health.assistant.strategy.subTask.SubTaskFactory;
import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/7/2
 */
@Service
@Slf4j
public class SubTaskServiceImpl implements ISubTaskService {

    @Resource
    private SubTaskFactory subTaskFactory;

    @Resource
    private IAdSubTaskRecordService adSubTaskRecordService;
    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Override
    public ReserveSubTaskQueryListResponse reserveSubTaskQueryList(Long workOrderId, String subTaskBusinessType) {
        return subTaskFactory.getSubTaskStrategy(subTaskBusinessType).reserveSubTaskQueryList(workOrderId);
    }

    @Override
    public void handleSubTask(SubTaskUpdateRequest subTaskUpdateRequest) {
        subTaskFactory.getSubTaskStrategy(subTaskUpdateRequest.getSubTaskBusinessType()).handleSubTask(subTaskUpdateRequest);
    }

    @Override
    public void batchCompleteSubTask(List<CompleteSubTaskRequest> completeSubTaskListRequest) {
        subTaskFactory.getSubTaskStrategy(completeSubTaskListRequest.get(0).getSubTaskBusinessType()).batchCompleteSubTask(completeSubTaskListRequest);
    }

    @Override
    public List<AdSubTaskRecordResponse> getTaskIdByBusinessId(String businessId, boolean isParent, String subTaskBusinessType) {
        return subTaskFactory.getSubTaskStrategy(subTaskBusinessType).getTaskIdByBusinessId(businessId, isParent, subTaskBusinessType);
    }

    @Override
    public void updateStatusSubTaskByWorkOrderId(Long workOrderId, Integer taskStatus, String subTaskBusinessType) {
        subTaskFactory.getSubTaskStrategy(subTaskBusinessType).updateStatusSubTaskByWorkOrderId(workOrderId, taskStatus, subTaskBusinessType);
    }

    @Override
    public List<WorkOrderSubTaskQueryListResponse> workOrderSubTaskQueryList(Long workOrderId, String subTaskBusinessType) {
        return subTaskFactory.getSubTaskStrategy(subTaskBusinessType).workOrderSubTaskQueryList(workOrderId);
    }

    @Override
    public List<SubTaskRecordVO> getSubTaskRecordVOList(Long workOrderId) {
        return subTaskFactory.getSubTaskStrategy(SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getCode()).getSubTaskRecordVOList(workOrderId);
    }

    @Override
    public void dealSubTaskData(String subTaskBusinessType) {
        subTaskFactory.getSubTaskStrategy(subTaskBusinessType).dealSubTaskData();
    }

    @Override
    public String querySubTaskStatusById(Long taskId) {
        AdSubTaskRecord adSubTaskRecord = adSubTaskRecordService.getBaseMapper().selectById(taskId);
        if (Objects.isNull(adSubTaskRecord)) {
            log.error("子待办记录不存在");
            throw new BusinessException("子待办记录不存在");
        }
        log.info("获取记录信息-adSubTaskRecord：{}", JSON.toJSONString(adSubTaskRecord));
        if (SubTaskStatusEnum.FINISHED_STR.getCode().equals(adSubTaskRecord.getTaskStatus()) || SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(adSubTaskRecord.getTaskStatus())) {
            log.error("子待办记录状态已变更");
            return SubTaskTipEnum.getDesc(adSubTaskRecord.getTaskStatus());
        }
        return null;
    }

    @Override
    public void updateSubTaskStatusByWorkOrderId(Long workOrderId, Integer taskStatus, String subTaskBusinessType) {
        subTaskFactory.getSubTaskStrategy(subTaskBusinessType).updateSubTaskStatusByWorkOrderId(workOrderId, taskStatus, subTaskBusinessType);
    }

    @Override
    public Integer getFollowUpAppointmentConfirm(List<Long> confirmIds) {
        if (confirmIds.isEmpty()) {
            return 0;
        }
        LambdaQueryWrapper<AdSubTaskRecord> wrapper = new LambdaQueryWrapper<AdSubTaskRecord>()
                .and(w -> w.likeRight(AdSubTaskRecord::getConditionStatus, "1-")
                        .or()
                        .likeRight(AdSubTaskRecord::getConditionStatus, "0-0-0-1"))
                .and(a -> {
                    for (Long confirmId : confirmIds) {
                        a.or().apply("FIND_IN_SET({0}, business_id)", confirmId);
                    }
                })
                .groupBy(AdSubTaskRecord::getBusinessId);
        Integer count = adSubTaskRecordService.getBaseMapper().selectCount(wrapper);
        return Objects.isNull(count) ? 0 : count;
    }

    @Override
    public List<AdSubTaskRecordResponse> getFollowUpAppointmentConfirmedPatients(List<Long> confirmIds) {
        if (confirmIds.isEmpty()) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<AdSubTaskRecord> wrapper = new LambdaQueryWrapper<AdSubTaskRecord>()
                .and(w -> w.likeRight(AdSubTaskRecord::getConditionStatus, "1-")
                        .or()
                        .likeRight(AdSubTaskRecord::getConditionStatus, "0-0-0-1"))
                .and(a -> {
                    for (Long confirmId : confirmIds) {
                        a.or().apply("FIND_IN_SET({0}, business_id)", confirmId);
                    }
                })
                .groupBy(AdSubTaskRecord::getBusinessId);
        List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.getBaseMapper().selectList(wrapper);
        return BeanUtil.copyToList(adSubTaskRecords, AdSubTaskRecordResponse.class);
    }

    @Override
    public Map<Long, Integer> batchFollowUpAppointmentConfirm(Map<Long, List<Long>> doctorIdToAppointmentIdsMap) {
        HashMap<Long, Integer> doctorIdToConfirmCntMap = new HashMap<>();
        doctorIdToAppointmentIdsMap.forEach((key, confirmIds) -> {
            if (CollUtil.isEmpty(confirmIds)) {
                return;
            }
            doctorIdToConfirmCntMap.put(key, getFollowUpAppointmentConfirm(confirmIds));
        });
        return doctorIdToConfirmCntMap;
    }

    @Override
    public List<AdSubTaskRecordResponse> queryAdSubTaskRecordList(Long workOrderId) {
        List<AdSubTaskRecord> adSubTaskRecordList = adSubTaskRecordService.queryAdSubTaskRecordList(workOrderId);
        return BeanUtil.copyToList(adSubTaskRecordList, AdSubTaskRecordResponse.class);
    }

    @Override
    public Map<Long, Long> batchQueryWorkOrderIdBySubTaskIds(List<Long> subTaskIds) {
        return adSubTaskRecordService.batchQueryWorkOrderIdBySubTaskIds(subTaskIds);
    }
    @Override
    public List<AdSubTaskRecordResponse> getAdSubTaskRecordsByReserveIds(List<Long> reserveIds) {
        List<AdSubTaskRecord> adSubTaskRecordList=adSubTaskRecordService.selectAdSubTaskRecordsByReserveIds(reserveIds);
        return BeanUtil.copyToList(adSubTaskRecordList, AdSubTaskRecordResponse.class);
    }

    @Override
    public List<WorkOrderInfoRespDto> getAdSubTaskRecordsByWorkIds(List<Long> reserveIds) {
        List<Long> workIds=adSubTaskRecordService.selectWorkOrderIdsByReserveIds(reserveIds);
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrderByIds(workIds);
        return workOrderInfoRespDtos;
    }
}
