package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.domain.Department;
import com.naiterui.ehp.bs.doctor.vo.DepartmentCascadeVo;

import java.util.List;

public interface IDepartmentService {

    /**
     * 获取科室级联列表
     * @return
     */
    List<DepartmentCascadeVo> getCascadeDedepartmentList(List<Integer> departmentIds);

    /**
     * 根据部门id科室的名称
     * @param departmentId
     * @return Department
     */
    Department getDepartmentById(Integer departmentId);

    List<Department> getDepartmentByIds(List<Integer> departmentIds);
}