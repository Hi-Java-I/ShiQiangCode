package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.video.DrVideoReserveInfo;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrVideoReserveInfoDao;

/**
 * 医生最近7天视频预约设置以及已约信息持久层实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class DrVideoReserveInfoDaoImpl extends DefaultBaseDaoImpl<DrVideoReserveInfo, Long> implements IDrVideoReserveInfoDao {

    @Override
    public void saveOrUpdate(DrVideoReserveInfo drVideoReserveInfo) {
        super.saveOrUpdate(drVideoReserveInfo);

    }

    @Override
    public List<DrVideoReserveInfo> getDoctorVideoReserveInfosFromWrite(Long doctorId) {
        String hql = "From DrVideoReserveInfo where doctorId=?";
        List<DrVideoReserveInfo> reserveInfos = this.find(hql, doctorId);
        return reserveInfos;
    }

    @Override
    public void deleteDrVideoReserveInfo(Long doctorId) {
        String sql = "delete from dr_video_reserve_info where doctor_id = " + doctorId;
        super.executeSQL(sql);
    }

    @Override
    public DrVideoReserveInfo getDoctorVideoReserveInfo(Long doctorId, int week) {
        String hql = "FROM DrVideoReserveInfo where doctorId = ? AND weekDay = ?";
        List<DrVideoReserveInfo> drVideoReserveInfos = this.find(hql, doctorId, week);
        return drVideoReserveInfos.size() == 0 ? null : drVideoReserveInfos.get(0);
    }

    @Override
    public DrVideoReserveInfo getDoctorVideoReserveInfoByLock(Long doctorId, int week) {
        DrVideoReserveInfo doctorVideoReserveInfo = this.getDoctorVideoReserveInfo(doctorId, week);
        if (doctorVideoReserveInfo == null) {
            return null;
        } else {
            String hql = "FROM DrVideoReserveInfo where id = ?";
            List<DrVideoReserveInfo> drVideoReserveInfos = super.findByLock(hql, doctorVideoReserveInfo.getId());
            return drVideoReserveInfos.size() == 0 ? null : drVideoReserveInfos.get(0);
        }
    }

    @Override
    public void updateCancelReservationById(long id, int positions) {
        String sql = "update dr_video_reserve_info set order_info = order_info & (~(1 << ?)) where id = ?";
        super.executeSQL(sql, positions, id);

    }

    @Override
    public Map<Long, DrVideoReserveInfo> getDrVideoReserveInfos(int week, List<Long> doctorIds) {
        Map<Long, DrVideoReserveInfo> reserveInfoMap = new HashMap<>();
        if (doctorIds != null && doctorIds.size() > 0) {
            String hql = "From DrVideoReserveInfo where weekDay = ? and doctorId in (" + doctorIds.toString().replace("[", "").replace("]", "") + ")";
            List<DrVideoReserveInfo> reserveInfos = this.find(hql, week);
            for (DrVideoReserveInfo reserveInfo : reserveInfos) {
                reserveInfoMap.put(reserveInfo.getDoctorId(), reserveInfo);
            }
        }
        return reserveInfoMap;
    }

    @Override
    public void saveAll(List<Object[]> saveObject) {
        String sql = "insert into dr_video_reserve_info (doctor_id,week_day,setting_info,order_info,created_at,changed_at) values (?,?,?,?,?,?)";
        super.batch(sql, saveObject);
    }

    @Override
    public void updateAll(List<Object[]> updateObjects) {
        String sql = "update dr_video_reserve_info set setting_info = ?, order_info = ?, changed_at = ? where id = ?";
        super.batch(sql, updateObjects);
    }
}
