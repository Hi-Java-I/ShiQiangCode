package com.naiterui.ehp.bs.cms.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * 部门管理
 */
public interface DeptMapper extends BaseMapper<Dept> {

    @Transactional(readOnly = true)
    Dept getById(@Param("id") Long id);

    /**
     * 根据Id获取部门信息
     * @param id
     * @return
     */
    @Transactional(readOnly = true)
    List<Dept> getByIds(@Param("ids") Set<Long> ids);

    /**
     * 查询子部门ID列表
     *
     * @param parentId 上级部门ID
     */
    @Transactional(readOnly = true)
    List<Long> queryDetpIdList(@Param("parentId") Long parentId);

    @Transactional(readOnly = true)
    List<Dept> getAllSelect();

    /**
     * 根据名字查部门
     * @param name
     * @return
     */
    @Transactional(readOnly = true)
    Long queryDetpIdByName(String name);

    /**
     * 查询部门下是否有子部门或者人
     *
     */
    @Transactional(readOnly = true)
    Dept hasDeptOrUser(@Param("deptId") Long deptId);

    /**
     * 更新部门信息
     * @param deptList
     */
    void updateDeptByIds(@Param("deptList") List<Dept> deptList);
}
