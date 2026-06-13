package com.naiterui.ehp.bs.doctor.controller.inner;

import com.naiterui.ehp.bp.domain.activity.request.PatientAutoEnterGroupReq;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.activityGroup.IActivityGroupPatientDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description InnerPatientGroupController
 * @since 2024/8/7
 */
@RequestMapping("/inner/user/patientGroup")
@RestController
@Slf4j
public class InnerPatientGroupController {

    @Resource
    private IActivityGroupPatientDetailService activityGroupPatientDetailService;

    /**
     * 患者自动入组
     *
     * @param patientAutoEnterGroupReq
     * @return
     */
    @PostMapping("/autoEnterGroup")
    public ResponseVO<Void> patientAutoEnterGroup(@RequestBody PatientAutoEnterGroupReq patientAutoEnterGroupReq) {
        activityGroupPatientDetailService.patientAutoEnterGroup(patientAutoEnterGroupReq);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
}
