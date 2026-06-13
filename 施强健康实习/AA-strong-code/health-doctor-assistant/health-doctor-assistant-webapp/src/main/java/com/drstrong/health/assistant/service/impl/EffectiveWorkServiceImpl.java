package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.complete.CompleteJudgeEventReq;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.EffectiveWorkMapper;
import com.drstrong.health.assistant.dto.DataAnalyseSumDTO;
import com.drstrong.health.assistant.entity.EffectiveWork;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.service.IEffectiveWorkService;
import com.drstrong.health.common.enums.WorkOrderCenterEventTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance.IS_VALID_NO;
import static com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance.IS_VALID_YES;

/**
 * <p>
 * 有效工单表 服务实现类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
@Service
@Slf4j
public class EffectiveWorkServiceImpl extends ServiceImpl<EffectiveWorkMapper, EffectiveWork> implements IEffectiveWorkService {


    @Resource
    protected IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Resource
    private WorkOrderEventParent workOrderEventParent;

    @Override
    public List<EffectiveWork> getByGroupIdAndTime(String groupId, Date start, Date end) {
        List<EffectiveWork> workList = this.list(Wrappers.<EffectiveWork>lambdaQuery()
                .eq(EffectiveWork::getDoctorPatientGroupId, groupId)
                .eq(EffectiveWork::getDelFlag, Boolean.FALSE)
                .ge(EffectiveWork::getChangedAt, start)
                .le(EffectiveWork::getChangedAt, end)
        );
        return workList;
    }

    @Override
    public List<DataAnalyseSumDTO> getDataAnalyseSumDTO(LocalDateTime timeFrom, LocalDateTime timeTo) {
        return this.baseMapper.getDataAnalyseSumDTO(timeFrom,timeTo);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info,Boolean isEffective) {
        if (Boolean.FALSE.equals(isEffective)) {
            doNotValid(workCompleteMsg);
        }
        if (Boolean.TRUE.equals(isEffective)) {
            doIsValid(workCompleteMsg, info);
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doIsValid(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        // 3、插入有效工单表
        EffectiveWork effectiveWork = buildEffectiveWorkByWorkOrder(workCompleteMsg, info);
        // 防止重复插入
        EffectiveWork old = this.getOne(new LambdaQueryWrapper<EffectiveWork>()
                .eq(EffectiveWork::getWorkOrderId, effectiveWork.getWorkOrderId())
        );
        // 如果查到则不操作
        if (old != null && Objects.equals(old.getDelFlag(), Boolean.FALSE)){
            log.info("当前已经存在有效工单数据 id:{}",effectiveWork.getWorkOrderId());
            return;
        }
        if (old != null && Objects.equals(old.getDelFlag(), Boolean.TRUE)) {
            log.warn("查询已经存在工单记录 workCompleteMsg:{}", workCompleteMsg.getId());
            // 查到则逻辑删除设为FALSE
            this.update(
                    new LambdaUpdateWrapper<EffectiveWork>()
                            .set(EffectiveWork::getDelFlag, Boolean.FALSE)
                            .eq(EffectiveWork::getWorkOrderId, workCompleteMsg.getId()));
        } else {
            this.save(effectiveWork);
        }
        log.info("新增有效工单数据 effectiveWork:{}", effectiveWork);
        // 同步中台
        changeEffective(workCompleteMsg.getId(), IS_VALID_YES);
    }


    @Override
    public void doNotValid(WorkCompleteMsg workCompleteMsg) {
        // 删除有效工单表数据
        this.update(
                new LambdaUpdateWrapper<EffectiveWork>()
                        .set(EffectiveWork::getDelFlag, Boolean.TRUE)
                        .eq(EffectiveWork::getWorkOrderId, workCompleteMsg.getId())
                        .eq(EffectiveWork::getDelFlag, Boolean.FALSE)
        );
        log.info("去除有效工单数据 effectiveWork:{}", workCompleteMsg.getId());
        // 同步中台
        changeEffective(workCompleteMsg.getId(), IS_VALID_NO);
    }


    /**
     * 构建有效工单数据
     */
    private EffectiveWork buildEffectiveWorkByWorkOrder(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info) {
        // 三方群
        String doctorPatientGroupId = info.getDoctorPatientGroupId();
        // 私聊群
        String assistantPatientGroupId = info.getAssistantPatientGroupId();
        if (StringUtils.isBlank(doctorPatientGroupId) || StringUtils.isBlank(assistantPatientGroupId)) {
            PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(info.getUcPatientId(), info.getUcDoctorId());
            doctorPatientGroupId = StringUtils.isBlank(doctorPatientGroupId) ? groupInfo.getGroupId() : doctorPatientGroupId;
            assistantPatientGroupId = StringUtils.isBlank(assistantPatientGroupId) ? groupInfo.getPrivateGroupId() : assistantPatientGroupId;
        }
        return EffectiveWork.builder()
                .workOrderId(workCompleteMsg.getId())
                .ucDoctorAssistantId(workCompleteMsg.getUcCompleteDoctorAssistantId())
                .assistantName(info.getAcceptorName())
                .ucPatientId(info.getUcPatientId())
                .businessType(workCompleteMsg.getBusinessType())
                .changedAt(LocalDateTimeUtil.of(workCompleteMsg.getCompleteTime()))
                // 都是三方群ID只有导诊工单放导诊群ID
                .doctorPatientGroupId(doctorPatientGroupId == null ? "" : doctorPatientGroupId)
                .assistantPatientGroupId(assistantPatientGroupId == null ? "" : assistantPatientGroupId)
                .createdAt(LocalDateTimeUtil.of(workCompleteMsg.getCompleteTime()))
                .build();
    }

    /**
     * 调用中台接口更新
     */
    public void changeEffective(Long workOrderId, Integer isValid) {
        try {
            CompleteJudgeEventReq request = new CompleteJudgeEventReq();
            request.setRequestId(IdWorker.getId());
            request.setEventName(WorkOrderCenterEventTypeEnum.COMPLETE_JUDGE_EVENT.getValue());
            request.setRequestId(IdWorker.getId());
            request.setWorkOrderId(workOrderId);
            request.setIsValid(isValid);
            log.info("调用中台接口工单完成有效判定事件，入参为：{}", request);
            JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(request));
            log.info("调用中台接口工单完成有效判定事件，响应为：{}", jsonObject);
        }catch (Exception e){
            e.printStackTrace();
            throw new BusinessException("同步中台失败");
        }
    }

}
