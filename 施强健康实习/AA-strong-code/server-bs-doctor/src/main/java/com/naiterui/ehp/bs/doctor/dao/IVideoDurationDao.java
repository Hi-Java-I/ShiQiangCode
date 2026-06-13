package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.VideoDuration;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * Created by 王泽浩 on 16/7/27.
 */
public interface IVideoDurationDao extends IEntityDao<VideoDuration, Long> {

    /**
     * 通过预约ID 获取视频列表,按时间排序
     * @param reservationId 预约ID
     * @return
     */
    List<VideoDuration> getByReservationId(Long reservationId);

    /**
     * 通过预约ID 获取视频列表,按时间排序
     * @param reservationId 预约ID
     * @return
     */
    List<VideoDuration> getByReservationIdLT60(Long reservationId);

    /**
     * 传入视频预约ID,查询出最后一次开启视频记录
     * @param reservationId 视频预约ID
     * @return 最后一条记录
     */
    VideoDuration getLastVideoDuration(Long reservationId);

    /**
     * 加锁拿数据
     * @param id
     * @return
     */
    VideoDuration getByLock(Long id);

}
