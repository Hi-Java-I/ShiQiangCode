package com.naiterui.ehp.bs.doctor.remote;

import java.util.List;

import com.naiterui.ehp.bp.bo.data.remind.MedicationRemindNotifyBO;
import com.naiterui.ehp.bp.bo.data.remind.NotifyBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordScreenBO;
import com.naiterui.ehp.bp.bo.emr.RecordRecomIdBO;
import com.naiterui.ehp.bp.constants.PaQrCodeEnum;
import com.naiterui.ehp.bp.support.exception.BusinessException;

public interface IRemoter {
    /**
     * 获取病历的主诉既往史必填标识（在emr配置文件中,因为最早是入在emr中的）
     * IRemoter.getRequiredFlag()
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月29日
     * @since 1.0.0
     */
    Integer getRequiredFlag() throws BusinessException;

    /**
     * 根据推荐id列表获取病历id列表
     * IRemoter.getRecordIdListByRecomIdList()
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月30日
     * @since 1.0.0
     */
    List<RecordRecomIdBO> getRecordIdListByRecomIdList(String recomIds) throws BusinessException;


    /**
     * 获取通知的患者列表
     * IRemoter.getPatientDrung()
     *
     * @return
     *
     * @throws BusinessException
     * @Author YongYang
     * @Date 2018年3月28日
     * @since 1.0.0
     */
    MedicationRemindNotifyBO getPatientDrung(String notifyId) throws BusinessException;

    /**
     * 获取通知列表
     * IRemoter.getNotifyBOList()
     *
     * @param startTime
     * @param endTime
     *
     * @return
     *
     * @Author YongYang
     * @Date 2018年3月31日
     * @since 1.0.0
     */
    List<NotifyBO> getNotifyBOList(Long startTime, Long endTime) throws BusinessException;


    /**
     * 查询筛选条件
     * IRemoter.getScreenList()
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月1日
     * @since 1.0.0
     */
    List<MedicalRecordScreenBO> getScreenList(Long doctorId, Long patientId) throws BusinessException;

    /**
     * 提醒患者发送病历
     * IRemoter.remindPatinetSend()
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月1日
     * @since 1.0.0
     */
    void remindPatinetSend(Long patientId, Long doctorId) throws BusinessException;

    /**
     * 给医生增加标签
     * IRemoter.addDoctorLabel()
     *
     * @param doctorId
     * @param labelTypes
     *
     * @throws BusinessException
     * @Author gongbaoqiang
     * @Date 2018年8月8日
     * @since 3.1.0
     */
    void addDoctorLabel(Long doctorId, String labelTypes) throws BusinessException;


    /**
     * 判断是否本人
     * IRemoter.judgeOneself()
     *
     * @param patientId
     * @param name
     * @param gender
     * @param age
     * @param ageUnit
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年7月19日
     * @since 1.0.0
     */
    Integer judgeOneself(Long patientId, String name, Integer gender, Integer age, String ageUnit) throws BusinessException;

    /**
     * 获取二维码地址
     *
     * @param codeType 业务类型
     * @param doctorId 医生id
     *
     * @return
     */
    String getInviteCodeUrl(PaQrCodeEnum codeType, Long doctorId);

}
