package com.drstrong.health.assistant.feign.pro;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.PatientFeign;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.SendWorkOrderRequest;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.dto.request.BindDoctorRequest;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/7 13:53
 */
@Component
@Slf4j
public class PatientFeignPlus {
    @Resource
    private PatientFeign patientFeign;

    @Resource
    private PatientFacade patientFacade;

    @Value("${bd.reserve.worker.order.partition:50}")
    public int bdReserveWorkerOrderPartition;

    public List<FullCourseRecordResponse> getFullCourseServicesByFlag(Integer courseServicesFlag) {
        try {
            Result<List<FullCourseRecordResponse>> result = patientFeign.getFullCourseServicesByFlag(courseServicesFlag);
            if (result != null && result.isSuccess()) {
                return CollUtil.isNotEmpty(result.getData()) ? result.getData() : Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("获取全病程服务信息错误", e);
        }
        return Lists.newArrayList();
    }

    public List<FullCourseRecordResponse> getAllList() {
        try {
            Result<List<FullCourseRecordResponse>> result = patientFeign.getAllList();
            if (result != null && result.isSuccess()) {
                return CollUtil.isNotEmpty(result.getData()) ? result.getData() : Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("获取全病程服务信息错误", e);
        }
        return Lists.newArrayList();
    }

    public FullCourseRecordResponse selectByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId) {
        try {
            ResponseVO<FullCourseRecordResponse> fullCourseRecordResponseResult = patientFeign.selectByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
            if (null != fullCourseRecordResponseResult && CollUtil.isNotEmpty(fullCourseRecordResponseResult.getData())) {
                return fullCourseRecordResponseResult.getData().get(0);
            }
        } catch (Exception e) {
            log.error("根据医生id和患者id获取全病程服务信息错误", e);
        }
        return null;
    }

    public void sendGzhMsgNew(TemplateMessageVO messageVO) {
        log.info("推送公众号消息param:{}", JSONUtil.toJsonStr(messageVO));
        try {
            patientFeign.sendGzhMsgNew(messageVO);
        } catch (Exception e) {
            log.error("推送发送公众号消息", e);
        }
    }

    public List<PatientVO> selectByUcUserIdsPost(List<Long> ucUserIdList) {
        try {
            Result<List<PatientVO>> result = patientFacade.selectByUcUserIdsPost(ucUserIdList);
            if (result != null && result.isSuccess()) {
                return CollUtil.isNotEmpty(result.getData()) ? result.getData() : Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("获取患者信息错误", e);
        }
        return Lists.newArrayList();
    }

    public List<PatientVO> selectByUnionIds(List<String> unionIdList) {
        try {
            Result<List<PatientVO>> result = patientFacade.selectByUnionIds(unionIdList);
            if (result != null && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("获取患者信息错误", e);
        }
        return Lists.newArrayList();
    }

    public PatientVO selectByUcUserId(Long ucPatientId) {
        try {
            Result<PatientVO> result = patientFacade.selectByUcUserId(ucPatientId);
            if (result != null && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("获取患者信息错误", e);
        }
        return null;
    }

    public List<PatientVO> selectByUcUserIds(List<Long> ucUserIdList) {
        try {
            Result<List<PatientVO>> result = patientFacade.selectByUcUserIds(ucUserIdList);
            if (result != null && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("获取患者信息错误", e);
        }
        return null;
    }

    public List<PatientVO> selectPatientUnBindingDoctorByDate(LocalDateTime createTime) {
        try {
            Result<List<PatientVO>> result = patientFacade.selectPatientUnBindingDoctorByDate(createTime);
            log.info("user服务调用selectPatientUnBindingDoctorByDate获取查询患者注册未绑定医生返回结果：{}", result);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("需求跟踪查询患者未绑定医生信息错误", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return Lists.newArrayList();
    }

    public List<CureConsultPatientDateVO> selectConsultUnRecommend(LocalDateTime createTime) {
        try {
            Result<List<CureConsultPatientDateVO>> result = patientFacade.selectConsultUnRecommend(createTime);
            log.info("USER服务调用selectConsultUnRecommend获取查询患者问诊未开方返回结果：{}", result);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("需求跟踪查询患者问诊后未开具处方信息错误", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return Lists.newArrayList();
    }

    public String bindDoctorWithSource(BindDoctorRequest bindDoctorRequest) {
        try {
            Result<String> result = patientFeign.bindDoctorWithSource(bindDoctorRequest);
            log.info("patient服务调用bindDoctorWithSource建立医患绑定关系：result：{}，request:{}", result, JSONObject.toJSONString(bindDoctorRequest));
            if (result.isSuccess() && StringUtils.isNotBlank(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("patient服务调用bindDoctorWithSource建立医患绑定关系", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public Map<String, Boolean> canSendSupplementMedicalRecordWorkOrderOrNotPartition(List<SendWorkOrderRequest> sendWorkOrderRequestList) {
        List<List<SendWorkOrderRequest>> partition = ListUtil.partition(sendWorkOrderRequestList, bdReserveWorkerOrderPartition);
        Map<String, Boolean> result = Maps.newHashMap();
        partition.forEach(brick -> {
            Map<String, Boolean> stringBooleanMap = canSendSupplementMedicalRecordWorkOrderOrNot(brick);
            if (MapUtil.isNotEmpty(stringBooleanMap)) {
                result.putAll(stringBooleanMap);
            }
        });
        return result;
    }



    public Map<String, Boolean> canSendSupplementMedicalRecordWorkOrderOrNot(List<SendWorkOrderRequest> sendWorkOrderRequestList) {
        if (CollUtil.isEmpty(sendWorkOrderRequestList)) {
            return Maps.newHashMap();
        }

        try {
            Result<Map<String, Boolean>> result = patientFeign.canSendSupplementMedicalRecordWorkOrderOrNot(sendWorkOrderRequestList);
            log.info("patient服务调用canSendSupplementMedicalRecordWorkOrderOrNot");
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("patient服务调用canSendSupplementMedicalRecordWorkOrderOrNot", e);
        }
        return Maps.newHashMap();
    }


    public PatientProfileCommonVO getBusinessPatientProfileInfo(PatientProfileBusinessDTO dto) {
        try {
            log.info("patient服务调用getBusinessPatientProfileInfo dto={}", dto);
            if (dto == null || dto.getUcPatientId() == null || dto.getUcDoctorId() == null) {
                return new PatientProfileCommonVO();
            }
            Result<PatientProfileCommonVO> businessPatientProfileInfo = patientFeign.getBusinessPatientProfileInfo(dto);
            log.info("patient服务调用getBusinessPatientProfileInfo result={}", businessPatientProfileInfo);
            if (businessPatientProfileInfo == null || !businessPatientProfileInfo.isSuccess()) {
                return new PatientProfileCommonVO();
            }
            return businessPatientProfileInfo.getData() == null ? new PatientProfileCommonVO() : businessPatientProfileInfo.getData();
        } catch (Exception e) {
            log.error("patient服务调用getBusinessPatientProfileInfo",e);
        }
        return new PatientProfileCommonVO();
    }



    public PatientVO selectById(Long patientId) {
        if (patientId == null) {
            return null;
        }
        try {

            Result<PatientVO> patientVOResult = patientFacade.selectById(patientId);
            if (patientVOResult.isSuccess()) {
                return patientVOResult.getData();
            }
        } catch (Exception e) {
            log.error("patient服务调用selectById", e);
        }
        return null;
    }
}
