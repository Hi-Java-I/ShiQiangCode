package com.naiterui.ehp.bs.cms.modules.common.mapper;

import java.util.List;
import java.util.Set;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.common.entity.Department;
import com.naiterui.ehp.bs.cms.modules.survey.vo.DepartmentVO;
import org.springframework.transaction.annotation.Transactional;

/**
 * <pre>
 * 科室持久层
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午6:11
 * @since 1.0.0
 */
@DS(DsName.EHP)
public interface DepartmentMapper extends BaseMapper<Department> {

    @Transactional(readOnly = true)
    public List<Department> findAll();

    @Transactional(readOnly = true)
    List<DepartmentVO> findByIds(@Param("departmentIds") Set<Integer> departmentIds);

    Set<Long> findIdsByParentId(@Param("parentId")Long parentId);
    
}
