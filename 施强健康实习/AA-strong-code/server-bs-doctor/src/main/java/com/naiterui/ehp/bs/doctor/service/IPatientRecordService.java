package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.vo.PatientRecordVo;

/**
 * 患者病历服务
 *
 * @version 2015年6月21日 下午7:30:06 by chenlin
 * @Description 概述
 */
public interface IPatientRecordService {


    /**
     * 分页获取患者诊疗记录
     * IPatientRecordService.findPatientRecordsByPage()
     *
     * @param doctorId
     * @param patientId
     * @param type      诊疗记录目标用户类型，1：患者；2：手机联系人；默认：1
     * @param page
     * @param num
     *
     * @return
     *
     * @Author Amber
     * @Date 2016年6月17日
     * @since 1.0.0
     */
    PageVO<PatientRecordVo> findPageRecordsByType(Long doctorId, Long patientId, Integer type, Integer level, int page, int num)
            throws BusinessException;




    /**
     * 提醒患者发送病历
     * IPatientRecordService.remindPatientSendRecord()
     *
     * @param doctorId
     * @param patientId
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月1日
     * @since 1.0.0
     */
    void remindPatientSendRecord(Long doctorId, Long patientId) throws BusinessException;

}
