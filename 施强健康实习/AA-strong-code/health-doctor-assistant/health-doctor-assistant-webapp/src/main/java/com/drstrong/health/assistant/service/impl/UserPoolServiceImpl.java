package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.assistant.feign.ICmsFeignClient;
import com.drstrong.health.assistant.feign.PatientFeign;
import com.drstrong.health.assistant.model.dto.LatestPrescriptionDoctorDTO;
import com.drstrong.health.assistant.model.request.pool.DoctorPoolRequest;
import com.drstrong.health.assistant.model.request.pool.PatientPoolRequest;
import com.drstrong.health.assistant.model.response.pool.DoctorPoolResponse;
import com.drstrong.health.assistant.model.response.pool.PatientPoolResponse;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.remote.UserRemotePlus;
import com.drstrong.health.assistant.service.IUserPoolService;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.api.RemarkInfoFacade;
import com.drstrong.health.user.vo.UserVO;
import com.drstrong.health.user.vo.doctor.DoctorCityVO;
import com.drstrong.health.user.vo.doctor.DoctorDepartmentVO;
import com.drstrong.health.user.vo.remark.DoctorRemarkVO;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolParam;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolVO;
import com.naiterui.ehp.bp.domain.pool.PatientPoolParam;
import com.naiterui.ehp.bp.domain.pool.PatientPoolVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/8/15
 */
@Service
@Slf4j
public class UserPoolServiceImpl implements IUserPoolService {

    @Resource
    private UserRemotePlus userRemotePlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private ICmsFeignClient cmsFeignClient;

    @Resource
    private RemarkInfoFacade remarkInfoFacade;

    @Resource
    private PatientFeign patientFeign;

    @Value("${doctor_assistant.evaluation.switch}")
    private Boolean evaluationSwitch;

    @Override
    public PageResult<DoctorPoolResponse> getDoctorPoolList(DoctorPoolRequest doctorPoolRequest) {
        PageResult<DoctorPoolResponse> result = new PageResult<DoctorPoolResponse>();
        DoctorPoolParam doctorPoolParam = BeanUtil.toBean(doctorPoolRequest, DoctorPoolParam.class);
        if (doctorPoolRequest.getDoctorId() != null) {
            doctorPoolParam.setDoctorId(Collections.singletonList(doctorPoolRequest.getDoctorId()));
        }
        if (doctorPoolRequest.getDeptId() != null) {
            Set<Long> departmentIdSet = cmsFeignClient.handleDepartmentId(doctorPoolRequest.getDeptId());
            doctorPoolParam.setDeptIds(departmentIdSet);
        }
        if (doctorPoolRequest.getCityId() != null) {
            Set<Long> queryCityIdSet = cmsFeignClient.handleCityId(doctorPoolRequest.getCityId());
            doctorPoolParam.setCityIds(queryCityIdSet);
        }
        if (ObjectUtil.isNotNull(doctorPoolRequest.getCareerType())) {
            doctorPoolParam.setCareerType(doctorPoolRequest.getCareerType());
        }
        PageResult<DoctorPoolVO> doctorPoolList = userRemotePlus.getDoctorPoolList(doctorPoolParam);
        BeanUtil.copyProperties(doctorPoolList, result);
        if (doctorPoolList != null) {
            if (doctorPoolList.getList() != null) {
                List<Long> ucDoctorIds = doctorPoolList.getList().stream().distinct().map(DoctorPoolVO::getUcDoctorId).collect(Collectors.toList());
                // 获取有备注的ids - 调远程接口
                List<DoctorRemarkVO> remarkVOList = remarkInfoFacade.getDoctorRemarkInfoList(ucDoctorIds).getData();
                result.setList(doctorPoolList.getList().stream().map(o-> {
                    DoctorPoolResponse doctorPoolResponse = BeanUtil.toBean(o, DoctorPoolResponse.class);
                    doctorPoolResponse.setEvaluationSwitch(evaluationSwitch);
                    remarkVOList.forEach(remarkVO -> {
                        if (doctorPoolResponse.getUcDoctorId().equals(remarkVO.getBeRemarkUcUserId())) {
                            doctorPoolResponse.setRemarkSwitch(true);
                            doctorPoolResponse.setDoctorRemarkVO(remarkVO);
                        }
                    });
                    return doctorPoolResponse;
                }).collect(Collectors.toList()));
            }
        }
        return result;
    }

