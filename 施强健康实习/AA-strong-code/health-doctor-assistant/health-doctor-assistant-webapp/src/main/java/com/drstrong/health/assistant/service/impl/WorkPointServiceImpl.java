package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.WorkPointMapper;
import com.drstrong.health.assistant.dto.DataAnalyseSumDTO;
import com.drstrong.health.assistant.entity.EffectiveWork;
import com.drstrong.health.assistant.entity.WorkPoint;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.service.IEffectiveWorkService;
import com.drstrong.health.assistant.service.IWorkPointService;
import com.drstrong.health.common.mq.WorkCompleteMsg;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance.IS_VALID_NO;
import static com.drstrong.health.assistant.performance.workorder.BaseAbsWorkOrderPerformance.IS_VALID_YES;

/**
 * <p>
 * 工单积分表 服务实现类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
@Service
public class WorkPointServiceImpl extends ServiceImpl<WorkPointMapper, WorkPoint> implements IWorkPointService {

    @Resource
    private IEffectiveWorkService effectiveWorkService;

    @Override
    public List<DataAnalyseSumDTO> getDataAnalyseSumDTO(LocalDateTime timeFrom, LocalDateTime timeTo) {
        return baseMapper.getDataAnalyseSumDTO(timeFrom,timeTo);
    }


    @Transactional(rollbackFor = Exception.class)
    public void updatePointsWithUpdateEffectiveWork(WorkCompleteMsg workCompleteMsg, HealthExtraInfo info, Boolean isEffective, Integer points) {
        // 先删除原有的
        this.update(new LambdaUpdateWrapper<WorkPoint>()
                .set(WorkPoint::getDelFlag, Boolean.TRUE)
                .eq(WorkPoint::getWorkOrderId, workCompleteMsg.getId())
                .eq(WorkPoint::getDelFlag, Boolean.FALSE)
        );
        if (Objects.equals(points, 0)) {
            effectiveWorkService.updateEffectiveWork(workCompleteMsg,info,isEffective);
        }
        if (points != null && points > 0) {
            effectiveWorkService.doIsValid(workCompleteMsg, info);
            WorkPoint workPoint = WorkPoint.builder()
                    .ucDoctorAssistantId(workCompleteMsg.getUcCompleteDoctorAssistantId())
                    .workOrderId(workCompleteMsg.getId())
                    .pointsNum(points)
                    .businessType(workCompleteMsg.getBusinessType())
                    .changedAt(LocalDateTimeUtil.of(workCompleteMsg.getCompleteTime()))
                    .build();
            this.save(workPoint);
        }
    }

}
