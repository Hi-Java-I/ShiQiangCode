package com.drstrong.ai.assistant.gateway;

import com.drstrong.ai.assistant.feign.RemarkInfoFeign;
import com.drstrong.ai.assistant.model.common.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 协同备注 gateway
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:16 2025/8/19
 * @description ：协同备注 gateway
 */
@Component
@Slf4j
public class RemarkInfoGateway {

    @Resource
    private RemarkInfoFeign remarkInfoFeign;

    public Map<String, Object> getRemarkInfo(Long ucDoctorId, Long ucPatientId) {
        try {
            Result<Map<String, Object>> result = remarkInfoFeign.getPatientTogetherRemark(ucDoctorId, ucPatientId);
            if (!result.getSuccess()) {
                log.error("获取备注信息失败，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, result);
                throw new RuntimeException("获取备注信息失败");
            }
            log.info("获取备注信息成功，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, result);
            return result.getData();
        }catch (Exception e) {
            log.error("获取备注信息失败，ucDoctorId:{},ucPatientId:{},error:{}", ucDoctorId, ucPatientId, e);
            throw new RuntimeException("获取备注信息失败");
        }


    }
}
