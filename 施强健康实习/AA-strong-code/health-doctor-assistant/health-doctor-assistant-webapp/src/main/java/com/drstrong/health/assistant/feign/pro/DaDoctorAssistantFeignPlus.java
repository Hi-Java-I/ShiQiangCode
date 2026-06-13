package com.drstrong.health.assistant.feign.pro;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author liping
 * @since 2023/11/30
 */
@Component
@Slf4j
public class DaDoctorAssistantFeignPlus {

    @Resource
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    public List<DaDoctorAssistantVO> selectByShiftStatus(Integer shiftStatus) {
        try {
            Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectByShiftStatus(shiftStatus);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[user服务调用异常:daDoctorAssistantFacade selectByShiftStatus]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<DaDoctorAssistantVO> selectByShiftStatusAndType(Integer shiftStatus, Integer doctorAssistantType) {
        try {
            Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectByShiftStatusAndType(shiftStatus, doctorAssistantType);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[user服务调用异常:daDoctorAssistantFacade selectByShiftStatusAndType]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public DaDoctorAssistantVO selectByErpId(String erpId) {
        try {
            Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByErpId(erpId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return new DaDoctorAssistantVO();
            }
        } catch (Exception e) {
            log.error("[user服务调用异常:daDoctorAssistantFacade selectByErpId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public DaDoctorAssistantVO selectByUcUserId(Long ucUserId) {
        try {
            Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return new DaDoctorAssistantVO();
            }
        } catch (Exception e) {
            log.error("[user服务调用异常:daDoctorAssistantFacade selectByUcUserId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<DaDoctorAssistantVO> batchSelectByErpIdList(List<String> daErpIds) {
        try {
            log.info("[user服务调用:daDoctorAssistantFacade batchSelectByErpIdList] daErpIds={}", daErpIds);
            Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.batchSelectByErpIdList(daErpIds);
            log.info("[user服务调用:daDoctorAssistantFacade batchSelectByErpIdList] result={}", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                log.error("user服务调用返回失败:daDoctorAssistantFacade batchSelectByErpIdList, result={}", result);
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[user服务调用异常:daDoctorAssistantFacade batchSelectByErpIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<DaDoctorAssistantVO> selectByUcUserIdList(List<Long> ucUserIdList) {
        try {
            Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectByUcUserIdList(ucUserIdList);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[user服务调用异常:daDoctorAssistantFacade selectByUcUserIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}