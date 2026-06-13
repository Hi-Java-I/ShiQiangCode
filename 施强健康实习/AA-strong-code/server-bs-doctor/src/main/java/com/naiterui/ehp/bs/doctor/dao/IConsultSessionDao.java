package com.naiterui.ehp.bs.doctor.dao;

import java.util.Date;
import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bp.domain.ConsultSession;

/**
 * 会话信息表(IM会话冗余)Dao
 *
 * @since 2.0.0
 */
public interface IConsultSessionDao extends IEntityDao<ConsultSession, Long> {

    /**
     * 根据IM会话标志获取ConsultSession对象(加update锁)
     * IConsultSessionDao.getBySessionId()
     *
     * @param sessionId
     *
     * @return
     *
     * @Date 2016年1月15日
     * @since 2.0.0
     */
    ConsultSession getBySessionId(String sessionId);

    /**
     * 更新会话推药标记
     * IConsultSessionDao.updateSessionRecomFlag()
     *
     * @param id
     *
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */
    void updateSessionRecomFlag(Long id);

    /**
     * 获取医患之间的会话信息
     *
     * @param doctorId   医生ID
     * @param patientIds 患者ID集合
     * @param date       该日期之后
     *
     * @return 结果
     */
    List<ConsultSession> getConsultSession(Long doctorId, List<Long> patientIds, Date date);

    /**
     * 获取医患之间的会话信息
     *
     * @param dateGte
     * @param dateLt
     *
     * @return
     */
    List<ConsultSession> getConsultSession(Date dateGte, Date dateLt);


}
