package com.naiterui.ehp.bs.patient.service;

import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bp.domain.charge.DrServiceItems;

/**
 * 医生开启的收费项目service层接口
 * @author xuchong
 * @since 1.0.0
 */
public interface IDrServiceItemService {
    /**
     * 获取医生已开通收费项目
     * IDrServiceItemDao.getDoctorChargeItems()
     * @Author xuchong
     * @Date 2016年8月10日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    DrServiceItems getDoctorChargeItems(Long doctorId);

    /**
     * 获取医生id列表获取医生开通服务信息
     * IDrServiceItemService.getDoctorChargeItems()
     * @Author xuchong
     * @Date 2016年12月20日
     * @since 1.0.0
     * @param doctorIdList
     * @return
     */
    Map<Long, DrServiceItems> getDoctorChargeItemsMap(List<Long> doctorIdList);
}
