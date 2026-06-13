package com.naiterui.ehp.bs.cms.modules.represent.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.represent.dto.MyAndManagementDepartmentDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ErpStaffDetailVo;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ErpStaffVo;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ModifyRepresentInfoVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentResignsVO;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;

import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/6
 * @Description:
 */
public interface OrganizationService {
    /**
     * 获取当前用户管辖的部门，包含直属下级和间接下级的所有部门
     */
    List<Dept> getManagementDept() throws BusinessException;
    /**
     * 获取直属于部门下的员工信息，且会根据userName和erpID进行过滤
     * @param pageNo
     * @param pageSize
     * @param deptId
     * @param userName
     * @param erpId
     */
    Page<RepresentInfoDTO> getRepresentInfoList(Integer pageNo, Integer pageSize, Long deptId, String userName, String erpId) throws BusinessException;

    /**
     * 判断代表是否有绑定的医生
     * @param representId
     * @return
     */
    Boolean getIsBindDoctor(Long representId);

    /**
     * 代表离职
     * @param representResigns
     */
    void saveRepresentResigns(RepresentResignsVO representResigns) throws BusinessException;

    /**
     * 代表换绑
     * @param userId
     * @param oldRepresentId
     * @param newRepresentId
     */
    void representResigns(Long userId, Long oldRepresentId,Long newRepresentId,Set<Long> doctorIdSet) throws BusinessException;

    /**
     * 获取所属部门和管辖部门
     * @param erpId
     * @return
     */
    MyAndManagementDepartmentDTO getMyAndBelongDepartment(String erpId);

    /**
     * 修改代表信息(不包括修改CMS库中USER的deparmentId值)
     * @param modifyRepresentInfo
     */
    void modifyRepresentInfo(ModifyRepresentInfoVO modifyRepresentInfo) throws BusinessException;
    
    /**
     * 修改CMS库中USER的deparmentId值
     * @param modifyRepresentInfo
     */
    void modifyCmsUserDept(ModifyRepresentInfoVO modifyRepresentInfo);
    
    /**
     * 修改数据统计中，此代表没有部门时候的数据
     * @param modifyRepresentInfo
     */
    void updateCollectDataDept(ModifyRepresentInfoVO modifyRepresentInfo);

    /**
     * 是否基层员工
     * erpId
     */
    Boolean getIsGrassrootsEmployee(String erpId);

    Page<RepresentInfoDTO> staffInfoQuery(Integer pageSize, Integer pageCount, String staffSn, String trueName);

    ErpStaffDetailVo staffDetailInfo(String staffSn);
}
