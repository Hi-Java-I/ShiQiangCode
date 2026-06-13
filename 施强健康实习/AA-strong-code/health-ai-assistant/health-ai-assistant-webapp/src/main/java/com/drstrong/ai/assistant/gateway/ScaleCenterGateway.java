package com.drstrong.ai.assistant.gateway;

import com.drstrong.ai.assistant.feign.ScaleCenterFeign;
import com.drstrong.ai.assistant.model.common.Result;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @Author Zan
 * @Create 2025/11/22 11:39
 * @ClassName: ScaleCenterGateway
 * @Description : 量表中心Gateway
 */
@Component
@Slf4j
public class ScaleCenterGateway {

    @Resource
    private ScaleCenterFeign scaleCenterFeign;

    /**
     * 获取量表填写信息（医患关系，最近一条）
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    public Object getScaleCenterFillInfo(Long ucDoctorId, Long ucPatientId) {
        try {
            Result result = scaleCenterFeign.queryLastScaleCenterResultByUcPatientIdAndUcDoctorId(ucDoctorId, ucPatientId);
            if (!result.getSuccess()) {
                log.error("获取量表填写信息失败，ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, result);
                throw new RuntimeException("获取量表填写信息失败");
            }
            log.info("获取量表填写信息成功：ucDoctorId:{},ucPatientId:{},result:{}", ucDoctorId, ucPatientId, result);
            return result.getData();
        } catch (Exception e) {
            log.error("获取量表填写信息失败，ucDoctorId:{},ucPatientId:{},error:{}", ucDoctorId, ucPatientId, e);
            throw new RuntimeException("获取量表填写信息失败");
        }
    }
}
