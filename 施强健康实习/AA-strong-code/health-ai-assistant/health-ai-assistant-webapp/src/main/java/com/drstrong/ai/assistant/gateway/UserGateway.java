package com.drstrong.ai.assistant.gateway;

import com.drstrong.ai.assistant.feign.CureFeign;
import com.drstrong.ai.assistant.feign.UserFeign;
import com.drstrong.ai.assistant.model.common.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Author: xck
 * @Date: 2025/10/30 14:18
 */
@Component
@Slf4j
public class UserGateway {

    @Resource
    private UserFeign userFeign;

    public Object selectDoctorPatientBinding(Long ucDoctorId, Long ucPatientId) {
        try {
            Result result = userFeign.selectDoctorPatientBinding(ucPatientId, ucDoctorId);
            if (!result.getSuccess()) {
                log.error("查询医患绑定关系信息失败，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, result);
                throw new RuntimeException("查询医患绑定关系信息失败");
            }
            log.info("查询医患绑定关系信息成功，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, result);
            return result.getData();
        } catch (Exception e) {
            log.error("查询医患绑定关系信息失败，ucDoctorId:{},ucPatientId:{},error:{}", ucDoctorId, ucPatientId, e);
            throw new RuntimeException("查询医患绑定关系信息失败");
        }

    }

}
