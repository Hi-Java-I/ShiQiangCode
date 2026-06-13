package com.naiterui.ehp.bs.patient.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.cooperation.CooperationHospitalDoctorInfoResponse;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.response.doctor.DoctorTeamMemberResponse;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.naiterui.ehp.bs.patient.feign.DoctorFeignClient;
import com.naiterui.ehp.bs.patient.vo.scale.DoctorSurveyVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/28 16:43
 */
@Component
@Slf4j
public class DoctorFeignClientPlus {
    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Resource
    private DoctorFacade doctorFacade;

    public void patientJoinDoctorTeam(Long ucPatientId, Long teamId) {
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(teamId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            doctorFeignClient.patientJoinDoctorTeam(ucPatientId, teamId);
        } catch (Exception e) {
            log.error("患者加入团队失败", e);
        }
    }

    public String getTeamNameById(Long teamId) {
        Ensure.that(teamId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        String teamName = StringUtils.EMPTY;
        try {
            teamName = doctorFeignClient.getTeamNameById(teamId);
        } catch (Exception e) {
            log.error("获取团队名称异常", e);
        }
        return teamName;
    }


    public String getTeamSpreadCode(Long teamId, Long doctorId) {
        Ensure.that(teamId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        String spreadCode = StringUtils.EMPTY;
        try {
            spreadCode = doctorFeignClient.getTeamSpreadCode(teamId, doctorId);
        } catch (Exception e) {
            log.error("获取团队患者邀请二维码异常", e);
        }
        return spreadCode;
    }

    public List<DoctorSurveyVO> getDoctorSurveyListByDoctorId(Long doctorId) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        List<DoctorSurveyVO> list = new ArrayList<>();
        try {
            list = doctorFeignClient.getDoctorSurveyListByDoctorId(doctorId);
        } catch (Exception e) {
            log.error("获取医生配置的量表列表异常", e);
        }
        return list;
    }

    public List<CooperationHospitalDoctorInfoResponse> getCooperationHospitalDoctorInfoByDoctorIds(DoctorCooperationInfoRequest doctorCooperationInfoRequest) {
        Ensure.that(doctorCooperationInfoRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        List<CooperationHospitalDoctorInfoResponse> list = new ArrayList<>();
        try {
            List<CooperationHospitalDoctorInfoResponse> responseVO = doctorFeignClient.getCooperationHospitalDoctorInfoByDoctorIds(doctorCooperationInfoRequest);
            log.info("获取医生合作医院信息getDoctorSurveyListByDoctorId:{}", responseVO);
            if (CollectionUtils.isNotEmpty(responseVO)) {
                return responseVO;
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("获取医生合作医院信息", e);
        }
        return list;
    }
    public Map<Long, List<DoctorCooperationInfoResponse>> getCooperationInfoByDoctorIds(DoctorCooperationInfoRequest doctorCooperationInfoRequest) {
        Map<Long, List<DoctorCooperationInfoResponse>> result = new HashMap<>();
        try {
            result = doctorFeignClient.getCooperationInfoByDoctorIds(doctorCooperationInfoRequest);
        } catch (Exception e) {
            log.error("获取医生合作信息异常", e);
        }
        return result;
    }

    public List<DoctorVO> selectByUcUserIdsPost(List<Long> ucUserIdList) {
        try {
            Result<List<DoctorVO>> result = doctorFacade.selectByUcUserIdsPost(ucUserIdList);
            log.info("selectByUcUserIdsPost result：{}", result);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[user服务调用异常:selectByUcUserIdsPost]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public List<DoctorTeamMemberResponse> listTeamMemberByTeamId(Long teamId) {
        try {
            return doctorFeignClient.listTeamMemberByTeamId(teamId);
        } catch (Exception e) {
            log.error("[doctor服务调用异常:listTeamMemberByTeamId]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public DoctorTeamDetailResponse getTeamByTeamId(Long teamId) {
        try {
            return doctorFeignClient.getTeamByTeamId(teamId);
        } catch (Exception e) {
            log.error("[doctor服务调用异常:getTeamByTeamId]", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    /**
     * 获取医生图文咨询文案
     *
     * @author liuqiuyi
     * @date 2025/10/24 14:46
     */
    public String queryDoctorConsultGuideContent(Long doctorId, Long ucDoctorId) {
        try {
            log.info("queryDoctorConsultGuideContent request:{},{}", doctorId, ucDoctorId);
            List<String> result = doctorFeignClient.queryDoctorConsultGuideContent(doctorId, ucDoctorId);
            if (CollectionUtil.isEmpty(result)) {
                log.error("获取医生图文咨询文案失败,返回值为:{}", JSONUtil.toJsonStr(result));
                return null;
            }
            return result.get(0);
        } catch (Exception e) {
            log.error("获取医生图文咨询文案失败:", e);
            return null;
        }
    }
}
