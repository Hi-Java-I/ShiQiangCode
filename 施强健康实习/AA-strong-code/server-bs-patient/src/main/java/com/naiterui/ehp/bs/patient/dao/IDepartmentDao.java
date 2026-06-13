package com.naiterui.ehp.bs.patient.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.Department;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 科室信息持久化接口
 * @see IEntityDao

 * @version 2015年6月24日 上午10:40:53 by Amber
 */
public interface IDepartmentDao extends IEntityDao<Department,Integer> {

    /**
     * 获取所有二级科室
     * @return List<Department> <科室列表>
     * @History 2015年6月24日 下午4:51:46 by Amber
     */
    List<Department> getSecondLevelDepartment();

    /**
     * 获取所有一级科室（含子科室）
     * IDepartmentDao.getFirstLevelDepartment()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月10日 </P>
     * @return
     */
    List<Department> getAllDepartment();

    /**
     * 根据科室id查询科室基本信息
     * @param ids
     * @return
     */
    List<Department> getDepartmentList(String ids);
}
