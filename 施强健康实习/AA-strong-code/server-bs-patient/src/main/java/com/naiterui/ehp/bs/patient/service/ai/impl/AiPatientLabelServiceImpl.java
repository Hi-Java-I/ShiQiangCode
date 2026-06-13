package com.naiterui.ehp.bs.patient.service.ai.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.request.patient.PatientDiseaseCountRequest;
import com.drstrong.health.common.response.patient.LastPatientInfoVo;
import com.drstrong.health.common.vo.PatientDiseaseCountInfoVo;
import com.drstrong.health.common.vo.PatientLabelBaseInfoVo;
import com.drstrong.health.common.vo.cure.AppointmentCardVO;
import com.drstrong.health.common.vo.cure.CureReserveAssistantRequest;
import com.drstrong.health.common.vo.fullcourseservices.DiseaseCourseCycleResponse;
import com.naiterui.ehp.bs.patient.domain.PatientDoctorBaseInfoVo;
import com.naiterui.ehp.bs.patient.feign.CureFeignClient;
import com.naiterui.ehp.bs.patient.feign.EmrFeginClient;
import com.naiterui.ehp.bs.patient.feign.RecomFeginClient;
import com.naiterui.ehp.bs.patient.service.IFullCourseServicesService;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import com.naiterui.ehp.bs.patient.service.ai.AiPatientLabelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2025/7/8 17:18
 */
@Slf4j
@Service
public class AiPatientLabelServiceImpl implements AiPatientLabelService {
    @Resource
    IPatientService patientService;
    @Resource
    RecomFeginClient recomFeginClient;
    @Resource
    EmrFeginClient emrFeginClient;
    @Resource
    IFullCourseServicesService fullCourseServicesService;
    @Resource
    CureFeignClient cureFeignClient;

