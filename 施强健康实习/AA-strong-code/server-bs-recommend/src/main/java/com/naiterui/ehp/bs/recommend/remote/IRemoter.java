package com.naiterui.ehp.bs.recommend.remote;

import com.naiterui.ehp.bp.bo.cms.DrRecordAuthorityBO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.vo.dto.IMRecomSendDTO;
import com.naiterui.ehp.bs.recommend.vo.dto.IMSendResultDTO;

import java.util.Date;

public interface IRemoter {

    /**
     * 推荐用药获取用户信息
     *
     * @param doctorId      医生ID
     * @param patientId     患者ID
     * @param fetchNickname 是否获取昵称，true获取 ， false不获取。默认true
     *
     * @return
     *
     * @throws BusinessException
     * @Description 医生+患者
     * @author wangchuan
     * @Date 2017年8月3日
     * @since V2.9.0
     */
    RecomUserInfoBO getUserInfo(Long doctorId, Long patientId, boolean... fetchNickname) throws BusinessException;

    /**
     * 发送IM推药消息
     * IRemoter.sendRecomMessage()
     *
     * @param recomSendDTO
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */
    IMSendResultDTO sendRecomMessage(IMRecomSendDTO recomSendDTO) throws BusinessException;

    /**
     * 更新医生会话推药标识
     * IRemoter.updateConsultSessionRecomFlag()
     *
     * @param consultSessionId
     *
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */
    void updateConsultSessionRecomFlag(Long consultSessionId) throws BusinessException;

    /*
     * ============================B2C服务相关=================================
     */

    /**
     * 根据医生id获取提醒备案推药权限
     * IRemoter.getRecordInfoByDoctorId()
     *
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     * @Date 2018年3月29日
     * @since 2.16
     */
    DrRecordAuthorityBO getRecordInfoByDoctorId(Long doctorId) throws BusinessException;

    /**
     * 检查指定时间段内是否有诊疗记录
     * IRemoter.checkRevisitNotice()
     *
     * @param doctorId
     * @param patientId
     * @param startDate
     * @param endDate
     *
     * @return
     *
     * @throws BusinessException
     * @Date 2018年6月28日
     * @since 2.19
     */
    boolean checkRevisitNotice(Long doctorId, Long patientId, Date startDate, Date endDate) throws BusinessException;

}