    @Override
    public PageResult<PatientPoolResponse> getPatientPoolList(PatientPoolRequest patientPoolRequest) {
        PageResult<PatientPoolResponse> result = new PageResult<PatientPoolResponse>();
        PatientPoolParam patientPoolParam = BeanUtil.toBean(patientPoolRequest, PatientPoolParam.class);
        if (patientPoolRequest.getUcPatientId() != null) {
            patientPoolParam.setUcPatientId(Collections.singletonList(patientPoolRequest.getUcPatientId()));
        }
        PageResult<PatientPoolVO> patientPoolList = userRemotePlus.getPatientPoolList(patientPoolParam);
        BeanUtil.copyProperties(patientPoolList, result);
        result.setList(patientPoolList.getList().stream().map(o->BeanUtil.toBean(o, PatientPoolResponse.class)).collect(Collectors.toList()));
        // 临时版本，需要优化
        result.getList().forEach(i->{
            if (i.getBoundDoctorNum() == 1){
                LatestPrescriptionDoctorDTO latestDoctor = patientFeign.getLatestDoctor(i.getUcPatientId());
                i.setUcDoctorId(latestDoctor != null ? latestDoctor.getUcDoctorId() : null);
            }
        });
        return result;
    }

    @Override
    public PageResult<PatientPoolResponse> getPatientPoolInfoList(PatientPoolRequest patientPoolRequest) {
        Ensure.that(patientPoolRequest.getUcPatientId()).isNotNull().orThrowBusinessException("患者ID不能为空");
        PageResult<PatientPoolResponse> result = new PageResult<PatientPoolResponse>();
        PatientPoolParam patientPoolParam = BeanUtil.toBean(patientPoolRequest, PatientPoolParam.class);
        patientPoolParam.setUcPatientId(Collections.singletonList(patientPoolRequest.getUcPatientId()));
        if (patientPoolRequest.getDoctorId() != null) {
            patientPoolParam.setDoctorId(Collections.singletonList(patientPoolRequest.getDoctorId()));
        }

        PageResult<PatientPoolVO> patientPoolList = userRemotePlus.getPatientPoolInfoList(patientPoolParam);
        BeanUtil.copyProperties(patientPoolList, result);
        result.setList(patientPoolList.getList().stream().map(o-> {
            PatientPoolResponse patientPoolResponse = BeanUtil.toBean(o, PatientPoolResponse.class);
            PatientGroupChatIdDTO patientGroupChatId = imRemotePlus.getPatientGroupChatId(patientPoolResponse.getUcPatientId(), patientPoolResponse.getUcDoctorId());
            patientPoolResponse.setDoctorPatientGroupId(patientGroupChatId.getGroupId());
            patientPoolResponse.setAssistantPatientGroupId(patientGroupChatId.getPrivateGroupId());
            patientPoolResponse.setGuideConsultGroupId(patientGroupChatId.getGuideConsultGroupId());
            return patientPoolResponse;
        }).collect(Collectors.toList()));
        return result;
    }

    @Override
    public List<DoctorCityVO> getCityList() {
        return userRemotePlus.getCityList();
    }

    @Override
    public List<DoctorDepartmentVO> getDepartmentList() {
        return userRemotePlus.getDepartmentList();
    }

    @Override
    public UserVO getUserByIdAndType(Long id, Integer accountType) {
        return userRemotePlus.getUserByIdAndType(id,accountType);
    }
}
