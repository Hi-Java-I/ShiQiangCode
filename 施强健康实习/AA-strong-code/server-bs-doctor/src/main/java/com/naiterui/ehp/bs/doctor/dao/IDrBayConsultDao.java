package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.DrBayConsult;
import com.naiterui.common.repository.hibernate.IEntityDao;


public interface IDrBayConsultDao extends IEntityDao<DrBayConsult, Long> {

    List getlistByDoctorId(long doctorId);

    DrBayConsult getDrBayConsultByDoctorIdAndWeekIndex(long doctorId, int weekIndex);
    
    /**
     * <根据医生id，查询医生大白工作时间>
     *
     * @param doctorId
     * @return List<DrBayConsult> <返回值描述>
     * @Throws 异常信息
     * @History 2015年7月5日 下午9:47:04 by chenlin
     */
    List<DrBayConsult> getDoctorBayConsults(Long doctorId);
    
    /**
     * 
     * <批量初始化医生大白工作时间>
     * 
     * @param doctorId 医生id
     * @param week 周期(1,2,3,4,5,6,0)
     * @param everyTime  每天工作时间  void <返回值描述>
     * @Throws 异常信息
     * @History 2015年7月6日 下午9:12:51 by chenlin
     */
    void saveBatch(Long doctorId, String week, String everyTime);
    
}