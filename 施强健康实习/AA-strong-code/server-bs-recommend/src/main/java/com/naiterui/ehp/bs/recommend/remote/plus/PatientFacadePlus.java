package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.common.vo.fullcourseservices.JoinCourseServicesRequest;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.dto.request.BindDoctorRequest;
import com.drstrong.health.user.dto.request.patient.ImproveInformationRequest;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientBatchQueryRequest;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupSimpleVO;
import com.drstrong.health.user.vo.patient.PatientIdCardVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.remote.IPatientFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IPatientNewFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cglib.core.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
@Slf4j
public class PatientFacadePlus {
    @Resource
    private PatientFacade patientFacade;

    @Resource
    private IPatientFeignClient patientFeign;

    @Resource
    private IPatientNewFeignClient patientNewFeignClient;

    public FullCourseRecordResponse selectByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId) {
        try {
            return patientFeign.selectByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
        } catch (Exception e) {
            log.error("根据医生id和患者id获取全病程服务信息错误", e);
        }
        return null;
    }

    public List<PatientVO> selectByPatientIds(List<Long> patientIds) {
        if (CollectionUtil.isEmpty(patientIds)) {
            return Lists.newArrayList();
        }
        List<PatientVO> patientList = Collections.emptyList();
        try {
            log.info("selectByPatientIds param:{}", patientIds);
            Result<List<PatientVO>> result = patientFacade.selectByPatientIds(patientIds);
            log.info("selectByPatientIds result:{}", result);
            patientList = result.getData();
        } catch (Exception e) {
            log.error("获取患者信息失败:", e);
        }
        return patientList;
    }

    public void initCourseServices(Long ucDoctorId, Long ucPatientId) {
        JoinCourseServicesRequest joinCourseServicesRequest = new JoinCourseServicesRequest();

        joinCourseServicesRequest.setUcDoctorId(ucDoctorId);
        joinCourseServicesRequest.setUcPatientId(ucPatientId);
        try {
            patientFeign.initCourseServices(joinCourseServicesRequest);
        } catch (Exception e) {
            log.error("初始化全病程标记失败", e);
        }
    }


    public List<Long> selectUcIdsByPatientIds(List<Long> patientIds) {
        return selectByPatientIds(patientIds).stream().map(PatientVO::getUcUserId).filter(Objects::nonNull).collect(Collectors.toList());
    }

    /**
     *  根据患者ucId查患者信息
     * @param ucUserIdList
     * @return
     */
    public List<PatientVO> selectByUcUserIds(List<Long> ucUserIdList) {
        try {
            Result<List<PatientVO>> result = patientFacade.selectByUcUserIds(ucUserIdList);
            log.info("invoke UserFeignPlus.selectByUcUserIds()入参：{}， result;{}", JSON.toJSONString(ucUserIdList), JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return Lists.newArrayList();
        } catch (Exception e) {
            log.error("[user服务调用异常:selectByUcUserIds]", e);
            throw new BusinessException("查询患者信息异常");
        }
    }

    public PatientVO selectByUcUserId(Long ucUserId) {
        try {
            Result<PatientVO> result = patientFacade.selectByUcUserId(ucUserId);
            log.info("invoke UserFeignPlus.selectByUcUserId()入参：{}， result;{}", ucUserId, JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("[user服务调用异常:selectByUcUserIds]", e);
            throw new BusinessException("查询患者信息异常");
        }
    }

    public String bindDoctorWithSource(BindDoctorRequest request) {
        log.info("医患绑定参数,param:{}", JSONUtil.toJsonStr(request));
        if (ObjectUtil.isNull(request)) {
            return StrUtil.EMPTY;
        }
        try {
            Result<String> result = patientNewFeignClient.bindDoctorWithSource(request);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("医患绑定失败", e);
        }
        return StrUtil.EMPTY;
    }

    public PatientVO selectPatientInfoByPhone(String phone) {
        log.info("通过手机号查询患者信息,param:{}", phone);
        if (StrUtil.isEmpty(phone)) {
            return null;
        }
        try {
            Result<PatientVO> result = patientFacade.selectPatientInfoByPhone(phone);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("通过手机号查询患者信息失败", e);
        }
        return null;
    }

    public String getMobile() {
        try {
            Result<String> result = patientNewFeignClient.getMobile();
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("获取客服手机号码失败", e);
        }
        return StrUtil.EMPTY;
    }

    public void improveInformationNoBirthday(ImproveInformationRequest improveInformationRequest) {
        try {
            log.info("患者完善信息（无生日）入参：{}", JSON.toJSONString(improveInformationRequest));
            Result<Void> result = patientFacade.improveInformationNoBirthday(improveInformationRequest);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("患者完善信息（无生日）失败，{}", JSON.toJSONString(improveInformationRequest));
                throw new BusinessException("患者完善信息失败");
            }
        } catch (Exception e) {
            log.error("患者完善信息（无生日）错误", e);
        }
    }

    public PatientIdCardVO selectByUcUserIdUnEncrypt(Long ucUserId) {
        try {
            Result<PatientIdCardVO> result = patientFacade.selectByUcUserIdUnEncrypt(ucUserId);
            log.info("invoke UserFeignPlus.selectByUcUserId()入参：{}， result;{}", ucUserId, JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("[user服务调用异常:selectByUcUserIds]", e);
            throw new BusinessException("查询患者信息异常");
        }
    }

    public PatientVO selectById(Long patientId) {
        log.info("根据患者ID查询患者信息 patientId:{}", patientId);
        if (ObjectUtil.isNull(patientId)) {
            return null;
        }
        try {
            Result<PatientVO> result = patientFacade.selectById(patientId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("根据患者ID查询患者信息失败", e);
        }
        return null;
    }

    public List<PatientBacklogVO> queryPatientBacklogList(QueryPatientBacklogReq queryPatientBacklogReq) {
        try {
            log.info("查询患者待办列表入参：{}", JSON.toJSONString(queryPatientBacklogReq));
            Result<List<PatientBacklogVO>> result = patientNewFeignClient.queryPatientBacklogList(queryPatientBacklogReq);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("查询患者待办列表失败，{}", JSON.toJSONString(queryPatientBacklogReq));
                throw new BusinessException("查询患者待办列表失败");
            }
            return result.getData();
        } catch (Exception e) {
            log.error("查询患者待办列表错误", e);
        }
        return Lists.newArrayList();
    }
}
