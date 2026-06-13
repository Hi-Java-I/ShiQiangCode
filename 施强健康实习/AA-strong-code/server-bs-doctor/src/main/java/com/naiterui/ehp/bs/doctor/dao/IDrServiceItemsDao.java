package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.charge.DrServiceItems;
import com.naiterui.common.repository.page.Page;

/**
 * 医生开启的收费项目持久层接口
 * @author Amber
 * @since 1.0.0
 */
public interface IDrServiceItemsDao {
    /**
     * 保存或更新收费项目
     * IDrChargeItemsDao.saveOrUpdate()
     * @Author Amber
     * @Date 2016年7月28日
     * @since 1.0.0
     * @param drChargeItems
     */
    void saveOrUpdate(DrServiceItems drChargeItems);

    /**
     * 获取医生已开通收费项目
     * IDrChargeItemsDao.getDoctorChargeItems()
     * @Author Amber
     * @Date 2016年7月28日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    DrServiceItems getDoctorChargeItems(Long doctorId);

    /**
     * 分页获取已开通视频服务的医生列表
     * IDrServiceItemsDao.getOpenVideoDoctors()
     * @Author Amber
     * @Date 2016年8月19日
     * @since 1.0.0
     * @param page
     * @param num
     * @return
     */
    Page<Long> getOpenVideoDoctors(int page, int num);
}
