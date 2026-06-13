package com.drstrong.health.user.remote;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.drstrong.health.common.dto.cooperationhospital.CooperationHospitalInfoDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.SendAppNoticeReq;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.dto.response.NameAndUcIdListResponse;
import com.drstrong.health.user.feign.IDoctorFeignClient;
import com.drstrong.health.user.feign.IPatientFeignClient;
import com.drstrong.health.user.vo.ProjectInfoVO;
import com.drstrong.health.user.vo.ResponseVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctor.PartDoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author xck
 * @data 2025/03/16 20:27
 */
@Component
@Slf4j
public class DoctorRemotePlus {

    @Resource
    private DoctorFacade doctorFacade;
    @Resource
    private IDoctorFeignClient doctorFeignClient;

    public List<DoctorTeamDetailResponse> listTeamInfos(List<Long> teamIds){
        List<DoctorTeamDetailResponse> responses = new ArrayList<>();
        if (CollectionUtils.isEmpty(teamIds)) {
            return responses;
        }
        Result<List<DoctorTeamDetailResponse>> result = doctorFeignClient.listTeamInfos(teamIds);
        if (result != null && result.isSuccess()) {
            responses = result.getData();
        }
        return responses;
    }

    public List<Long> selectUcUserIdByLikeName(String name, Long ucAssistantId) {
        try {
            Result<List<PartDoctorVO>> doctorList = doctorFacade.selectByDoctorName(name, ucAssistantId);
            log.info("根据名称查询医生doctorList：{}，name：{}", doctorList, name);
            if (doctorList.isSuccess() && CollectionUtils.isNotEmpty(doctorList.getData())) {
                return doctorList.getData().stream().map(PartDoctorVO::getUcUserId).distinct().collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("根据名称获取医生信息错误", e);
        }
        return new ArrayList<>();
    }

    public List<DoctorVO> selectDoctorInfoByUcDoctorIds(List<Long> ucDoctorIds){
        List<DoctorVO> doctorVOS = new ArrayList<>();
        Result<List<DoctorVO>> result = doctorFacade.selectByUcUserIdsPost(ucDoctorIds);
        if (result != null && result.isSuccess()) {
            doctorVOS = result.getData();
        }
        return doctorVOS;
    }

    public DoctorVO getDoctorInfoById(Long doctorId) {
        try {
            log.info("getDoctorInfoById request:{}", JSONObject.toJSONString(doctorId));
            Result<DoctorVO> result = doctorFacade.selectById(doctorId);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[user服务调用异常:selectById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void saveProjectNotice(@RequestBody SendAppNoticeReq sendAppNoticeReq) {
        log.info("添加医生进项目 saveProjectNotice:{}",sendAppNoticeReq);
        Result<Void> result = doctorFeignClient.saveProjectNotice(sendAppNoticeReq);
        if (null == result || !result.isSuccess()) {
            log.error("添加医生进项目失败，Param：{}， result:{}", sendAppNoticeReq, result);
        }
    }

    public List<DoctorVO> selectByDoctorNameAndUcIdList(NameAndUcIdListResponse response) {
        try {
            Result<List<DoctorVO>> doctorList = doctorFacade.selectByDoctorNameAndUcIdList(response);
            log.info("根据名称查询医生doctorList：{}，name：{} size:{}", doctorList, response.getName(),response.getUcIdList().size());
            if (doctorList.isSuccess() && CollectionUtils.isNotEmpty(doctorList.getData())) {
                return doctorList.getData();
            }
        } catch (Exception e) {
            log.error("根据名称获取医生信息错误", e);
        }
        return new ArrayList<>();
    }

    /**
     * 根据医院id获取合作医院信息
     * @param hospitalId  合作医院ID
     * @return  合作医院信息
     */
    public CooperationHospitalInfoDTO getCooperationHospitalByHospitalId(Long hospitalId) {
        try {
            Result<CooperationHospitalInfoDTO> result = doctorFeignClient.getCooperationHospitalByHospitalId(hospitalId);
            log.info("[Cure服务调用:getCooperationHospitalByHospitalId] 入参  ucPatientId:{}, 返参：{}", hospitalId, JSON.toJSONString(result));
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[Cure服务调用异常:getCooperationHospitalByHospitalId]入参:{}", hospitalId, e);
        }
        return null;
    }

    /**
     * 根据合作医院ID和部门id获取合作部门信息
     * @param hospitalId  合作医院ID
     * @param departmentId  合作部门id
     * @return  医院部门信息
     */
    public CooperationHospitalInfoDTO getCooperationDepartmentByHospitalIdAndDepartId(Long hospitalId, Long departmentId) {
        try {
            Result<CooperationHospitalInfoDTO> result = doctorFeignClient.getCooperationDepartmentByHospitalIdAndDepartId(hospitalId, departmentId);
            log.info("[Cure服务调用:getCooperationDepartmentByHospitalIdAndDepartId] 入参  ucPatientId:{},departmentId:{}, 返参：{}", hospitalId, departmentId, JSON.toJSONString(result));
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[Cure服务调用异常:getCooperationDepartmentByHospitalIdAndDepartId]入参hospitalId:{},departmentId:{}", hospitalId, departmentId, e);
        }
        return null;
    }

    public List<ProjectInfoVO> getProjectInfo() {
        try {
            Result<List<ProjectInfoVO>> result = doctorFeignClient.getProjectInfo(UserUtil.getUserId(), UserUtil.getRole());
            log.info("查询活动信息，userId：{} role:{}", UserUtil.getUserId(), UserUtil.getRole());
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("根据名称获取医生信息错误", e);
        }
        return new ArrayList<>();
    }

    public List<Integer> findAllSurveyDepartmentIds() {
        try {
            Result<List<Integer>> result = doctorFeignClient.findAllSurveyDepartmentIds();
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("查询所有的量表关联的科室ID报错，e:", e);
        }
        return Lists.newArrayList();
    }
}
