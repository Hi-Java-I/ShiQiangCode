package com.drstrong.health.cure.plus;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.enums.SubTaskBusinessTypeEnum;
import com.drstrong.health.assistant.model.dto.SaveMedicalGuideRecordDTO;
import com.drstrong.health.assistant.model.request.SendSmsRequest;
import com.drstrong.health.assistant.model.request.subTask.CompleteSubTaskRequest;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.assistant.model.response.SmsResultVO;
import com.drstrong.health.assistant.model.response.subTask.AdSubTaskRecordResponse;
import com.drstrong.health.assistant.remote.api.fullcourseservices.FullCourseServicesRemoteApi;
import com.drstrong.health.assistant.remote.api.sms.SmsInfoRemoteInnerApi;
import com.drstrong.health.assistant.remote.api.subTask.SubTaskRemoteApi;
import com.drstrong.health.assistant.remote.api.work.InvalidWorkOrderRemoteApi;
import com.drstrong.health.assistant.remote.api.work.MedicalGuideRecordRemoteApi;
import com.drstrong.health.assistant.remote.api.work.WorkOrderCenterRemoteApi;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.workOrder.business.invalid.BizInvalidCommonMqMsg;
import com.drstrong.health.common.request.QueryDoctorBacklogReq;
import com.drstrong.health.common.vo.fullcourseservices.DiseaseCourseCycleResponse;
import com.drstrong.health.cure.feign.DoctorAssistantFeign;
import com.drstrong.health.cure.feign.IDoctorAssistantFeign;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/11 20:48
 */
@Component
@Slf4j
public class DoctorAssistantFeignPlus {
    @Resource
    private IDoctorAssistantFeign doctorAssistantFeign;
    @Resource
    private SubTaskRemoteApi subTaskRemoteApi;

    @Resource
    private InvalidWorkOrderRemoteApi invalidWorkOrderRemoteApi;

    @Resource
    private MedicalGuideRecordRemoteApi medicalGuideRecordRemoteApi;

    @Resource
    FullCourseServicesRemoteApi fullCourseServicesRemoteApi;

    @Resource
    private SmsInfoRemoteInnerApi smsInfoRemoteInnerApi;

