package com.naiterui.ehp.bs.emr.remote.plus;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.third.party.remote.api.followup.HospitalFollowupPlanRemoteApi;
import com.drstrong.health.user.api.PatientPersionDoctorFacade;
import com.drstrong.health.user.vo.patientpersiondoctor.PatientPersonDoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.List;
/**
 * user plus
 * @author wuheng
 */
@Component
@Slf4j
public class UserFeignPlus {
    @Resource
    private PatientPersionDoctorFacade patientPersionDoctorFacade;

    /**
     * 查询医患授权状态
     * @param ucPatientId 患者ucUserId 必填
     * @param ucDoctorId  医生ucUserId 可选
     * @return
     */
    public List<PatientPersonDoctorVO> queryPatientPersonAuthList(Long ucPatientId, Long ucDoctorId) {
        try {
            Result<List<PatientPersonDoctorVO>> result = patientPersionDoctorFacade.queryPatientPersonAuthList(ucPatientId, ucDoctorId);
            log.info("查询医患授权状态queryPatientPersonAuthList，ucPatientId：{}，ucDoctorId：{}，result：{} ", ucPatientId, ucDoctorId,JSONObject.toJSONString(result));
            if (result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[查询医患授权状态queryPatientPersonAuthList,ucPatientId：{}，ucDoctorId：{}]", ucPatientId, ucDoctorId, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }
}
