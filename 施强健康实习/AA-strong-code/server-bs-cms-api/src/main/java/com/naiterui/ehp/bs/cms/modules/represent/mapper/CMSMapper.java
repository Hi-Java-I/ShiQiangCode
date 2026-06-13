package com.naiterui.ehp.bs.cms.modules.represent.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.represent.po.BsUserManageDeptPO;
import com.naiterui.ehp.bs.cms.modules.represent.po.RepresentDeptHistoryPO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.UserTitle;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/10
 * @Description:
 */
@DS(DsName.CMS)
public interface CMSMapper {
    
    /**
     * 根据部门Id 获取部门信息
     * @param deptIdList
     */
    List<Dept> getDept(@Param("deptIdList") List<Long> deptIdList);
    
    /**
     * 更新CMS代表部门
     * @param erpId
     * @return
     */
    void updateUserDept(@Param("userId") Long userId,@Param("deptId") Long myDepartmentId, @Param("erpId") String erpId);

    /**
     * 获取代表部门
     * @param erpId
     * @return
     */
    Long selectUserDept(@Param("erpId") String erpId);

    /**
     * 保存部门
     * @param deptNameList
     */
    void saveDeptNameList(@Param("deptNameList") List<String> deptNameList);

    /**
     * 删除不被管辖的部门
     * @param userId
     * @param removeOldDept
     */
    void deleteRepresentManagementDept(@Param("userId") Long userId,@Param("erpId") String erpId,@Param("removeOldDept") Set<Long> removeOldDept);
    
    /**
     * 删除代表所有管辖部门
     * @param userId
     * @param erpId
     */
    void deleteAllRepresentManagementDept(@Param("userId") Long userId,@Param("erpId") String erpId);
    
    /**
     * 更新部门父部门
     * @param userId
     * @param deptId
     * @param deptParentId
     */
    void updateRepresentManagementDeptParentId(@Param("userId") Long userId,@Param("deptId") Long deptId,@Param("deptParentId") Long deptParentId);

    /**
     * 插入员工管辖部门
     * @param userId
     * @param erpId
     * @param depts
     */
    void insertRepresentManagementDept(@Param("userId") Long userId,@Param("erpId") String erpId,@Param("depts") List<Dept> depts);

    /**
     * 插入员工管辖部门多代表
     * @param bsUserManageDeptList
     */
    void insertRepresentManagementDeptMany(@Param("bsUserManageDeptList") List<BsUserManageDeptPO> bsUserManageDeptList);

    /**
     * 查询所有代表职位
     *
     */
    List<UserTitle> selectAllUserTitle();

    /**
     * 查询管辖部门Id
     * @param bsUserManageDeptPO
     * @return
     */
    Set<Long> selectManagementDeptIdSet(@Param("mDept") BsUserManageDeptPO bsUserManageDeptPO);
    
    /**
     * 查询管辖部门Id
     * @param bsUserManageDeptPO
     * @return
     */
    List<Dept> selectManagementDept(@Param("mDept") BsUserManageDeptPO bsUserManageDeptPO);
    
    /**
     * 查询所有已经存在的管辖部门
     * @return
     */
    List<BsUserManageDeptPO> setAllRepresentManagementDept();

    /**
     * 保存代表部门变更
     * @param po
     */
    void saveRepresentDeptHistory(@Param("po") RepresentDeptHistoryPO po);
}