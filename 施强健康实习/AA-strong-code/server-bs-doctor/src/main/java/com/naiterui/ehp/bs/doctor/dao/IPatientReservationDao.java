package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.PatientReservation;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;

public interface IPatientReservationDao extends IEntityDao<PatientReservation, Long> {

    /**
     * 通过医生ID获取视频预约列表
     * @param doctorId 医生ID
     * @param status 状态 0可接通 1已结束
     * @param page 页数
     * @param num 每页显示多少条
     * @return
     */
    Page<PatientReservation> getPageByDoctorId(Long doctorId, int status, int page, int num);

    /**
     * 加锁获取数据
     * @param id
     * @return
     */
    PatientReservation getByLock(long id);

    /**
     * 获取医生指定时间范围内订单信息
     * IPatientReservationDao.getRecentlyWeekReservations()
     * @Author Amber
     * @Date 2016年8月1日
     * @since 1.0.0
     * @param doctorId
     * @param fromDay
     * @param endDay
     * @param status
     * @return
     */
    List<PatientReservation> getRecentlyWeekReservations(Long doctorId, long fromDay, long endDay, Integer... status);

}
