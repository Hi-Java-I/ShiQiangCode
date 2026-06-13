package com.drstrong.health.cure.plus;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.feign.PatientFeign;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

@Service
@Slf4j
public class BsPatientFeignPlus {

    @Resource
    private PatientFeign patientFeign;


    public void sendPatientofficialAccountMessage(Long ucDoctorId,Long ucPatientId, String reserveDate,Long reserveId) {
        try {
            log.info("sendPatientofficialAccountMessage ucDoctorId:{},ucPatientId:{},reserveDate:{}", ucDoctorId,ucPatientId,reserveDate,reserveId);
            Result<Void> result = patientFeign.sendPatientofficialAccountMessage(ucDoctorId, ucPatientId, reserveDate,reserveId);
            log.info("sendPatientofficialAccountMessage result:{}", JSONObject.toJSONString(result));
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return ;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[Patient服务调用异常:sendPatientofficialAccountMessage]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
