package com.naiterui.ehp.bs.recommend.remote.plus;

import com.drstrong.health.assistant.remote.api.fullcourseservices.FullCourseServicesRemoteApi;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/11/6 17:56
 */
@Component
@Slf4j
public class FullCourseServicesRemotePlus {
    @Resource
    private FullCourseServicesRemoteApi fullCourseServicesRemoteApi;

    public void pushFullCourseServicesFlag( Long ucDoctorId, Long ucPatientId) {
        if (null == ucPatientId) {
            return;
        }

        try {
            Result<Void> result = fullCourseServicesRemoteApi.pushFullCourseServicesFlag(ucDoctorId, ucPatientId);
            if (null == result || Boolean.FALSE.equals(result.isSuccess())) {
                log.error("调用FullCourseServicesRemoteApi失败 result:{}", result);
            }
        } catch (Exception e) {
            log.error("调用FullCourseServicesRemoteApi失败", e);
        }
    }
}
