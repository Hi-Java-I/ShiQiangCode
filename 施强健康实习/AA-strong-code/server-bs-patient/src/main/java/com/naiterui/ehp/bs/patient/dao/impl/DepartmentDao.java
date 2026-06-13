package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.Department;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDepartmentDao;

/**
 * 科室信息持久化实现
 * @see DefaultBaseDaoImpl、IDepartmentDao

 * @version 2015年6月24日 上午10:43:24 by Amber
 */
@Repository
public class DepartmentDao extends DefaultBaseDaoImpl<Department,Integer> implements IDepartmentDao {

    @Override
    public List<Department> getSecondLevelDepartment() {
        String hql = "from Department where parentId != 0 and available = ?";
        List<Department> results = super.find(hql, new Object[] { true });
        return results;
    }

    @Override
    public List<Department> getAllDepartment() {
        String hql = "from Department where available = ?";
        List<Department> results = super.find(hql, new Object[] { true });
        return results;
    }

    /**
     * 根据科室id查询科室基本信息
     * @param ids
     * @return
     */
    @Override
    public List<Department> getDepartmentList(String ids) {
        String hql = "from Department where id IN (" + ids + ") and available = ?";
        List<Department> results = super.find(hql, new Object[] { true });
        return results;
    }

}
