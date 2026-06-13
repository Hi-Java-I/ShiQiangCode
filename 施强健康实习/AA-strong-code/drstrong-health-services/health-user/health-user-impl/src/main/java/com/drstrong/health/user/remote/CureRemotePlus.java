package com.drstrong.health.user.remote;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.cure.HospitalPatientInfoRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.response.cure.CureConsultResponse;
import com.drstrong.health.common.response.cure.HospitalPatientInfoResult;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.eventtrace.model.event.content.ConsultEventContent;
import com.drstrong.health.user.feign.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Author Zan
 * @Create 2024/9/20 14:36
 * @ClassName: CureRemotePlus
 * @Description : Cure远程调用接口封装
 */
@Slf4j
@Component
public class CureRemotePlus {

    @Resource
    private CureFeignClient cureFeignClient;

    /**
     * 根据问诊id查询问诊信息
     * @param consultId
     * @return
     */
    public CureConsultResponse getCureConsultById(Long consultId) {
        try {
            log.info("[Cure服务调用:getCureConsultById] 入参 consultId:{}", consultId);
            if (consultId == null || consultId <= 0) {
                return null;
            }
            Result<CureConsultResponse> result = cureFeignClient.getCureConsultById(consultId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[Cure服务调用异常:getCureConsultById]", e);
        }
        return null;
    }


    public CureConsultVO createPatientStartFreeConsult(Long ucDoctorId, Long ucPatientId, String groupId) {
        try {
            log.info("[Cure服务调用:createPatientStartFreeConsult] 入参 ucDoctorId:{}, ucPatientId={}, groupId={}", ucDoctorId, ucPatientId, groupId);
            if (ucPatientId == null || ucDoctorId == null) {
                return null;
            }
            Result<CureConsultVO> result = cureFeignClient.patientStartFreeConsult(ucDoctorId, ucPatientId, groupId);
            log.info("[Cure服务调用:createPatientStartFreeConsult] result:{}", result);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[Cure服务调用异常:createPatientStartFreeConsult]", e);
        }
        return null;
    }


    /**
     * 批量获取医生对患者的诊费或默认诊费
     * @param ucDoctorId
     * @param ucPatientIds
     * @return
     */
    public Map<Long, Integer> getDoctorFeeOrDefaultListByUcId(Long ucDoctorId, Set<Long> ucPatientIds) {
        try {
            log.info("[Cure服务调用:getDoctorFeeOrDefaultListByUcId] 入参 ucDoctorId:{}, ucPatientIds:{}", ucDoctorId, ucPatientIds);
            Result<Map<Long, Integer>> result = cureFeignClient.getDoctorFeeOrDefaultListByUcId(CureChargeFeeRequest.builder().ucDoctorId(ucDoctorId).ucPatientIds(ucPatientIds).build());
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[Cure服务调用异常:getDoctorFeeOrDefaultListByUcId]", e);
        }
        return Collections.emptyMap();
    }

    /**
     * 批量获取诊费是默认的还是医生设置的，0默认，1医生设置
     * @param ucDoctorId
     * @param ucPatientIds
     * @return
     */
    public Map<Long, Integer> getChargeSetDefaultOrDoctor(Long ucDoctorId, Set<Long> ucPatientIds) {
        try {
            log.info("[Cure服务调用:getChargeSetDefaultOrDoctor] 入参 ucDoctorId:{}, ucPatientIds:{}", ucDoctorId, ucPatientIds);
            Result<Map<Long, Integer>> result = cureFeignClient.getChargeSetDefaultOrDoctor(CureChargeFeeRequest.builder().ucDoctorId(ucDoctorId).ucPatientIds(ucPatientIds).build());
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[Cure服务调用异常:getChargeSetDefaultOrDoctor]", e);
        }
        return Collections.emptyMap();
    }

    public CureConsultPatientDateVO getLastInfo(Long ucPatientId) {
        try {
            log.info("[Cure服务调用:getLastInfo] 入参  ucPatientId:{}", ucPatientId);
            Result<CureConsultPatientDateVO> result = cureFeignClient.getLastInfo(ucPatientId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[Cure服务调用异常:getChargeSetDefaultOrDoctor]", e);
        }
        return null;
    }

    /**
     * 根据问诊id查询问诊信息
     * @param beforeTime
     * @param ucPatientId
     * @param ucDoctorId
     * @return
     */
    public CureConsultResponse getLatestConsultBefore(Long beforeTime, Long ucPatientId, Long ucDoctorId) {
        try {
            log.info("[Cure服务调用:getLatestConsultBefore] 入参 beforeTime={}, ucPatientId={}, ucDoctorId={}", beforeTime, ucPatientId, ucDoctorId);
            if (beforeTime == null || ucPatientId == null || ucDoctorId == null) {
                return null;
            }
            Result<CureConsultResponse> result = cureFeignClient.getLatestConsultBefore(beforeTime, ucPatientId, ucDoctorId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[Cure服务调用异常:getLatestConsultBefore]", e);
        }
        return null;
    }

    public Map<Long, List<CureConsultFeeResponse>> getDoctorFeeListByUcIdNew(CureChargeFeeRequest request) {
        try {
            log.info("[Cure服务调用:getDoctorFeeOrDefaultListByUcIdNew] 入参 request:{}", request);
            if (request == null) {
                return Collections.emptyMap();
            }
            Result<Map<Long, List<CureConsultFeeResponse>>> doctorFeeOrDefaultListByUcIdNew = cureFeignClient.getDoctorFeeListByUcIdNew(request);
            if (doctorFeeOrDefaultListByUcIdNew == null || !doctorFeeOrDefaultListByUcIdNew.isSuccess()) {
                return Collections.emptyMap();
            }
            return doctorFeeOrDefaultListByUcIdNew.getData();
        } catch (Exception e) {
            log.error("[Cure服务调用异常:getDoctorFeeOrDefaultListByUcIdNew]",e);
            return Collections.emptyMap();
        }
    }



}
