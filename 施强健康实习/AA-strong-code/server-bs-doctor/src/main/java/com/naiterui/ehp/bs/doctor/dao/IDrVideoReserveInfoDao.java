package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bp.domain.video.DrVideoReserveInfo;

/**
 * 医生最近7天视频预约设置以及已约信息持久层接口
 *
 * @author Amber
 * @since 1.0.0
 */
public interface IDrVideoReserveInfoDao {

    void saveOrUpdate(DrVideoReserveInfo drVideoReserveInfo);

    /**
     * 获取医生最近一周内预约信息列表(写库)
     * IDrVideoReserveInfoDao.getDoctorVideoReserveInfosFromWrite()
     *
     * @param doctorId
     *
     * @return
     *
     * @Author Gaoll
     * @Date 2016年8月22日
     * @since HZD-1.0.0
     */
    List<DrVideoReserveInfo> getDoctorVideoReserveInfosFromWrite(Long doctorId);

    /**
     * 取消某医生某个时间的预约
     *
     * @param id        预约Id
     * @param positions 时间位置
     */
    void updateCancelReservationById(long id, int positions);

    /**
     * 删除医生可预约时间信息记录
     * IDrVideoReserveInfoDao.deleteDrVideoReserveInfo()
     *
     * @param doctorId
     *
     * @Author Amber
     * @Date 2016年8月2日
     * @since 1.0.0
     */
    void deleteDrVideoReserveInfo(Long doctorId);

    /**
     * 获取医生某天的预约信息
     * IDrVideoReserveInfoDao.getDoctorVideoReserveInfo()
     *
     * @param doctorId
     * @param week
     *
     * @return
     *
     * @Author Amber
     * @Date 2016年8月3日
     * @since 1.0.0
     */
    DrVideoReserveInfo getDoctorVideoReserveInfo(Long doctorId, int week);

    /**
     * 获取医生某天的预约信息（加锁）
     * IDrVideoReserveInfoDao.getDoctorVideoReserveInfo()
     *
     * @param doctorId
     * @param week
     *
     * @return
     *
     * @Author Amber
     * @Date 2016年8月3日
     * @since 1.0.0
     */
    DrVideoReserveInfo getDoctorVideoReserveInfoByLock(Long doctorId, int week);

    /**
     * 获取医生当天视频服务时间信息
     * IDrVideoReserveInfoDao.getDrVideoReserveInfos()
     *
     * @param week
     * @param doctorIds
     *
     * @return
     *
     * @Author Amber
     * @Date 2016年8月14日
     * @since 1.0.0
     */
    Map<Long, DrVideoReserveInfo> getDrVideoReserveInfos(int week, List<Long> doctorIds);

    /**
     * 保存全部
     * IDrVideoReserveInfoDao.saveAll()
     *
     * @param saveObject
     *
     * @Author Amber
     * @Date 2016年8月14日
     * @since 1.0.0
     */
    void saveAll(List<Object[]> saveObject);

    /**
     * 更新全部
     * IDrVideoReserveInfoDao.updateAll()
     *
     * @param updateObjects
     *
     * @Author Amber
     * @Date 2016年8月14日
     * @since 1.0.0
     */
    void updateAll(List<Object[]> updateObjects);

}
