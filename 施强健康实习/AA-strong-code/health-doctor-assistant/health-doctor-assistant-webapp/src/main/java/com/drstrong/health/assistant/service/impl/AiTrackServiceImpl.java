package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.pro.*;
import com.drstrong.health.assistant.model.request.ai.track.AiTrackVO;
import com.drstrong.health.assistant.service.AiTrackService;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AiSceneCodeWorkOrderTypeEnum;
import com.drstrong.health.common.enums.AiSceneStatusTypeEnum;
import com.drstrong.health.common.model.trace.workOrder.BusinessEventRecordQueryRequest;
import com.drstrong.health.common.model.trace.workOrder.BusinessEventRecordVO;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.response.ai.AiSceneResponse;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AiTrackServiceImpl implements AiTrackService {

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private AIAssistantFeignPlus aiAssistantFeignPlus;

    @Resource
    private EventTraceFeignPlus eventTraceFeignPlus;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private UserFeignPlus userFeignPlus;


    @Override
    public List<AiTrackVO> list(Long workOrderId) {
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException("工单id不能为空");
        WorkOrderInfoRespDto workOrderInfoRespDto = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId);
        if (Objects.isNull(workOrderInfoRespDto)) {
            log.warn("查询不到工单, workOrderId:{}", workOrderId);
            return Lists.newArrayList();
        }

        String extraInfo = workOrderInfoRespDto.getExtraInfo();
        JSONObject jsonObject = JSON.parseObject(extraInfo);
        Long patientId = jsonObject.getObject("patientId", Long.class);
        Long doctorId = jsonObject.getObject("doctorId", Long.class);
        if (Objects.isNull(patientId) || Objects.isNull(doctorId)) {
            log.warn("工单信息异常,workOrderId:{}, ucPatientId:{}, doctorId:{}", workOrderId, patientId, doctorId);
            return Lists.newArrayList();
        }
        DoctorVO doctorVO = doctorFeignPlus.selectById(doctorId);
        if (Objects.isNull(doctorVO)){
            log.warn("查询不到医生信息, doctorId:{}", doctorId);
            return Lists.newArrayList();
        }
        Long ucDoctorId = doctorVO.getUcUserId();

        PatientVO patientVO = patientFeignPlus.selectById(patientId);
        if (Objects.isNull(patientVO)) {
            log.warn("查询不到患者信息, ucPatientId:{}", patientId);
            return Lists.newArrayList();
        }
        Long ucPatientId = patientVO.getUcUserId();

        List<Integer> aiWorkOrderBusinessList = Arrays.stream(AiSceneCodeWorkOrderTypeEnum.values()).map(AiSceneCodeWorkOrderTypeEnum::getValue).collect(Collectors.toList());
        if (!aiWorkOrderBusinessList.contains(workOrderInfoRespDto.getBusinessType())) {
            log.warn("当前工单类型不在处理范围内 workOrderInfoRespDto:{}", workOrderInfoRespDto);
            return Lists.newArrayList();
        }
        AiSceneCodeWorkOrderTypeEnum aiSceneCodeWorkOrderTypeEnum = AiSceneCodeWorkOrderTypeEnum.getBacklogTypeEnumByValue(workOrderInfoRespDto.getBusinessType());
        if (Objects.isNull(aiSceneCodeWorkOrderTypeEnum)) {
            log.warn("场景枚举查询异常workOrderInfoRespDto:{}", workOrderInfoRespDto);
            return Lists.newArrayList();
        }
        String sceneName = aiSceneCodeWorkOrderTypeEnum.getName();
        AiSceneRequest aiSceneRequest = new AiSceneRequest();
        aiSceneRequest.setSceneCode(sceneName);
        aiSceneRequest.setDoctorUserId(ucDoctorId);
        aiSceneRequest.setPatientUserId(ucPatientId);
        List<Integer> statesList = new ArrayList<>();
        statesList.add(AiSceneStatusTypeEnum.END.getType());
        aiSceneRequest.setSceneStates(statesList);
        List<AiSceneResponse> aiSceneResponses = aiAssistantFeignPlus.aiSceneList(aiSceneRequest);

        LocalDateTime createdOn = workOrderInfoRespDto.getCreatedOn();
        //找出创建时间在工单创建时间之前的第一个场景
        AiSceneResponse aiSceneResponse = aiSceneResponses.stream()
                .filter(aiScene -> aiScene.getSceneEndTime() != null)
                .filter(aiScene -> {
                    Instant sceneEndInstant = aiScene.getSceneEndTime().toInstant();
                    Instant createdOnInstant = createdOn.atZone(ZoneId.systemDefault()).toInstant();
                    return !sceneEndInstant.isAfter(createdOnInstant);
                })
                .findFirst()
                .orElse(null);

        if (Objects.isNull(aiSceneResponse)) {
            log.warn("查询不到场景, workOrderId:{}", workOrderId);
            return Lists.newArrayList();
        }
        BusinessEventRecordQueryRequest query = new BusinessEventRecordQueryRequest();
        query.setBusinessId(String.valueOf(aiSceneResponse.getId()));
        query.setEventCategory(EventCategoryEnum.AI_TRACK.getCategory());
        query.setEventType(aiSceneResponse.getSceneCode());
        List<BusinessEventRecordVO> businessEventRecordVO = eventTraceFeignPlus.getBusinessEventRecordVO(query);
        return businessEventRecordVO.stream()
                .sorted(Comparator.comparing(BusinessEventRecordVO::getCreatedAt).reversed())
                .map(vo -> {
                    AiTrackVO aiTrackVO = new AiTrackVO();
                    aiTrackVO.setTime(DateUtil.date(vo.getCreatedAt()).toString());
                    aiTrackVO.setTitle(vo.getEventReason());
                    return aiTrackVO;
                }).collect(Collectors.toList());
    }
}