    /**
     * 根据医生id和患者id查询患者标签基础信息
     *
     * @param ucDoctorId  医生id
     * @param ucPatientId 患者id
     * @return 患者标签基础信息
     */
    @Override
    public PatientLabelBaseInfoVo queryBaseInfoById(Long ucDoctorId, Long ucPatientId) {
        log.info("根据医生id和患者id查询患者标签基础信息,参数为：ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
        // 1. 查询医患绑定信息
        PatientDoctorBaseInfoVo patientDoctorBaseInfoVo = patientService.queryBaseInfoById(ucDoctorId, ucPatientId);
        Assert.isTrue(Objects.nonNull(patientDoctorBaseInfoVo) && Objects.nonNull(patientDoctorBaseInfoVo.getBindTime()), "当前医患未绑定,不处理");
        PatientLabelBaseInfoVo patientLabelBaseInfoVo = PatientLabelBaseInfoVo.builder()
                .ucDoctorId(ucDoctorId)
                .doctorName(patientDoctorBaseInfoVo.getDoctorName())
                .doctorGender(patientDoctorBaseInfoVo.getDoctorGender())
                // 获取医生的年龄，本次只能从身份证中获取
                .doctorAge(Objects.nonNull(patientDoctorBaseInfoVo.getDoctorIdCard()) ? IdcardUtil.getAgeByIdCard(patientDoctorBaseInfoVo.getDoctorIdCard()) : null)
                .ucPatientId(ucPatientId)
                .patientName(patientDoctorBaseInfoVo.getPatientName())
                .patientGender(patientDoctorBaseInfoVo.getPatientGender())
                .patientAge(patientDoctorBaseInfoVo.getPatientAge())
                .build();
        // 2.判断患者名称是否为空
        if (StrUtil.isBlank(patientDoctorBaseInfoVo.getPatientName()) && Objects.equals(patientDoctorBaseInfoVo.getPatientStatus(), 0)) {
            // 查询最近一次处方中的患者名称
            LastPatientInfoVo lastPatientInfoVo = recomFeginClient.recommendLastPatientInfo(ucDoctorId, ucPatientId);
            log.info("患者名称为空，从处方中获取患者信息，返回值为：{}", JSONUtil.toJsonStr(lastPatientInfoVo));
            if (Objects.nonNull(lastPatientInfoVo)) {
                patientLabelBaseInfoVo.setPatientName(lastPatientInfoVo.getRecommendPatientName())
                        .setPatientAge(lastPatientInfoVo.getRecommendPatientAge())
                        .setPatientGender(lastPatientInfoVo.getRecommendPatientGender());
            }
        }
        // 3.查询线下病历中的诊断
        PatientDiseaseCountRequest patientDiseaseCountRequest = PatientDiseaseCountRequest.builder()
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .createTimeStart(DateUtil.offsetMonth(new Date(), -3))
                .build();
        PatientDiseaseCountInfoVo patientEmrDiseaseCountInfoVo = emrFeginClient.patientDiseaseCount(patientDiseaseCountRequest);
        // 4.查询患者处方中的诊断
        PatientDiseaseCountInfoVo patientDiseaseCountInfoVoResult = recomFeginClient.patientRecommendDiseaseCount(patientDiseaseCountRequest);
        // 5.合并数据
        buildPatientLabelBaseInfoVo(patientLabelBaseInfoVo, patientEmrDiseaseCountInfoVo, patientDiseaseCountInfoVoResult);
        // 6.查询复诊次数
        List<DiseaseCourseCycleResponse> diseaseCourseCycleResponseList = fullCourseServicesService.queryDiseaseCourseCycleListById(ucDoctorId, ucPatientId);
        patientLabelBaseInfoVo.setRevisitCount(diseaseCourseCycleResponseList.size());
        //医患最近一次复诊预约
        CureReserveAssistantRequest cureReserveAssistantRequest = new CureReserveAssistantRequest();
        cureReserveAssistantRequest.setUcPatientId(ucPatientId);
        cureReserveAssistantRequest.setUcDoctorId(ucDoctorId);
        AppointmentCardVO appointmentCardVO = cureFeignClient.getPatientLastAppointmentCard(cureReserveAssistantRequest).getData();
        patientLabelBaseInfoVo.setAppointmentCardVO(appointmentCardVO);
        return patientLabelBaseInfoVo;
    }

    /**
     * 合并数据
     */
    private void buildPatientLabelBaseInfoVo(PatientLabelBaseInfoVo patientLabelBaseInfoVo, PatientDiseaseCountInfoVo patientEmrDiseaseCountInfoVo, PatientDiseaseCountInfoVo patientRecommendDiseaseCountInfoVo) {
        // 1.历史诊断合并和排序
        List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> patientEmrAllDiagnosisList = CollectionUtil.defaultIfEmpty(patientEmrDiseaseCountInfoVo.getAllDiagnosisList(), CollectionUtil.newArrayList());
        List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> patientRecommendAllDiagnosisList = CollectionUtil.defaultIfEmpty(patientRecommendDiseaseCountInfoVo.getAllDiagnosisList(), CollectionUtil.newArrayList());
        patientEmrAllDiagnosisList.addAll(patientRecommendAllDiagnosisList);
        patientEmrAllDiagnosisList.sort(Comparator.comparingInt(PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo::getCount).reversed());
        // 2.指定时间内的诊断合并和排序
        List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> patientEmrRecentDiagnosisList = CollectionUtil.defaultIfEmpty(patientEmrDiseaseCountInfoVo.getRecentDiagnosisList(), CollectionUtil.newArrayList());
        List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> patientRecommendRecentDiagnosisList = CollectionUtil.defaultIfEmpty(patientRecommendDiseaseCountInfoVo.getRecentDiagnosisList(), CollectionUtil.newArrayList());
        patientEmrRecentDiagnosisList.addAll(patientRecommendRecentDiagnosisList);
        patientEmrRecentDiagnosisList = patientEmrRecentDiagnosisList.stream()
                .sorted(Comparator.comparing(PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo::getCount, Comparator.reverseOrder()))
                .limit(3)
                .collect(Collectors.toList());
        // 3.最近一次诊断（产品只需要处方的诊断）
        List<PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo> patientRecommendLastDiagnosisList = CollectionUtil.defaultIfEmpty(patientRecommendDiseaseCountInfoVo.getLastDiagnosisList(), CollectionUtil.newArrayList());
        patientRecommendLastDiagnosisList.sort(Comparator.comparingInt(PatientDiseaseCountInfoVo.PatientDiseaseBaseInfoVo::getCount).reversed());
        patientLabelBaseInfoVo.setHistoryDiagnoses(BeanUtil.copyToList(patientEmrAllDiagnosisList, PatientLabelBaseInfoVo.DiagnosisInfoVo.class));
        patientLabelBaseInfoVo.setRecentHighFreqDiagnoses(BeanUtil.copyToList(patientEmrRecentDiagnosisList, PatientLabelBaseInfoVo.DiagnosisInfoVo.class));
        patientLabelBaseInfoVo.setRecentRecommendDiagnoses(BeanUtil.copyToList(patientRecommendLastDiagnosisList, PatientLabelBaseInfoVo.DiagnosisInfoVo.class));
    }
}
