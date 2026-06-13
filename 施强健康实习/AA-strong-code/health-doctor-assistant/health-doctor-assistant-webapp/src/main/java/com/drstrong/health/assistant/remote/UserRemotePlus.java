package com.drstrong.health.assistant.remote;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.assistant.feign.IDoctorFeignClient;
import com.drstrong.health.assistant.feign.PatientFeign;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.ActivityProjectPatientFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import com.drstrong.health.user.vo.UserVO;
import com.drstrong.health.user.vo.doctor.DoctorCityVO;
import com.drstrong.health.user.vo.doctor.DoctorDepartmentVO;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolParam;
import com.naiterui.ehp.bp.domain.pool.DoctorPoolVO;
import com.naiterui.ehp.bp.domain.pool.PatientPoolParam;
import com.naiterui.ehp.bp.domain.pool.PatientPoolVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/8/15
 */
@Slf4j
@Component
public class UserRemotePlus {

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private PatientFeign patientFeign;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private ActivityProjectPatientFacade activityProjectPatientFacade;

    public PageResult<DoctorPoolVO> getDoctorPoolList(DoctorPoolParam doctorPoolParam) {
        try {
            Result<PageResult<DoctorPoolVO>> result = doctorFeignClient.getDoctorPoolList(doctorPoolParam);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取医生池失败");
                }
                return result.getData();
            } else {
                log.error("[医生服务调用异常:doctorFacade-getDoctorPoolList] doctorPoolParam:{} , result:{}", doctorPoolParam, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[医生服务调用异常:doctorFacade-getDoctorPoolList]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public PageResult<PatientPoolVO> getPatientPoolList(PatientPoolParam patientPoolParam) {
        try {
            Result<PageResult<PatientPoolVO>> result = patientFeign.getPatientPoolList(patientPoolParam);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取患者池失败");
                }
                return result.getData();
            } else {
                log.error("[患者服务调用异常:doctorFacade-getPatientPoolList] patientPoolParam:{} , result:{}", patientPoolParam, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[患者服务调用异常:doctorFacade-getPatientPoolList]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public PageResult<PatientPoolVO> getPatientPoolInfoList(PatientPoolParam patientPoolParam) {
        try {
            Result<PageResult<PatientPoolVO>> result = patientFeign.getPatientPoolInfoList(patientPoolParam);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取患者池详情失败");
                }
                return result.getData();
            } else {
                log.error("[患者服务调用异常:doctorFacade-getPatientPoolInfoList] patientPoolParam:{} , result:{}", patientPoolParam, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[患者服务调用异常:doctorFacade-getPatientPoolInfoList]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public List<DoctorCityVO> getCityList() {
        try {
            Result<List<DoctorCityVO>> result = doctorFacade.getCityList();
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取城市列表失败");
                }
                return result.getData();
            } else {
                log.error("[用户服务调用异常:doctorFacade-getCityList] result:{}", result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:doctorFacade-getCityList]", e);
            throw new BusinessException(e.getMessage());
        }
    }


    public List<DoctorDepartmentVO> getDepartmentList() {
        try {
            Result<List<DoctorDepartmentVO>> result = doctorFacade.getDepartmentList();
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取科室列表失败");
                }
                return result.getData();
            } else {
                log.error("[用户服务调用异常:doctorFacade-getDepartmentList] result:{}", result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:doctorFacade-getDepartmentList]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public UserVO getUserByIdAndType(Long id, Integer accountType) {
        try {
            Result<UserVO> result = ucUserFacade.getUserByIdAndType(id, accountType);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取用户信息失败");
                }
                return result.getData();
            } else {
                log.error("[用户服务调用异常:ucUserFacade-getUserByIdAndType] result:{}", result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:ucUserFacade-getUserByIdAndType]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public DoctorSimpleUserInfoResponse selectDoctorSimpleUserInfoByUcUserId(Long ucDoctorId) {
        try {
            Result<DoctorSimpleUserInfoResponse> result = doctorFacade.selectDoctorSimpleUserInfoByUcUserId(ucDoctorId);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取医生用户信息失败");
                }
                return result.getData();
            } else {
                log.error("[用户服务调用异常:ucUserFacade-selectDoctorSimpleUserInfoByUcUserId] result:{}", result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:ucUserFacade-selectDoctorSimpleUserInfoByUcUserId]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public SimpleUcUserVO getUcUserInfoById(Long id) {
        try {
            Result<SimpleUcUserVO> result = ucUserFacade.getUcUserInfoById(id);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取用户信息失败");
                }
                return result.getData();
            } else {
                log.error("[用户服务调用异常:ucUserFacade-getUcUserInfoById] result:{}", result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:ucUserFacade-getUcUserInfoById]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    /**
     * 获取医患加入项目标签信息
     *
     * @param ucIdList
     * @return
     */
    public Map<Long, Map<Long, UserJoinProjectInfoVO>> getDoctorPatientProjectLabelInfo(Map<Long, List<Long>> ucIdList) {
        try {
            Result<Map<Long, Map<Long, UserJoinProjectInfoVO>>> response = activityProjectPatientFacade.getDoctorPatientProjectLabelInfo(ucIdList);
            if (response.isSuccess() && ObjectUtil.isNotNull(response.getData())) {
                return response.getData();
            } else {
                log.error("[USER服务调用异常:activityProjectPatientFacade-getDoctorPatientProjectLabelInfo] response:{}", JSONUtil.toJsonStr(response));
            }
        } catch (Exception e) {
            log.error("[USER服务调用异常:activityProjectPatientFacade-getDoctorPatientProjectLabelInfo] request:{}", ucIdList, e);
        }
        return Maps.newHashMap();
    }
}
