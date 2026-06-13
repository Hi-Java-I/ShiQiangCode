package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bp.domain.Medication;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IMedicationDao extends IEntityDao<Medication, Long> {

    /**
     * 
     * <根据药品ID列表查询药品添加数>
     *
     * @param id
     * @return List<Medication> <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-25 下午5:08:54 by guoyongxiang
     */
    Map<Long, Integer> getMedicationListToMap(List<Long> ids);

    /**
     * 获取药品列表
     * @Description
     * @author wangchuan
     * @Date 2017年8月3日
     * @since V2.9.0
     * @param ids
     * @return
     */
    List<Medication> getMedicationList(List<Long> ids);

    /**
     * 
     * <收藏数+1>
     *
     * @param pid void <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-25 下午5:35:46 by guoyongxiang
     */
    void addNum(Long pid);

    /**
     * 
     * <收藏数-1>
     *
     * @param pid void <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-25 下午5:35:46 by guoyongxiang
     */
    void minusNum(Long pid);
    
    /**
     * 
     * <获取收藏数>
     *
     * @param pid
     * @return int <返回值描述>
     * @Throws 异常信息
     * @History 2015-7-31 下午3:05:26 by guoyongxiang
     */
    int getAddNum(Long pid);

}