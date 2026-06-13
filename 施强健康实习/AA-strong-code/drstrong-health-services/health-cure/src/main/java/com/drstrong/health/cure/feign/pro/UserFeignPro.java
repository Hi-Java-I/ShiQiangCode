package com.drstrong.health.cure.feign.pro;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.api.UcUserSourceFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserFeignPro {

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private UcUserSourceFacade ucUserSourceFacade;

    public boolean patientCommonHandleRefresh(PatientCommonHandleReq req) {
        try {
//            log.info("patientCommonHandleRefresh request:{}", JSONObject.toJSONString(req));
            Result<Void> result = ucUserSourceFacade.patientCommonHandleRefresh(req);
//            log.info("patientCommonHandleRefresh result:{}", JSONUtil.toJsonStr(result));
            return result.isSuccess();
        } catch (Exception e) {
            log.error("[user服务调用异常:patientCommonHandleRefresh]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Map<Long, DoctorVO> getDoctorInfoByIdsToMap(List<Long> doctorIds) {
        return getDoctorInfoByIds(doctorIds).stream().collect(Collectors.toMap(DoctorVO::getId, dto -> dto, (v1, v2) -> v1));
    }

    public List<DoctorVO> getDoctorInfoByIds(List<Long> doctorIds) {
        try {
            log.info("getDoctorInfoByIds request:{}", JSONObject.toJSONString(doctorIds));
            Result<List<DoctorVO>> listResult = doctorFacade.selectByDoctorIdList(doctorIds);
            if (Objects.isNull(listResult) || !listResult.isSuccess() || listResult.getData() == null) {
                log.error("查询医生ucID失败，返回值为：{}", JSONUtil.toJsonStr(listResult));
                throw new BusinessException("查询医生ucID失败");
            }
            return listResult.getData();
        } catch (Exception e) {
            log.error("[user服务调用异常:selectByDoctorIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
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

    public DoctorVO selectByUcUserId(Long ucDoctorId) {
        try {
            log.info("selectByUcUserId request:{}", JSONObject.toJSONString(ucDoctorId));
            Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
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
    public BsUserInfoVO selectByUcUserIdBs(Long ucUserId) {
        try {
            log.info("selectByUcUserIdBs request:{}", JSONObject.toJSONString(ucUserId));
            Result<BsUserInfoVO> result =ucUserFacade.selectByUcUserId(ucUserId);
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[user服务调用异常:selectByUcUserId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }
    public DoctorVO queryDoctorByIdOrUcUserId(Long doctorId, Long ucDoctorId) {
        try {
            log.info("远程调用doctor服务 queryDoctorByIdOrUcUserId-doctorId：{},ucDoctorId:{}", doctorId, ucDoctorId);
            Result<DoctorVO> result = doctorFacade.queryDoctorByIdOrUcUserId(doctorId, ucDoctorId);
            log.info("远程调用doctor服务 queryDoctorByIdOrUcUserId-result:{}", JSON.toJSONString(result));
            if (Objects.nonNull(result) && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("远程调用doctor服务 queryDoctorByIdOrUcUserId-doctorId：{},ucDoctorId:{}", doctorId, ucDoctorId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

}
