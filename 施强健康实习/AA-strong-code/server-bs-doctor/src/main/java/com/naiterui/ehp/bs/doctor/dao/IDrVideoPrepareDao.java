package com.naiterui.ehp.bs.doctor.dao;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bp.domain.video.DrVideoPrepareReserve;
import com.naiterui.common.repository.page.Page;

/**
 * 医生出诊信息预备数据，持久层接口
 * @author Amber
 * @since 1.0.0
 */
public interface IDrVideoPrepareDao {
    /**
     * 更新或保存预备数据
     * IDrVideoPrepareReserveDao.saveOrUpdate()
     * @Author Amber
     * @Date 2016年8月6日
     * @since 1.0.0
     * @param videoPrepareReserve
     */
    void saveOrUpdate(DrVideoPrepareReserve videoPrepareReserve);

    /**
     * 移除所有过期数据
     * IDrVideoPrepareDao.removeVideoPrepares()
     * @Author Amber
     * @Date 2016年8月6日
     * @since 1.0.0
     * @param calendar
     */
    void removeVideoPrepares(Calendar calendar);

    /**
     * 获取医生预备数据
     * IDrVideoPrepareDao.getDrPrepareInfoByDay()
     * @Author Amber
     * @Date 2016年8月9日
     * @since 1.0.0
     * @param doctorId
     * @param day
     * @return
     */
    DrVideoPrepareReserve getDrPrepareInfoByDay(Long doctorId, Date day);

    /**
     * 删除某医生所有的预备数据
     * IDrVideoPrepareDao.removeDrVideoPrepare()
     * @Author Amber
     * @Date 2016年8月10日
     * @since 1.0.0
     * @param doctorId
     */
    void removeDrVideoPrepare(Long doctorId);

    /**
     * 分页获取备份数据
     * IDrVideoPrepareDao.getPreparesByPage()
     * @Author Amber
     * @Date 2016年8月14日
     * @since 1.0.0
     * @param day yyyy-MM-dd 00：00：00
     * @param page
     * @param num
     * @return
     */
    Page<DrVideoPrepareReserve> getPreparesByPage(Date day, int page, int num);

    /**
     * 获取医生指定日期预备数据
     * IDrVideoPrepareDao.getPreparesMap()
     * @Author Amber
     * @Date 2016年8月19日
     * @since 1.0.0
     * @param doctorIds
     * @param calendar
     * @return
     */
    Map<Long, DrVideoPrepareReserve> getPreparesMap(List<Long> doctorIds, Calendar calendar);

    /**
     * 批量插入
     * IDrVideoPrepareDao.saveAll()
     * @Author Amber
     * @Date 2016年8月19日
     * @since 1.0.0
     * @param saveObjects
     */
    void saveAll(List<Object[]> saveObjects);

    /**
     * 批量更新
     * IDrVideoPrepareDao.updateAll()
     * @Author Amber
     * @Date 2016年8月19日
     * @since 1.0.0
     * @param updateObjects
     */
    void updateAll(List<Object[]> updateObjects);

}
