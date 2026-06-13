package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.education.EduAnalysis;
import com.naiterui.ehp.bp.domain.education.EduInfo;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IEduDao extends IEntityDao<EduAnalysis,Long> {

    /**
     * 医生发送的某篇宣教记录数
     * @param eduId 宣教Id
     * @param doctorId 医生id
     * @param messageId 消息ID
     * @return
     * @Throws 异常信息
     * @History 2017年3月30日 by wangchuan
     */
    EduAnalysis getEduAnalysis(Long eduId, Long doctorId, String messageId);

    /**
     * 根据id获取宣教
     * @param eduId 宣教id
     * @return
     * @Throws 异常信息
     * @History 2017年3月30日 by wangchuan
     */
    EduInfo getEduById(Long eduId);

}
