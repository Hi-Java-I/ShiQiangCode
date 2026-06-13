package com.naiterui.ehp.bs.cms.modules.represent.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.ChildDeptHasRespresent;
import com.naiterui.ehp.bs.cms.modules.represent.dto.ClientInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.po.BsUserManageDeptPO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.BsUserInfoVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/7
 * @Description:
 */
@DS(DsName.EHP)
public interface RepresentCommonMapper {

    /**
     * 是否是管理员
     * @param erpId
     * @return
     */
    @Transactional(readOnly = true)
    Long selectIsAdmin(@Param("erpId") String erpId);
    
    /**
     * 根据ERPId或者人名搜索代表Id
     * @param erpId
     * @return
     */
    @Transactional(readOnly = true)
    Set<String> selectSelfManagementUser(@Param("deptIdSet") Set<Long> deptIdSet, @Param("userName") String userName);
    
    /**
     * 根据父级部门Id查询管辖部门
     * @param deptParentIds
     * @return
     */
    @Transactional(readOnly = true)
    List<BsUserManageDeptPO> selectSelfManagementDeptByParents(@Param("deptParentIds") Set<Long> deptParentIds);

    /**
     * 获取代表客户信息
     * @param page
     * @param representId
     * @return
     */
    @Transactional(readOnly = true)
    Page<ClientInfoDTO> getRepresentClient(@Param("page") IPage<ClientInfoDTO> page,@Param("representId") Long representId);

    /**
     * 姓名模糊搜索或者编号精确搜索代表
     * @param key
     * @return
     */
    @Transactional(readOnly = true)
    List<RepresentInfoDTO> searchRepresentInfoList(@Param("key") String key);

    /**
     * 获取部门下的代表
     * @return
     */
    @Transactional(readOnly = true)
    List<RepresentInfoDTO> selectDeptReprsent(@Param("deptIdList") Set<Long> deptIdList);

    /**
     * 父级部门下是否有人
     * @param deptIds
     * @return
     */
    @Transactional(readOnly = true)
    List<ChildDeptHasRespresent> selectDeptHasRepresent(@Param("deptIds")Set<Long> deptIds);

    /**
     * 获取所有代表
     * @return
     */
    @Transactional(readOnly = true)
    List<BsUserInfoVO> selectAllRepresent();

    /**
     * 更新代表信息
     * @param updateBsUserInfoList
     */
    void updateBsUserInfoList(@Param("list") List<BsUserInfoVO> updateBsUserInfoList);

    /**
     * 更新离职员工信息
     * @param bsUserInfoVOList
     */
    void updateUserState(@Param("list") List<BsUserInfoVO> bsUserInfoVOList);
}