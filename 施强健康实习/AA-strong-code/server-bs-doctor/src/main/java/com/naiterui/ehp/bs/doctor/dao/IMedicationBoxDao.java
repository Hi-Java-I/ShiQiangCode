package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bp.domain.MedicationBox;

import java.util.List;
import java.util.Map;

public interface IMedicationBoxDao extends IEntityDao<MedicationBox, Long> {

    /**
     * <根据医生ID获取药箱>
     * @param doctorId
     * @return List<MedicationBox> <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-23 下午4:18:32 by guoyongxiang
     */
    List<MedicationBox> getMedicationBoxByDr(Long doctorId);

    /**
     * <根据医生ID获取药箱限制返回>
     * @param doctorId
     * @return List<MedicationBox> <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-23 下午4:18:32 by guoyongxiang
     */
    List<MedicationBox> getMedicationBoxByDr(Long doctorId, int limit);

    /**
     * 根据医生ID和skuid获取常用药箱记录
     */
    MedicationBox getMedicationBoxByDrPid(Long doctorId, Long skuId);

    /**
     * <根据商品ID查询药箱记录数>
     * @param pid
     * @return MedicationBox <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-25 下午6:06:38 by guoyongxiang
     */
    long getMedicationCountByPid(Long pid);

    /**
     * <根据医生获取收藏状态>
     * @param doctorId
     * @return Map<Long,Boolean> <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-25 下午5:57:07 by guoyongxiang
     */
    Map<String, Boolean> getMedicationAddedBoolNew(Long doctorId);

    Map<Long, Boolean> getMedicationAddedBool(Long doctorId);

    /**
     * IMedicationBoxDao.getMeidcationByPageOffSet()
     * @Author lichaopi
     * @Date 2018年1月4日
     * @since 1.0.0
     * @return
     */
    Page<MedicationBox> getMeidcationByPageOffSet(Long doctorId, PageParamVO pageVO);

}