package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.VideoDuration;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IVideoDurationDao;

/**
 * Created by 王泽浩 on 16/7/27.
 */
@Repository
public class VideoDurationDaoimpl extends DefaultBaseDaoImpl<VideoDuration, Long> implements IVideoDurationDao {

    /**
     * 通过预约ID 获取视频列表,按时间排序
     * @param reservationId 预约ID
     * @return
     */
    @Override
    public List<VideoDuration> getByReservationId(Long reservationId) {
        String hql = "FROM VideoDuration vd WHERE vd.reservationId = ?";
        return super.find(hql, reservationId);
    }

    @Override
    public List<VideoDuration> getByReservationIdLT60(Long reservationId) {
        String hql = "FROM VideoDuration vd WHERE vd.reservationId = ? AND vd.duration < 60000";
        return super.find(hql, reservationId);
    }

    @Override
    public VideoDuration getLastVideoDuration(Long reservationId) {
        String hql = "FROM VideoDuration VD WHERE VD.reservationId = ? ORDER BY startTime DESC";
        List<VideoDuration> videoDurations = super.find(hql, reservationId);
        if (videoDurations != null && !videoDurations.isEmpty()) {
            return videoDurations.get(0);
        } else {
            return null;
        }
    }

    @Override
    public VideoDuration getByLock(Long id) {
        String hql = "FROM VideoDuration VD WHERE VD.id = ?";
        List<VideoDuration> videoDurations = super.findByLock(hql, id);
        if (videoDurations != null && !videoDurations.isEmpty()) {
            return videoDurations.get(0);
        } else {
            return null;
        }
    }
}