    public void batchCompleteSubTask(List<CompleteSubTaskRequest> completeSubTaskListRequest) {
        try {
            Result<Void> result = subTaskRemoteApi.batchCompleteSubTask(completeSubTaskListRequest);
            if (result.isSuccess()) {
                log.info("远程调用DoctorAssistant服务 完成待办成功：{}", completeSubTaskListRequest);
            }
        } catch (Exception e) {
            log.error("远程调用DoctorAssistant服务 完成待办失败,completeSubTaskListRequest:{}, e:{}", completeSubTaskListRequest, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<AdSubTaskRecordResponse> getTaskIdByBusinessId(String businessId, boolean isParent) {
        try {
            Result<List<AdSubTaskRecordResponse>> result = subTaskRemoteApi.getTaskIdByBusinessId(businessId, isParent, SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getCode());
            if (result.isSuccess()) {
                log.info("远程调用DoctorAssistant服务 getTaskIdByBusinessId成功：{}", result);
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用DoctorAssistant服务 getTaskIdByBusinessId失败,businessId:{}, e:{}", businessId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);

        }
        return new ArrayList<>();
    }

    public void commonInvalidWorkOrderV2(BizInvalidCommonMqMsg bizInvalidCommonMqMsg) {
        try {
            CommonResponse<Void> result = invalidWorkOrderRemoteApi.commonInvalidWorkOrderV2(bizInvalidCommonMqMsg);
            if (result.isSuccess()) {
                log.info("远程调用DoctorAssistant服务 commonInvalidWorkOrderV2：{}", result);
            }
        } catch (Exception e) {
            log.error("远程调用DoctorAssistant服务 commonInvalidWorkOrderV2,bizInvalidCommonMqMsg:{}, e:{}", bizInvalidCommonMqMsg, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);

        }
    }

    /**
     * 查询医患当前有效的全病程周期
     *
     * @author liuqiuyi
     * @date 2024/11/30 11:52
     */
    public DiseaseCourseCycleResponse queryEffectiveCycle(Long ucDoctorId, Long ucPatientId) {
        try {
            log.info("查询医患有效全病程周期的参数为：{},{}", ucDoctorId, ucPatientId);
            Result<DiseaseCourseCycleResponse> diseaseCourseCycleResponseResult = fullCourseServicesRemoteApi.queryEffectiveCycle(ucDoctorId, ucPatientId);
            if (Objects.isNull(diseaseCourseCycleResponseResult) || !diseaseCourseCycleResponseResult.isSuccess()) {
                log.error("查询医患有效全病程周期返回失败，result:{}", JSONUtil.toJsonStr(diseaseCourseCycleResponseResult));
                return null;
            }
            return diseaseCourseCycleResponseResult.getData();
        } catch (Exception e) {
            log.error("远程调用DoctorAssistant服务queryEffectiveCycle接口失败", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void saveMedicalGuideRecord(SaveMedicalGuideRecordDTO saveMedicalGuideRecordDTO) {
        try {
            Result<Void> result = medicalGuideRecordRemoteApi.insert(saveMedicalGuideRecordDTO);
            if (result.isSuccess()) {
                log.info("远程调用DoctorAssistant服务 saveMedicalGuideRecord:{}", result);
            }
        } catch (Exception e) {
            log.error("远程调用DoctorAssistant服务 saveMedicalGuideRecord,saveMedicalGuideRecordDTO:{},e:{}", saveMedicalGuideRecordDTO, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public SmsResultVO sendSms(SendSmsRequest request) {
        try {
            Result<SmsResultVO> result = smsInfoRemoteInnerApi.sendSms(request);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                log.error("[DoctorAssistant服务调用异常:smsInfoRemoteInnerApi.sendSms] request :{},result:{}", JSONObject.toJSONString(request), JSONObject.toJSONString(result));
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[DoctorAssistant服务调用异常:smsInfoRemoteInnerApi.sendSms]", e);
            throw new BusinessException(e.getMessage());
        }
    }
    public List<AdSubTaskRecordResponse> getAdSubTaskRecordsByReserveIds(List<Long> reserveIds) {
        if (reserveIds == null || reserveIds.isEmpty()) {
            return Collections.emptyList();
        }

        try {
            Result<List<AdSubTaskRecordResponse>> result = subTaskRemoteApi.getAdSubTaskRecordsByReserveIds(reserveIds);
            if (result != null && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[DoctorAssistant服务调用异常:subTaskRemoteApi.getAdSubTaskRecordsByReserveIds]", e);
        }
        return Collections.emptyList();
    }
    public List<WorkOrderInfoRespDto> getAdSubTaskRecordsByWorkIds(List<Long> reserveIds) {
        if (reserveIds == null || reserveIds.isEmpty()) {
            return Collections.emptyList();
        }

        try {
            Result<List<WorkOrderInfoRespDto>> result = subTaskRemoteApi.getAdSubTaskRecordsByWorkIds(reserveIds);
            if (result != null && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[DoctorAssistant服务调用异常:subTaskRemoteApi.getAdSubTaskRecordsByWorkIds]", e);
        }
        return Collections.emptyList();
    }

    public List<WorkOrderInfoRespDto> queryWorkOrderByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }
        try {
            List<WorkOrderInfoRespDto> result = doctorAssistantFeign.queryWorkOrderByIds(ids);
            return CollUtil.isEmpty(result) ? new ArrayList<>() : result;
        } catch (Exception e) {
            log.error("[DoctorAssistant服务调用异常:workOrderCenterRemoteApi.queryWorkOrderList]", e);
        }
        return new ArrayList<>();
    }

    public List<WorkOrderInfoRespDto> queryWorkOrderByDoctorAndPatient(QueryWorkOrderReq request) {
        log.info("queryWorkOrderByDoctorAndPatient request:{}", request);
        try {
            cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> result = doctorAssistantFeign.queryWorkOrderByDoctorAndPatient(request);
            if (result != null && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[DoctorAssistant服务调用异常:workOrderCenterRemoteApi.queryWorkOrderByDoctorAndPatient]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new ArrayList<>();
    }

    public PageResult<BacklogVO> pageQueryDoctorBacklogInfo(QueryDoctorBacklogReq queryDoctorBacklogReq) {
        log.info("远程查询医助服务医生待办列表,queryDoctorBacklogReq:{}", JSON.toJSONString(queryDoctorBacklogReq));
        Result<PageResult<BacklogVO>> result = null;
        try {
            result = doctorAssistantFeign.pageQueryDoctorBacklogInfo(queryDoctorBacklogReq);
            if (Objects.isNull(result) || !result.isSuccess() || CollectionUtil.isEmpty(result.getData().getList())) {
                return new PageResult<>(Lists.newArrayList(), 0, queryDoctorBacklogReq.getPageSize(), queryDoctorBacklogReq.getPageNo());
            }
            return result.getData();
        } catch (Exception e) {
            log.error("[DOCTOR_ASSISTANT服务调用异常:workOrderCenterRemoteApi-pageQueryDoctorBacklogInfo] result :{}", JSONUtil.toJsonStr(result), e);
        }
        return new PageResult<>(Lists.newArrayList(), 0, queryDoctorBacklogReq.getPageSize(), queryDoctorBacklogReq.getPageNo());
    }

    public PageResult<BacklogVO> pageQueryDoctorBacklogInfoV2(QueryDoctorBacklogReq queryDoctorBacklogReq) {
        log.info("远程查询医助服务医生待办列表V2,queryDoctorBacklogReq:{}", JSON.toJSONString(queryDoctorBacklogReq));
        Result<PageResult<BacklogVO>> result = null;
        try {
            result = doctorAssistantFeign.pageQueryDoctorBacklogInfoV2(queryDoctorBacklogReq);
            if (Objects.isNull(result) || !result.isSuccess() || CollectionUtil.isEmpty(result.getData().getList())) {
                return new PageResult<>(Lists.newArrayList(), 0, queryDoctorBacklogReq.getPageSize(), queryDoctorBacklogReq.getPageNo());
            }
            return result.getData();
        } catch (Exception e) {
            log.error("[DOCTOR_ASSISTANT服务调用异常:workOrderCenterRemoteApi-pageQueryDoctorBacklogInfo] result :{}", JSONUtil.toJsonStr(result), e);
        }
        return new PageResult<>(Lists.newArrayList(), 0, queryDoctorBacklogReq.getPageSize(), queryDoctorBacklogReq.getPageNo());
    }

    /**
     * 医生待办列表(不分页)
     *
     * @param queryDoctorBacklogReq
     * @return
     */
    public List<BacklogVO> doctorBacklogList(QueryDoctorBacklogReq queryDoctorBacklogReq) {
        log.info("远程查询医助服务医生待办列表,queryDoctorBacklogReq:{}", JSON.toJSONString(queryDoctorBacklogReq));
        Result<List<BacklogVO>> result = null;
        try {
            result = doctorAssistantFeign.doctorBacklogList(queryDoctorBacklogReq);
            if (Objects.isNull(result) || !result.isSuccess() || CollectionUtil.isEmpty(result.getData())) {
                return Lists.newArrayList();
            }
            return result.getData();
        } catch (Exception e) {
            log.error("[DOCTOR_ASSISTANT服务调用异常:workOrderCenterRemoteApi-doctorBacklogList] result :{}", JSONUtil.toJsonStr(result), e);
        }
        return Lists.newArrayList();
    }
}
