package com.drstrong.ai.assistant.gateway;

import com.drstrong.ai.assistant.feign.CureFeign;
import com.drstrong.ai.assistant.model.common.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Author: zsy
 * @Date: 2025/10/16 14:18
 */
@Component
@Slf4j
public class CureGateway {

    @Resource
    private CureFeign cureFeign;

    public Object selectCureRecently(Long ucDoctorId, Long ucPatientId) {
        try {
            Result result = cureFeign.selectCureRecently(ucPatientId, ucDoctorId);
            if (!result.getSuccess()) {
                log.error("获取预约单信息失败，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, result);
                throw new RuntimeException("获取预约单信息失败");
            }
            log.info("获取预约单信息成功，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, result);
            return result.getData();
        } catch (Exception e) {
            log.error("获取预约单信息失败，ucDoctorId:{},ucPatientId:{},error:{}", ucDoctorId, ucPatientId, e);
            throw new RuntimeException("获取预约单信息失败");
        }

    }

}
