package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.remote.IEmrFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Component
@Slf4j
public class EmrFeignPlus {

    @Resource
    private IEmrFeignClient emrFeignClient;




    public void invalidByParentInstanceSn(String parentInstanceSn) {
        log.info("invalidByParentInstanceSn 线上病历作废:{}", parentInstanceSn);
        try {
            Result<Void> result = emrFeignClient.invalidByParentInstanceSn(parentInstanceSn);
            log.info("invalidByParentInstanceSn response:{}", result);
        } catch (Exception e) {
            log.error("[emr服务调用异常:invalidByParentInstanceSn]", e);
        }
    }
    public List<PatientDiseaseDTO> selectByPatientDiseaseRequest(PatientDiseaseRequest patientDiseaseRequest) {
        try {
            log.info("[Feign 请求参数]: {}", JSON.toJSONString(patientDiseaseRequest));

            List<PatientDiseaseDTO> response = emrFeignClient.selectByPatientDiseaseRequestV2Remote(patientDiseaseRequest);

            log.info("[Feign selectByPatientDiseaseRequestV2Remote 查询补充诊疗记录Id返回数据]: {}", JSON.toJSONString(response));
            if(CollUtil.isEmpty(response)){
                log.warn("[Feign selectByPatientDiseaseRequestV2Remote 查询补充诊疗记录Id返回数据]: 请求参数：{}, 返回数据：{}", JSON.toJSONString(patientDiseaseRequest), JSON.toJSONString(response));
                return Collections.emptyList();
            }
            return response;
        } catch (Exception e) {
            log.error("[Feign 调用异常: selectByPatientDiseaseRequestV2]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public List<DiagnosisVO> recentDiagnosisInfoUc(Long ucDoctorId, Long ucPatientId) {
        try {

            List<DiagnosisVO> response = emrFeignClient.recentDiagnosisInfoUc(ucDoctorId, ucPatientId);
            log.info("[Feign 远程调用recentDiagnosisInfoUc获取最近一次开方/补充诊疗记录返回数据]: {}", JSON.toJSONString(response));
            if (response == null || response.isEmpty()) {
                log.warn("[Feign 远程调用recentDiagnosisInfoUc获取最近一次开方/补充诊疗记录返回数据为空]: 请求参数 doctorId={}, patientId={}", ucDoctorId, ucPatientId);
                return Collections.emptyList();
            }
            return response;
        } catch (Exception e) {
            log.error("[Feign emr /offline/case/recentDiagnosisInfoUc 调用异常，请求参数 doctorId={}, patientId={}]", ucDoctorId, ucPatientId, e);

            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Set<Long> getUseRequireFeeConfigDoctorIds(){
        try {
            Set<Long> response = emrFeignClient.getUseRequireFeeConfigDoctorIds();
            log.info("[Feign 获取使用收费配置的医生Id返回数据]: {}", JSON.toJSONString(response));
            return response;
        } catch (Exception e) {
            log.error("[Feign 调用异常: getUseRequireFeeConfigDoctorIds]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
