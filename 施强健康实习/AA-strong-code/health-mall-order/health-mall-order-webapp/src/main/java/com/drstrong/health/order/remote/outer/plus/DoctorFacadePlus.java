package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2025/9/6 16:33
 */
@Slf4j
@Component
public class DoctorFacadePlus {

    @Resource
    private DoctorFacade doctorFacade;

    public DoctorVO queryDoctorByIdOrUcUserId(Long doctorId, Long ucDoctorId) {
        if (Objects.isNull(doctorId) && Objects.isNull(ucDoctorId)) {
            return null;
        }
        try {
            Result<DoctorVO> result = doctorFacade.queryDoctorByIdOrUcUserId(doctorId, ucDoctorId);
            log.info("doctorFacadePlus.queryDoctorByIdOrUcUserId() result:{}", result);
            if (ObjectUtil.isNotNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("doctorFacadePlus.queryDoctorByIdOrUcUserId() an exception occurred !!!", e);
            return null;
        }
    }

    public DoctorVO selectByUcUserId(Long ucUserId) {
        if (Objects.isNull(ucUserId)) {
            return null;
        }
        try {
            Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucUserId);
            log.info("doctorFacadePlus.selectByUcUserId() result:{}", result);
            if (ObjectUtil.isNotNull(result) && result.isSuccess()) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("doctorFacadePlus.selectByUcUserId() an exception occurred !!!", e);
            return null;
        }
    }

}
