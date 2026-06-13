package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.cure.entity.Department;
import com.drstrong.health.cure.vo.dept.DepartmentCascadeVO;
import com.drstrong.health.cure.vo.dept.DepartmentCommonVO;

import java.util.List;

/**
 * <p>
 * 医生科室 服务类
 * </p>
 *
 * @author zkp
 * @since 2021-09-07
 */
public interface IDepartmentService extends IService<Department> {

    /**
     * 获取科室级联列表
     * @return
     */
    CommonResponse<List<DepartmentCascadeVO>> getDepartmentList();

    PageResult<DepartmentCommonVO> queryPage(String name, Integer id, Integer pageNum, Integer pageSize);

}
