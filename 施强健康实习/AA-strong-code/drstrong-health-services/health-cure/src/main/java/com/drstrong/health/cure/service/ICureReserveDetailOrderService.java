package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.request.cure.HospitalHandlerRequest;
import com.drstrong.health.common.request.cure.HospitalPatientMedicalRequest;
import com.drstrong.health.common.response.cure.HospitalBranchInfoResponse;
import com.drstrong.health.common.response.cure.HospitalMedicalRecordResponse;
import com.drstrong.health.cure.dto.ApointRegisterReqDTO;
import com.drstrong.health.cure.dto.CancelApointRegisterReqDTO;
import com.drstrong.health.cure.entity.CureReserveDetail;
import com.drstrong.health.cure.vo.HospitalBrachVO;
import com.drstrong.health.cure.vo.doctor.*;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 *@author: wuheng
 *@decription:
 *@date: 2024/12/6 9:46
 */
public interface ICureReserveDetailOrderService extends IService<CureReserveDetail> {

    /**
     * 获取医生排班列表
     *
     * @param ucDoctorId
     * @param doctorId
     * @param hospitalId
     * @return
     */
    List<DoctorScheduleVO> queryDoctorScheduling(Long ucDoctorId, Long doctorId, Long hospitalId);

    /**
     * 查询门诊信息
     *
     * @param ucDoctorId
     * @param doctorId
     * @param type
     * @param date
     * @param hospitalId
     * @return
     */
    List<DoctorScheduleDetailVO> queryDoctorAmScheduling(Long ucDoctorId, Long doctorId, String type , String date, Long hospitalId);

    /**
     * 获取医生门诊排班列表
     * @param branchHospitalId
     * @param departmentId
     * @param doctorId
     * @param hospitalId
     * @return
     */
    List<DoctorDepartmentScheduleVO> queryDoctorDepartmentScheduling(Long branchHospitalId, Integer departmentId, Long doctorId, Long hospitalId);

    /**
     * 查询号源
     *
     * @param ucDoctorId
     * @param doctorId
     * @param schedulId  号源ID
     * @param hospitalId
     * @return
     */
    List<DoctorNumberSourceVO> queryDoctorNumberSource(Long ucDoctorId, Long doctorId, String schedulId, Long hospitalId);

    /**
     * 预约挂号
     * @param apointRegisterReqDTO
     * @return
     */
    AppointRegisterResultVO appointRegister(ApointRegisterReqDTO apointRegisterReqDTO);

    /**
     * 取消预约挂号
     * @param cancelApointRegisterReqDTO
     * @return
     */
    AppointRegisterResultVO cancelAppointRegister(@RequestBody CancelApointRegisterReqDTO cancelApointRegisterReqDTO);

    List<HospitalBranchInfoResponse> getHospitalSubBrachInfo(Long hospitalId);

    /**
     * 添加日志
     * @param role
     * @param userId
     * @param reserveSn
     * @param operation
     */
    void generateApponitLog(Integer role, Long userId, String reserveSn, String operation);

    /**
     * 查询医院信息
     * @param id 医院id
     * @param sourceType  号源配置
     * @return
     */
    List<HospitalDetailVO> queryHospitalInfo(Long id,Integer sourceType);

    /**
     * 查询分院信息
     * @return
     */
    List<HospitalBrachVO> queryBranchHospital(Integer hospitalId);

    /**
     * 获取请求头
     * @param ucDoctorId
     * @param doctorId
     * @return
     */
    HospitalHandlerRequest getHead(Long ucDoctorId, Long doctorId, Long hospitalId);

    /**
     * 根据预约单id 获取子表信息
     * @param reserveId 预约单id
     * @return
     */
    CureReserveDetail getCureDetailByReserveId(Long reserveId);

    /**
     * 查询医院策略业务编码
     * @param ucDoctorId  医生ucUserId
     * @param doctorId   医生id
     * @param subBranchId  分院id
     * @param hospitalId  医院id
     * @return
     */
    String getBranchHospitalServiceCode(Long ucDoctorId, Long doctorId, String subBranchId, Long hospitalId);

    /**
     * 获取请求头
     * @param hospitalBranchId 分院ID
     * @return 请求头
     */
    HospitalHandlerRequest getHeadByHospitalBranchId(String hospitalBranchId);

    /**
     * 根据患者信息查患者门诊病历
     * @param req  患者信息
     * @return  患者门诊病历
     */
    List<HospitalMedicalRecordResponse> getHospitalOfficeMedicalRecord(@RequestBody HospitalPatientMedicalRequest req);
}
