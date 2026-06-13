package com.naiterui.ehp.bs.doctor.remote.pro;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author liping
 * @since 2023/5/6
 */
@Component
@Slf4j
public class DoctorFacadePlus {

    @Resource
    private DoctorFacade doctorFacade;

    public DoctorVO selectDoctorById(Long doctorId) {
        try {
            Result<DoctorVO> result = doctorFacade.selectById(doctorId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                log.error("根据医生id：{}未查到医生信息", doctorId);
                throw new BusinessException(ResultStatus.PARAM_ERROR);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:selectById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public DoctorVO selectDoctorByUcUserId(Long ucDoctorId) {
        try {
            Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                log.error("根据医生用户中心id：{}未查到医生信息", ucDoctorId);
                throw new BusinessException(ResultStatus.PARAM_ERROR);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:selectByUcUserId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<DoctorVO> selectByDoctorIdList(List<Long> doctorIds) {
        try {
            Result<List<DoctorVO>> result = doctorFacade.selectByDoctorIdList(doctorIds);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                log.error("根据医生ids：{}未查到医生信息", doctorIds);
                throw new BusinessException(ResultStatus.PARAM_ERROR);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:selectByDoctorIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<DoctorVO> selectByDoctorUcIdList(List<Long> doctorUcIds) {
        log.info("[用户服务调用:selectByDoctorUcIdList] doctorUcIds:{}", doctorUcIds);
        if (CollUtil.isEmpty(doctorUcIds)) {
            return Lists.newArrayList();
        }
        try {
            Result<List<DoctorVO>> response = doctorFacade.selectByUcUserIds(doctorUcIds);
            if (response.isSuccess() && response.getData() != null) {
                return response.getData();
            } else {
                log.error("根据医生ucids：{}未查到医生信息", doctorUcIds);
                throw new BusinessException(ResultStatus.PARAM_ERROR);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:selectByDoctorUcIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
