package com.naiterui.ehp.bs.doctor.fegin.plus;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.ActivityProjectScaleRecordFacade;
import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordPushRequest;
import com.drstrong.health.user.dto.request.activity.ActivityRecordPageRequest;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 活动量表记录 feign plus
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 09:45 2025/3/14
 * @description ：活动量表记录 feign plus
 */
@Slf4j
@Component
public class ActivityProjectScaleRecordFeignPlus {

    @Resource
    private ActivityProjectScaleRecordFacade activityProjectScaleRecordFacade;

    public ActivityRecordResponse push(ActivityProjectScaleRecordPushRequest pushRequest) {
        try {
            Result<ActivityRecordResponse> result = activityProjectScaleRecordFacade.push(pushRequest);
            if (!result.isSuccess()) {
                log.error("活动量表推送失败, request:{}, result:{}", pushRequest, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("活动量表推送成功, request:{}, result:{}", pushRequest, result);
            return result.getData();
        }catch (Exception e) {
            e.printStackTrace();
            log.error("活动量表推送失败, request:{}, error:{}", pushRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public ActivityRecordResponse getRecordById(Long id) {
        try {
            Result<ActivityRecordResponse> result = activityProjectScaleRecordFacade.getRecordById(id);
            if (!result.isSuccess()) {
                log.error("活动量表查询失败, request:{}, result:{}", id, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("活动量表查询成功, request:{}, result:{}", id, result);
            return result.getData();
        }catch (Exception e) {
            e.printStackTrace();
            log.error("活动量表查询失败, request:{}, error:{}", id, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<ActivityRecordResponse> getRecordByIds(List<Long> ids) {
        try {
            if (CollectionUtil.isEmpty(ids)) {
                return Collections.emptyList();
            }
            Result<List<ActivityRecordResponse>> result = activityProjectScaleRecordFacade.getRecordByIds(ids);
            if (!result.isSuccess()) {
                log.error("活动量表批量查询失败, request:{}, result:{}", ids, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("活动量表批量查询成功, request:{}, result:{}", ids, result);
            return result.getData();
        }catch (Exception e) {
            log.error("活动量表批量查询失败, request:{}, error:{}", ids, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public ActivityRecordResponse getLastRecord(Long patientId, Long doctorId, Long scaleId) {
        try {
            Result<ActivityRecordResponse> result = activityProjectScaleRecordFacade.getLastRecord(patientId, doctorId, scaleId);
            if (!result.isSuccess()) {
                log.error("活动量表最后推送记录查询失败, patient:{}, doctorId:{}, scaleId:{}, result:{}", patientId, doctorId, scaleId, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("活动量表最后推送记录查询成功, patient:{}, doctorId:{}, scaleId:{}, result:{}", patientId, doctorId, scaleId, result);
            return result.getData();
        }catch (Exception e) {
            log.error("活动量表最后推送记录查询失败, patient:{}, doctorId:{}, scaleId:{}, error:{}", patientId, doctorId, scaleId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PageResult<ActivityRecordResponse> getActivityRecordPage(ActivityRecordPageRequest pageRequest) {
        try {
            Result<PageResult<ActivityRecordResponse>> result = activityProjectScaleRecordFacade.getActivityRecordPage(pageRequest);
            if (!result.isSuccess()) {
                log.error("活动量表记录分页查询失败, request:{}, result:{}", pageRequest, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("活动量表记录分页查询成功, request:{}, result:{}", pageRequest, result);
            return result.getData();
        }catch (Exception e) {
            log.error("活动量表记录分页查询失败, request:{}, error:{}", pageRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }

    }
}
