package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.ConsultSession;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;

/**
 * 问诊会话持久化接口
 * @author Amber
 * @since 1.0.0
 */
public interface IConsultSessionDao extends IEntityDao<ConsultSession,Long> {
    /**
     * 获取问诊会话实体
     * IConsultSessionDao.getConsultSession()
     * @Author Amber
     * @Date 2016年1月15日
     * @since 1.0.0
     * @param sessionId
     * @return
     */
    ConsultSession getConsultSession(Long sessionId);

    /**
     * 更新会话实体
     * IConsultSessionDao.saveOrUpdateConsultSession()
     * @Author Amber
     * @Date 2016年1月15日
     * @since 1.0.0
     * @param session
     */
    void saveOrUpdateConsultSession(ConsultSession session);

    /**
     * 分页获取患者的聊天会话列表
     * IConsultSessionDao.getConsultSessionPage()
     * @Author Amber
     * @Date 2016年1月15日
     * @since 1.0.0
     * @param patientId
     * @param page
     * @param num
     * @return
     */
    Page<ConsultSession> getConsultSessionPage(Long patientId, int page, int num);

    /**
     * 获取用户未结束的问诊数量
     * IConsultSessionDao.getNotEndConsult()
     * @Author Amber
     * @Date 2016年1月16日
     * @since 1.0.0
     * @param patientId
     * @return
     */
    int getNotEndConsult(Long patientId);

    /**
     * 根据账单获取会话记录
     * IConsultSessionDao.getConsultSessionByBill()
     * @Author Amber
     * @Date 2016年2月3日
     * @since 1.0.0
     * @param id
     * @return
     */
    ConsultSession getConsultSessionByBill(Long id);

    /**
     * 根据医生跟患者查询最后一个次会话
     * IConsultSessionDao.getLastConsultByPatientAndDoctor()
     * @Author xuchong
     * @Date 2016年7月29日
     * @since 1.0.0
     * @param patientId
     * @param doctorId
     * @return
     */
    ConsultSession getLastConsultByPatientAndDoctor(Long patientId, Long doctorId);

    /**
     * IConsultSessionDao.getConsultSessionBySessionId()
     * @Author Gaoll
     * @Date 2016年8月7日
     * @since HZD-1.0.0
     * @param sessionId
     * @return
     */
    ConsultSession getConsultSessionBySessionId(String sessionId);

}
