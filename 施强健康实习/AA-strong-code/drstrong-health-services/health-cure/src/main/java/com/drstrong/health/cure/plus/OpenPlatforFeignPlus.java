package com.drstrong.health.cure.plus;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.cure.HospitalPatientInfoDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.cure.*;
import com.drstrong.health.common.response.cure.*;
import com.drstrong.health.cure.constants.ReserveCommonConstant;
import com.drstrong.health.cure.feign.HospitalAppointmentFeign;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author wuheng
 * 调用开放平台
 */
@Component
@Slf4j
public class OpenPlatforFeignPlus {

    @Resource
    private HospitalAppointmentFeign hospitalAppointmentFeign;

    /**
     * 获取医生排班信息
     * @param req
     * @return
     */
    public List<HospitalClinicScheduleResponse> getClinicSchedule(HospitalClinicScheduleRequest req) {
        try {
            HospitalClinicScheduleResult result = hospitalAppointmentFeign.getClinicSchedule(req);
            log.info("获取医生排班入参：{}，返参：{}",JSON.toJSONString(req), JSON.toJSONString(result));
            if (result != null && ReserveCommonConstant.ZERO_INTEGER.equals(result.getResult().getCode())) {
                return result.getDate();
            }
        } catch (Exception e) {
            log.error("获取医生排班信息错误", e);
            throw new BusinessException("获取医生排班数据异常");
        }
        return null;
    }

    /**
     * 获取医生号源信息
     * @param req
     * @return
     */
    public List<HospitalNumberSourceResponse> getNumberSource(HospitalNumberSourceRequest req) {
        try {
            HospitalNumberSourceResult result = hospitalAppointmentFeign.getNumberSource(req);
            log.info("获取医生号源入参：{}，返参：{}",JSON.toJSONString(req), JSON.toJSONString(result));
            if (result != null ) {
                return result.getDate();
            }
        } catch (Exception e) {
            log.error("获取医生号源信息错误", e);
            throw new BusinessException("获取医生号源信息异常");
        }
        return null;
    }

    /**
     * 预约挂号
     * @param req
     * @return
     */
    public HospitalAppointmentBookingResult scheduleAppointment(HospitalAppointmentRequest req) {
        try {
            HospitalAppointmentBookingResult result = hospitalAppointmentFeign.scheduleAppointment(req);
            log.info("预约挂号入参：{}，返参：{}",JSON.toJSONString(req), JSON.toJSONString(result));
            if (result != null) {
                return result;
            }
        } catch (Exception e) {
            log.error("预约挂号错误", e);
            throw new BusinessException("预约挂号异常");
        }
        return null;
    }

    /**
     * 查询预约状态
     * @param req
     * @return
     */
    public HospitalAppointmentInfoResult getAppointmentState(HospitalAppointmentInfoRequest req) {
        try {
            HospitalAppointmentInfoResult result = hospitalAppointmentFeign.getAppointmentState(req);
            log.info("查询预约状态入参：{}，返参：{}",JSON.toJSONString(req), JSON.toJSONString(result));
            if (result != null && ReserveCommonConstant.ZERO_INTEGER.equals(result.getResult().getCode())) {
                return result;
            }
        } catch (Exception e) {
            log.error("查询预约状态错误", e);
            throw new BusinessException("获取预约的状态异常");
        }
        return null;
    }

    /**
     * 取消预约
     * @param req
     * @return
     */
    public HospitalCancelAppointmentResult cancelAppointment(HospitalCancelAppointmentRequest req) {
        try {
            HospitalCancelAppointmentResult result = hospitalAppointmentFeign.cancelAppointment(req);
            log.info("取消预约入参：{}，返参：{}",JSON.toJSONString(req), JSON.toJSONString(result));
            if (result != null) {
                return result;
            }
        } catch (Exception e) {
            log.error("取消预约错误", e);
            throw new BusinessException("取消预约单异常");
        }
        return null;
    }

    /**
     * 获取所有预约记录
     * @param req
     * @return
     */
    public List<HospitalAppointmentRecordsResponse> getAppointmentRecords(HospitalAppointmentRecordsRequest req) {
        try {
            HospitalAppointmentRecordsResult result = hospitalAppointmentFeign.getAppointmentRecords(req);
            log.info("获取所有预约记录入参：{}，返参：{}",JSON.toJSONString(req), JSON.toJSONString(result));
            if (result != null && ReserveCommonConstant.ZERO_INTEGER.equals(result.getResult().getCode())) {
                return result.getDate();
            }
        } catch (Exception e) {
            log.error("获取所有预约记录错误", e);
            throw new BusinessException("获取预约记录异常");
        }
        return null;
    }

    /**
     * 查询医院患者信息
     *
     * @param req
     * @return
     */
    public HospitalPatientInfoDTO getPatientInfo(HospitalPatientInfoRequest req) {
        HospitalPatientInfoResult result = new HospitalPatientInfoResult();
        try {
            result = hospitalAppointmentFeign.getPatientInfo(req);
            log.info("查询医院患者信息入参：{}，返参：{}", JSON.toJSONString(req), JSON.toJSONString(result));
            if (result != null && ReserveCommonConstant.ZERO_INTEGER.equals(result.getResult().getCode())) {
                return result.getPatientInfo();
            }
        } catch (Exception e) {
            log.error("查询医院患者信息错误", e);
            throw new BusinessException("获取医院患者信息异常");
        }
        throw new BusinessException(result.getResult().getMsg());
    }

    /**
     * 查询患者医院门诊病历信息
     *
     * @param req  患者信息  就诊日期
     * @return  患者门诊病历
     */
    public List<HospitalMedicalRecordResponse> getOfficeMedicalRecord(HospitalMedicalRecordRequest req) {
        HospitalMedicalRecordResult result = new HospitalMedicalRecordResult();
        try {
            result = hospitalAppointmentFeign.getOfficeMedicalRecord(req);
            log.info("查询医院患者信息入参：{}，返参：{}", JSON.toJSONString(req), JSON.toJSONString(result));
            if (result != null && ReserveCommonConstant.ZERO_INTEGER.equals(result.getResult().getCode())) {
                return result.getMedicalRecords();
            }
        } catch (Exception e) {
            log.error("查询医院门诊病历信息错误", e);
            throw new BusinessException("获取医院门诊病历异常");
        }
        return Lists.newArrayList();
    }
}
