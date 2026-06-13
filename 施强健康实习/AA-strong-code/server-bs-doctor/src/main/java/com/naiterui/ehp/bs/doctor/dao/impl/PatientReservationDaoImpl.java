package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PatientReservation;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.dao.IPatientReservationDao;

/**
 * @author 王泽浩
 */
@Repository
public class PatientReservationDaoImpl extends DefaultBaseDaoImpl<PatientReservation, Long> implements IPatientReservationDao {

    /**
     * 通过医生ID获取视频预约列表
     * @param doctorId 医生ID
     * @param status 状态 0可接通 1已结束
     * @param page 页数
     * @param num 每页显示多少条
     * @return
     */
    @Override
    public Page<PatientReservation> getPageByDoctorId(Long doctorId, int status, int page, int num) {
        // 取消（1：患者支付前取消 2：医生取消 3：未支付取消，4：未接通视频取消,5：患者支付后取消
        if (status == 0) {
            String hql = "FROM PatientReservation pr WHERE pr.doctorId = ? AND pr.status = 2 ORDER BY pr.startAt ASC";
            return super.pagedQuery(hql, page, num, doctorId);
        } else {
            String hql = "FROM PatientReservation pr WHERE (pr.doctorId = ? AND pr.status = 4) OR (pr.doctorId = ? AND pr.status = 3 AND pr.cancelType IN (2,4,5,6,7)) ORDER BY pr.startAt DESC";
            return super.pagedQuery(hql, page, num, doctorId, doctorId);
        }

    }

    @Override
    public PatientReservation getByLock(long id) {
        String hql = "FROM PatientReservation pr WHERE pr.id = ?";
        List<PatientReservation> byLock = super.findByLock(hql, id);
        if (byLock == null) {
            return null;
        } else {
            return byLock.isEmpty() ? null : byLock.get(0);
        }
    }

    @Override
    public List<PatientReservation> getRecentlyWeekReservations(Long doctorId, long fromDay, long endDay, Integer... status) {
        String hql = "FROM PatientReservation pr WHERE pr.doctorId = ? AND startAt >= ? AND startAt < ?";
        if (status != null) {
            hql += " and status in (" + Arrays.toString(status).replace("[", "").replace("]", "") + ")";
        }
        return this.find(hql, doctorId, fromDay, endDay);
    }

}
