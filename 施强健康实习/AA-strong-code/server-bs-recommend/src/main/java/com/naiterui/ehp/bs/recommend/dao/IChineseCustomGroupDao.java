/**
 * 
 */
package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomGroup;

import java.util.List;
import java.util.Set;

/**
 * 中药常用方分组表数据操作
 */
public interface IChineseCustomGroupDao extends IEntityDao<ChineseCustomGroup,Long> {

    /**
     * 根据医生ID和groupName查询中药常用方分组
     * @param doctorId
     * @param groupName
     * @return
     */
    ChineseCustomGroup findByDoctorIdAndGroupName(Long doctorId,String groupName);

    List<ChineseCustomGroup> list(Long doctorId);

    /**
     * 通过id查询分组
     * @param groupIds
     * @return
     */
    List<ChineseCustomGroup> listByGroupIds(Set<Long> groupIds);
}
