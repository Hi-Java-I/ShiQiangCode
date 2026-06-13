package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.constant.ConsultCureWriteOffConstant;
import com.drstrong.health.common.constant.EffectiveScanConstant;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.feign.pro.FinanceFeignPlus;
import com.drstrong.health.cure.feign.pro.RecommendFeignPro;
import com.drstrong.health.cure.feign.pro.UserFeignPro;
import com.drstrong.health.cure.plus.EmrFeignPlus;
import com.drstrong.health.cure.plus.UserFeignPlus;
import com.drstrong.health.cure.request.ReserveActionRecordRequest;
import com.drstrong.health.cure.response.EffectiveScanSelectRecordResponse;
import com.drstrong.health.cure.response.ReserveActionRecordResponse;
import com.drstrong.health.cure.service.ICureConsultService;
import com.drstrong.health.cure.service.IReserveActionRecordService;
import com.drstrong.health.cure.util.CureDateUtils;
import com.drstrong.health.finance.model.request.EffectiveScanQueryRequest;
import com.drstrong.health.finance.model.response.EffectiveBusinessInfoResponse;
import com.drstrong.health.finance.model.response.EffectiveScanQueryResponse;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReserveActionRecordServiceImpl implements IReserveActionRecordService {

    @Resource
    private FinanceFeignPlus financeFeignPlus;
    @Autowired
    private RecommendFeignPro recommendFeignPro;
    @Autowired
    private EmrFeignPlus emrFeignPlus;
    @Resource
    private ICureConsultService cureConsultService;
    @Resource
    private UserFeignPlus userFeignPlus;
    @Resource
    private UserFeignPro userFeignPro;

    @Override
    public EffectiveScanSelectRecordResponse getEffectiveScanSelectRecord(ReserveActionRecordRequest request) {
        EffectiveScanSelectRecordResponse response = new EffectiveScanSelectRecordResponse();
        response.setCompleteScanReserveActionRecordList(getCompleteScanRecord(request));
        response.setCompleteReserveActionRecordList(getCompleteReserveRecord(request));
        response.setEffectiveScanQueryResponseList(getEffectiveScanQueryResponseList(request));
        return response;
    }

    private List<EffectiveScanQueryResponse> getEffectiveScanQueryResponseList(ReserveActionRecordRequest request) {
        EffectiveScanQueryRequest effectiveScanQueryRequest = new EffectiveScanQueryRequest();
        BeanUtils.copyProperties(request, effectiveScanQueryRequest);
        List<EffectiveScanQueryResponse> list = financeFeignPlus.queryInvalidScanRecord(effectiveScanQueryRequest);
        if (CollUtil.isNotEmpty(list) && request.getDefaultDate() != null) {
            // Extract the elements that have the same date as the target date
            List<EffectiveScanQueryResponse> sameDayElements = list.stream()
                    .filter(response -> response.getScanTime().toLocalDate().equals(CureDateUtils.DateParseToLocalDate(request.getDefaultDate())))
                    .sorted(Comparator.comparing(EffectiveScanQueryResponse::getScanTime))
                    .collect(Collectors.toList());

            // Sort the remaining elements in descending order
            List<EffectiveScanQueryResponse> remainingElements = list.stream()
                    .filter(response -> !response.getScanTime().toLocalDate().equals(CureDateUtils.DateParseToLocalDate(request.getDefaultDate())))
                    .sorted(Comparator.comparing(EffectiveScanQueryResponse::getScanTime))
                    .collect(Collectors.toList());

            // Combine the two lists
            List<EffectiveScanQueryResponse> sortedList = new ArrayList<>(sameDayElements);
            sortedList.addAll(remainingElements);
            return sortedList;
        }
        return list;
    }

    private List<ReserveActionRecordResponse> getCompleteReserveRecord(ReserveActionRecordRequest request) {
        List<ReserveActionRecordResponse> responseList = new ArrayList<>();
        LocalDateTime toLocalDateTime = LocalDateTime.now();
        LocalDateTime fromLocalDateTime = toLocalDateTime.minusYears(1L);
        Date from = Date.from(fromLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());
        Date to = Date.from(toLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());

        List<CureConsult> cureConsultList = cureConsultService.selectListByDateAndId(request.getUcDoctorId(), request.getUcPatientId(), fromLocalDateTime, toLocalDateTime);
        cureConsultList.forEach(cureConsult -> {
            ReserveActionRecordResponse response = new ReserveActionRecordResponse();
            response.setBusinessType(EffectiveScanConstant.SELSCT_CURE_CONSULT);
            response.setBusinessId(String.valueOf(cureConsult.getId()));
            response.setActReserveTime(cureConsult.getCreatedAt());
            response.buildReserveActionRecord();
            responseList.add(response);
        });

        PatientDiseaseRequest patientDiseaseRequest = new PatientDiseaseRequest();
        patientDiseaseRequest.setUcDoctorId(request.getUcDoctorId());
        patientDiseaseRequest.setUcPatientId(request.getUcPatientId());
        patientDiseaseRequest.setCreateAtFrom(from);
        patientDiseaseRequest.setCreateAtTo(to);
        List<PatientDiseaseDTO> patientDiseaseList = emrFeignPlus.selectByPatientDiseaseRequestV2(patientDiseaseRequest);
        patientDiseaseList.forEach(patientDisease -> {
            ReserveActionRecordResponse response = new ReserveActionRecordResponse();
            response.setBusinessType(EffectiveScanConstant.SELSCT_PATIENT_DISEASE);
            response.setBusinessId(patientDisease.getId());
            response.setActReserveTime(patientDisease.getCreateAt());
            response.setAccountType(patientDisease.getUploaderType());
            response.buildReserveActionRecord();
            responseList.add(response);
        });
        responseList.sort(Comparator.comparing(ReserveActionRecordResponse::getActReserveTime).reversed());
        return responseList;
    }

    private List<ReserveActionRecordResponse> getCompleteScanRecord(ReserveActionRecordRequest request) {
        List<EffectiveBusinessInfoResponse> filterRecord = financeFeignPlus.getEffectiveBusinessInfoByUcDoctorIdAndPatientId(request.getUcDoctorId(), request.getUcPatientId());

        List<ReserveActionRecordResponse> responseList = new ArrayList<>();
        LocalDateTime toLocalDateTime = LocalDateTime.now();
        LocalDateTime fromLocalDateTime = toLocalDateTime.minusYears(1L);
        Date from = Date.from(fromLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());
        Date to = Date.from(toLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());
        List<MedicationRecommendDTO> recomList = recommendFeignPro.getRecomListByUcUserIdAndDate(request.getUcDoctorId(), request.getUcPatientId(), fromLocalDateTime, toLocalDateTime);
        if (CollUtil.isNotEmpty(recomList)) {
            recomList = recomList.stream().filter(
                    recom -> filterRecord.stream().noneMatch(response -> Objects.equals(response.getBusinessId(), String.valueOf(recom.getId()))))
                    .collect(Collectors.toList());
            recomList.forEach(recom -> {
                ReserveActionRecordResponse response = new ReserveActionRecordResponse();
                response.setBusinessType(EffectiveScanConstant.SELSCT_RECOM);
                response.setBusinessId(String.valueOf(recom.getId()));
                response.setRecomType(recom.getRecomType());
                response.setActReserveTime(recom.getCreatedAt());
                response.buildReserveActionRecord();
                responseList.add(response);
            });
        }

        PatientDiseaseRequest patientDiseaseRequest = new PatientDiseaseRequest();
        patientDiseaseRequest.setUcDoctorId(request.getUcDoctorId());
        patientDiseaseRequest.setUcPatientId(request.getUcPatientId());
        patientDiseaseRequest.setCreateAtFrom(from);
        patientDiseaseRequest.setCreateAtTo(to);
        List<PatientDiseaseDTO> patientDiseaseList = emrFeignPlus.selectByPatientDiseaseRequestV2(patientDiseaseRequest);
        if (CollUtil.isNotEmpty(patientDiseaseList)) {
            patientDiseaseList = patientDiseaseList.stream().filter(
                            patientDisease -> filterRecord.stream().noneMatch(response -> Objects.equals(response.getBusinessId(), patientDisease.getId())))
                    .collect(Collectors.toList());
            patientDiseaseList.forEach(patientDisease -> {
                ReserveActionRecordResponse response = new ReserveActionRecordResponse();
                response.setBusinessType(EffectiveScanConstant.SELSCT_PATIENT_DISEASE);
                response.setBusinessId(patientDisease.getId());
                response.setActReserveTime(patientDisease.getCreateAt());
                response.setAccountType(patientDisease.getUploaderType());
                response.buildReserveActionRecord();
                responseList.add(response);
            });
        }

        responseList.sort(Comparator.comparing(ReserveActionRecordResponse::getActReserveTime).reversed());
        return responseList;
    }

    @Override
    public EffectiveScanSelectRecordResponse getWriteOffReserveRecord(ReserveActionRecordRequest request) {
        EffectiveScanSelectRecordResponse response = new EffectiveScanSelectRecordResponse();
        response.setCompleteReserveActionRecordList(getCompleteReserveRecordV2(request));
        response.setEffectiveScanQueryResponseList(getEffectiveScanQueryResponseList(request));
        return response;
    }

    private List<ReserveActionRecordResponse> getCompleteReserveRecordV2(ReserveActionRecordRequest request) {
        PatientVO patientVO = userFeignPlus.selectByUcUserId(request.getUcPatientId());
        DoctorVO doctorVO = userFeignPro.selectByUcUserId(request.getUcDoctorId());
        List<ReserveActionRecordResponse> responseList = new ArrayList<>();
        LocalDateTime toLocalDateTime = LocalDateTime.now();
        LocalDateTime fromLocalDateTime = toLocalDateTime.minusYears(1L);
        Date from = Date.from(fromLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());
        Date to = Date.from(toLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());

        List<MedicationRecommendDTO> recomList = recommendFeignPro.getRecomListByUcUserIdAndDate(request.getUcDoctorId(), request.getUcPatientId(), fromLocalDateTime, toLocalDateTime);
        Map<Long, List<MedicationRecommendDTO>> map;
        if (CollUtil.isEmpty(recomList)) {
            map = new HashMap<>();
        } else {
            recomList = recomList.stream().filter(item -> item.getSessionId() != null).collect(Collectors.toList());
            map = recomList.stream().collect(Collectors.groupingBy(MedicationRecommendDTO::getSessionId));
        }

        PatientDiseaseRequest patientDiseaseRequest = new PatientDiseaseRequest();
        patientDiseaseRequest.setUcDoctorId(request.getUcDoctorId());
        patientDiseaseRequest.setUcPatientId(request.getUcPatientId());
        patientDiseaseRequest.setCreateAtFrom(from);
        patientDiseaseRequest.setCreateAtTo(to);
        List<PatientDiseaseDTO> patientDiseaseList = emrFeignPlus.selectByPatientDiseaseRequestV2(patientDiseaseRequest);

        List<String> businessIdList = buildBusinessIdList(recomList, patientDiseaseList);
        List<String> bindingBusinessList = financeFeignPlus.queryBusinessBinding(businessIdList);

        List<CureConsult> cureConsultList = cureConsultService.selectListByDateAndId(request.getUcDoctorId(), request.getUcPatientId(), fromLocalDateTime, toLocalDateTime);
        for (CureConsult cureConsult : cureConsultList) {
            ReserveActionRecordResponse response = new ReserveActionRecordResponse();
            response.setActReserveTime(cureConsult.getCreatedAt());
            response.setCompleteCureActionId(String.valueOf(cureConsult.getId()));
            if (map.containsKey(cureConsult.getId())) {
                response.setIsHaveRecom(YesNoEnum.YES.getValue());
                response.setScanCureActionType(EffectiveScanConstant.SELSCT_RECOM);
                String recomIdStr = String.valueOf(map.get(cureConsult.getId()).get(0).getId());
                response.setScanCureActionId(recomIdStr);
                response.setIsBindingScan(bindingBusinessList.contains(recomIdStr) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
            }
            if (Objects.equals(cureConsult.getConsultSource(), 0)) {
                response.setBusinessType(EffectiveScanConstant.SELSCT_CURE_CONSULT);
                response.setCompleteCureActionType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_CONSULT);
                if (Objects.equals(cureConsult.getCreatorType(), BusinessConstant.CreatorType.PATIENT)) {
                    response.setAccountType(AccountTypeEnum.PATIENT.getValue());
                    response.setAccountName(patientVO.getName());
                } else if (Objects.equals(cureConsult.getCreatorType(), BusinessConstant.CreatorType.DOCTOR)) {
                    response.setAccountType(AccountTypeEnum.DOCTOR.getValue());
                    response.setAccountName(doctorVO.getName());
                } else if (Objects.equals(cureConsult.getCreatorType(), BusinessConstant.CreatorType.DOCTOR_ASSISTANT)) {
                    response.setAccountType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
                    response.setAccountName("");
                }
            } else if (Objects.equals(cureConsult.getConsultSource(), 6)) {
                response.setBusinessType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_XUFANG);
                response.setAccountType(AccountTypeEnum.DOCTOR.getValue());
                response.setAccountName(doctorVO.getName());
                response.setCompleteCureActionType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_XUFANG);
            } else if (Objects.equals(cureConsult.getConsultSource(), 7)) {
                response.setBusinessType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_XUFANG);
                response.setAccountType(AccountTypeEnum.PATIENT.getValue());
                response.setAccountName(patientVO.getName());
                response.setCompleteCureActionType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_XUFANG);
            } else {
                continue;
            }
            response.buildReserveActionRecordV2();
            responseList.add(response);
        }

        if (CollUtil.isNotEmpty(patientDiseaseList)) {
            patientDiseaseList.forEach(patientDisease -> {
                ReserveActionRecordResponse response = new ReserveActionRecordResponse();
                response.setBusinessType(EffectiveScanConstant.SELSCT_PATIENT_DISEASE);
                response.setActReserveTime(patientDisease.getCreateAt());
                response.setAccountType(patientDisease.getUploaderType());
                response.setAccountName(patientDisease.getUploader());
                response.setCompleteCureActionType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_PATIENT_DISEASE);
                response.setCompleteCureActionId(patientDisease.getId());
                response.setScanCureActionType(EffectiveScanConstant.SELSCT_PATIENT_DISEASE);
                response.setScanCureActionId(patientDisease.getId());
                response.setIsBindingScan(bindingBusinessList.contains(patientDisease.getId()) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
                response.buildReserveActionRecordV2();
                responseList.add(response);
            });
        }

        if (request.getDefaultDate() == null) {
            responseList.sort(Comparator.comparing(ReserveActionRecordResponse::getActReserveTime).reversed());
            return responseList;
        }

        // Extract the elements that have the same date as the target date
        List<ReserveActionRecordResponse> sameDayElements = responseList.stream()
                .filter(response -> CureDateUtils.isSameDay(response.getActReserveTime(), request.getDefaultDate()))
                .sorted(Comparator.comparing(ReserveActionRecordResponse::getActReserveTime))
                .collect(Collectors.toList());

        // Sort the remaining elements in descending order
        List<ReserveActionRecordResponse> remainingElements = responseList.stream()
                .filter(response -> !CureDateUtils.isSameDay(response.getActReserveTime(), request.getDefaultDate()))
                .sorted(Comparator.comparing(ReserveActionRecordResponse::getActReserveTime).reversed())
                .collect(Collectors.toList());

        // Combine the two lists
        List<ReserveActionRecordResponse> sortedList = new ArrayList<>(sameDayElements);
        sortedList.addAll(remainingElements);

        return sortedList;
    }

    private List<String> buildBusinessIdList(List<MedicationRecommendDTO> recomList, List<PatientDiseaseDTO> patientDiseaseList) {
        List<String> businessIdList = new ArrayList<>();
        if (CollUtil.isNotEmpty(recomList)) {
            List<String> recomIdListStr = recomList.stream().map(recom -> {
                return recom.getId().toString();
            }).collect(Collectors.toList());
            businessIdList.addAll(recomIdListStr);
        }
        if (CollUtil.isNotEmpty(patientDiseaseList)) {
            List<String> patientDiseaseIdListStr = patientDiseaseList.stream().map(PatientDiseaseDTO::getId).collect(Collectors.toList());
            businessIdList.addAll(patientDiseaseIdListStr);
        }
        return businessIdList;
    }

}
