package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.letao.work.order.model.dto.ToBePayDealDto;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.enums.BizCodeEnum;
import com.drstrong.health.assistant.feign.IRecomRemoteFeignClient;
import com.drstrong.health.assistant.feign.pro.ImFeignPro;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.service.ForWorkOrderCenterService;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.vo.im.WorkOrderGroupVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class ForWorkOrderCenterServiceImpl implements ForWorkOrderCenterService {

    @Resource
    private WorkOrderEventParent workOrderEventParent;
    @Resource
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private IRecomRemoteFeignClient recomRemoteFeignClient;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Override
    public List<ToBePayDealDto> getToBePayDealDtos(List<ToBePayDealDto> toBePayDealDtos) {
        if (CollectionUtils.isEmpty(toBePayDealDtos)) {
            return Collections.emptyList();
        }
        LocalDateTime localDateTime = LocalDateTime.now().minusHours(5);
        ZoneOffset zoneOffset = ZoneOffset.ofHours(8); // 设置时区
        OffsetDateTime offsetDateTime = OffsetDateTime.of(localDateTime, zoneOffset);
        Date timeFrom = Date.from(offsetDateTime.toInstant());
        Date timeTo = new Date();
        List<String> serialNumberList = toBePayDealDtos.stream().map(ToBePayDealDto::getSerialNumber).collect(Collectors.toList());
        Map<String, MedicationRecomBO> medicationRecomBOMap = getRecomMap(serialNumberList);
        for (ToBePayDealDto dto : toBePayDealDtos) {
            MedicationRecomBO medicationRecomBO = medicationRecomBOMap.get(dto.getSerialNumber());
            if (medicationRecomBO != null && Arrays.asList(1, 2, 3).contains(medicationRecomBO.getStatus())) {
                dto.setIsDeal(1);
                log.info("处方已经购买 medicationRecomBO:{} ToBePayDealDto:{}", medicationRecomBO, dto);
                continue;
            }
            Boolean isChat = getToBePayBdChatAfter5H(dto, null, timeFrom, timeTo);
            if (isChat) {
                log.info("BD已经聊天 medicationRecomBO:{} ToBePayDealDto:{}", medicationRecomBO, dto);
                dto.setIsDeal(1);
                continue;
            }
            TcccTimeRequest request = TcccTimeRequest.builder()
                    .ucUserFirst(dto.getUcDoctorId())
                    .ucUserSecond(dto.getUcPatientId())
                    .timeFrom(LocalDateTimeUtil.of(timeFrom))
                    .timeTo(LocalDateTimeUtil.of(timeTo))
                    .chatTime(0L)
                    .build();
            boolean isTccc = CollectionUtils.isNotEmpty(workOrderEventParent.findListByUcCallerIdAndUcCalleeId(request));
            if (isTccc) {
                log.info("BD已经虚拟电话 medicationRecomBO:{} ToBePayDealDto:{}", medicationRecomBO, dto);
                dto.setIsDeal(1);
                continue;
            }
            dto.setIsDeal(0);
        }
        return toBePayDealDtos;
    }

    @Override
    public WorkOrderGroupVO queryWorkOrderGroupIds(Long workOrderId) {
        WorkOrderGroupVO workOrderGroupVO = new WorkOrderGroupVO();
        WorkOrderInfoRespDto workOrderInfoRespDto = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId);
        if (Objects.isNull(workOrderInfoRespDto)) {
            log.error("根据工单ID查询各个群组ID queryWorkOrderGroupIds error, workOrderId:{}", workOrderId);
        }
        String extraInfo = workOrderInfoRespDto.getExtraInfo();
        Ensure.that(extraInfo).isNotNullOrEmpty().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        HealthExtraInfo healthExtraInfo = JSON.parseObject(extraInfo, HealthExtraInfo.class);
        if (Objects.isNull(healthExtraInfo)) {
            return workOrderGroupVO;
        }
        workOrderGroupVO.setDoctorPatientGroupId(healthExtraInfo.getDoctorPatientGroupId());
        workOrderGroupVO.setAssistantPatientGroupId(healthExtraInfo.getAssistantPatientGroupId());
        //医生私聊群
        if (Objects.nonNull(healthExtraInfo.getAssistantDoctorGroupId())) {
            workOrderGroupVO.setAssistantDoctorGroupId(healthExtraInfo.getAssistantDoctorGroupId());
        } else if (ObjectUtil.isNotNull(healthExtraInfo.getUcDoctorId())) {
            String doctorDaGroupId = imRemotePlus.getDoctorDaGroupId(healthExtraInfo.getUcDoctorId());
            workOrderGroupVO.setAssistantDoctorGroupId(doctorDaGroupId);
        }
        return workOrderGroupVO;
    }

    public Boolean getToBePayBdChatAfter5H(ToBePayDealDto dto, List<Integer> mesTypeList, Date timeFrom, Date timeTo) {
        BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByUcId(dto.getUcDoctorId());
        if (bsUserInfoVO == null) {
            log.error("getToBePayBdChatAfter5H error 获取bd信息失败 ToBePayDealDto:{}", dto);
            return Boolean.FALSE;
        }
        Long bdUcUserId = bsUserInfoVO.getUcUserId();
        PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(dto.getUcPatientId(), dto.getUcDoctorId());
        List<String> groupList = Stream.of(groupInfo.getGroupId(), groupInfo.getPrivateGroupId(), groupInfo.getGuideConsultGroupId()).filter(Objects::nonNull).collect(Collectors.toList());
        log.info("获取用户聊天记录 开始时间:{} 结束时间:{} bdUcUserId:{} groupList:{} mesTypeList:{}", timeFrom, timeTo, bdUcUserId, groupList, mesTypeList);
        CommonResponse<Boolean> commonResponse = imChatRecordApi.whetherUsersChatInGroups(groupList, bdUcUserId, AccountTypeEnum.ASSISTANT.getValue(), timeFrom.getTime(), timeTo.getTime(), mesTypeList);
        log.info("获取用户聊天记录 resp:{}", commonResponse);
        return commonResponse.getData();
    }

    private Map<String, MedicationRecomBO> getRecomMap(List<String> serialNumberList) {
        if (CollectionUtils.isEmpty(serialNumberList)) {
            return new HashMap<>();
        }
        ResponseVO<MedicationRecomBO> recomListR = recomRemoteFeignClient.getRecomVOBySerialNumberList(serialNumberList);
        List<MedicationRecomBO> recomList = recomListR.getCode() == 0 ? recomListR.getData() : Collections.emptyList();
        return Optional.ofNullable(recomList).orElse(Collections.emptyList()).stream().collect(Collectors.toMap(MedicationRecomBO::getSerialNumber, bo -> bo));
    }

}
