package com.naiterui.ehp.bs.doctor.controller.inner;

import com.drstrong.health.cooperation.hospital.enums.HospitalTypeEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.user.IDoctorRecordService;
import com.naiterui.ehp.bs.doctor.vo.RecordHospitalVO;

/**
 * 备案医院相关内部接口
 *
 * @author wangchuan
 * @Date 2017年8月4日
 * @since V2.9.0
 */
@Controller
@RequestMapping("inner/recordHospital")
public class InnerRecordHospitalController {
    private static Logger LOGGER = LoggerFactory.getLogger(InnerRecordHospitalController.class);
    @Autowired
    private IDoctorRecordService doctorRecordService;

    /**
     * 根据医生id获取备案医院
     *
     * @param doctorId 医生ID
     *
     * @return
     *
     * @throws BusinessException
     * @Description
     * @author wangchuan
     * @Date 2017年7月26日
     * @since V2.9.0
     */
    @RequestMapping("/info/byDoctor")
    @ResponseBody
    public ResponseVO<RecordHospitalVO> getRecordHospitalByDoctor(Long doctorId) throws BusinessException {
        LOGGER.info("根据医生id获取备案医院信息：doctorId={}", doctorId);
        if (doctorId == null) {
            LOGGER.info("根据医生id获取备案医院信息，医生ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        // 医生备案医院信息
        RecordHospitalVO recordHospital = doctorRecordService.getDoctorRecordHospital(doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recordHospital);
    }

    /**
     * 根据id获取备案医院
     *
     * @param hospitalId
     *
     * @return
     *
     * @throws BusinessException
     * @Description
     * @author wangchuan
     * @Date 2017年8月4日
     * @since V2.9.0
     */
    @RequestMapping("/info/byId")
    @ResponseBody
    public ResponseVO<RecordHospitalVO> getRecordHospitalById(Integer hospitalId) throws BusinessException {
        LOGGER.info("根据id获取备案医院信息：hospitalId={}", hospitalId);
        if (hospitalId == null) {
            LOGGER.info("根据id获取备案医院，备案医院ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        // 医生备案医院信息
        RecordHospitalVO recordHospital = doctorRecordService.getRecordHospitalById(hospitalId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, recordHospital);
    }
}
