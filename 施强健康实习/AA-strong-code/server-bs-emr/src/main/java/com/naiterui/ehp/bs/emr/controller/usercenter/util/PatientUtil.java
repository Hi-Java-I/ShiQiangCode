package com.naiterui.ehp.bs.emr.controller.usercenter.util;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.naiterui.ehp.bp.constants.AgencyEnum;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.emr.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.emr.mapper.ActivityTemplateMapper;
import com.naiterui.ehp.bs.emr.vo.healtharchives.dto.BusinessIdDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author Mars
 * @description 患者用户工具类
 * @createDate 2021/9/9 19:24
 */
@Component
@Slf4j
public class PatientUtil {

    private static UcUserFacade ucUserFacade;

    private static ActivityTemplateMapper activityTemplateMapper;


    @Autowired
    public PatientUtil(UcUserFacade ucUserFacade, ActivityTemplateMapper activityTemplateMapper) {
        PatientUtil.ucUserFacade = ucUserFacade;
        PatientUtil.activityTemplateMapper = activityTemplateMapper;
    }

    /**
     * @description: 通过患者信息列表获取对应的机构id
     * @param: patientList 患者信息列表
     * @author: Mars
     * @date: 2021/9/9 19:24
     */
    public static Integer getPatientAgencyId(List<SimplePatientVO> patientList) {
        Integer agencyId = AgencyEnum.TONGLU.getCode();
        List<Integer> agencyIdList = patientList.stream().map(SimplePatientVO::getAgencyId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (agencyIdList.size() == 1) {
            agencyId = agencyIdList.get(0);
        }
        return agencyId;
    }

    /**
     * @description: 从患者信息列表中获取最近的一条患者信息（优先找桐庐）
     * @param: patientList 患者信息列表
     * @author: Mars
     * @date: 2021/9/9 19:59
     */
    public static SimplePatientVO getLatestPatient(List<SimplePatientVO> patientList) {
        if (CollectionUtils.isEmpty(patientList)) {
            return null;
        }
        return patientList.stream().filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId())).findFirst()
                .orElse(patientList.get(0));
    }


    public static SimplePatientVO getLatestPatient(Long ucUserId) {
        if (Objects.isNull(ucUserId)) {
            return null;
        }
        if (ucUserFacade == null) {
            log.error("注入ucUserFacade失败！");
            return null;
        }

        try {
            List<SimplePatientVO> simplePatientVOS = ucUserFacade.ucId2Patient(ucUserId).getData();
            return getLatestPatient(simplePatientVOS);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("PatientUtil getLatestPatient出现异常, msg={}", e.getMessage());
        }

        return null;
    }


    public static BusinessIdDTO getBusinessId(Long ucDoctorId, Long ucPatientId) {
        log.info("getBusinessId ,ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
        // 获取医生旧id
        Result<BusinessUserIdVO> doctorIdResult = ucUserFacade.ucId2businessId(UcUserIdDTO.builder().ucDoctorId(ucDoctorId).build());
        Long doctorId = Optional.ofNullable(doctorIdResult).map(Result::getData).map(BusinessUserIdVO::getDoctorId).orElse(null);

        // 优先根据医患关系获取患者的旧id，不默认取桐庐的患者
        Result<Long> patientIdResult = ucUserFacade.getPatientIdByUcDoctorAndPatientId(ucPatientId, ucDoctorId);
        Long patientId = Optional.ofNullable(patientIdResult).map(Result::getData).orElse(null);

        log.info("getOfflineCaseInitInfo 旧id, doctorId:{},patientId:{}", doctorId, patientId);
        return BusinessIdDTO.builder().doctorId(doctorId).patientId(patientId).build();
    }


    /**
     * 校验活动状态
     */
    public static void checkActivityStatus(Long activityId) {
        if (Objects.nonNull(activityId) && activityId > 0L) {
            LambdaQueryWrapper<ActivityTemplate> wrapper = Wrappers.<ActivityTemplate>lambdaQuery()
                    .eq(ActivityTemplate::getId, activityId)
                    .eq(ActivityTemplate::getTemplateStatus, YesNoEnum.NO.getValue())
                    .eq(ActivityTemplate::getDeleteFlag, YesNoEnum.NO.getValue())
                    .le(ActivityTemplate::getBeginTime, new Date())
                    .ge(ActivityTemplate::getEndTime, new Date());
            ActivityTemplate activityTemplate = activityTemplateMapper.selectOne(wrapper);
            AssertUtils.notNull(activityTemplate, BusinessExceptionEnum.CASE_PARAM_OFFLINE_ACTIVITY_OVER.getValue());
        }
    }


}
