package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.Department;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IDepartmentDao extends IEntityDao<Department, Integer> {

    List<Department> getDepartmentList();

    List<Department> getDepartmentsByIds(List<Integer> ids);
}