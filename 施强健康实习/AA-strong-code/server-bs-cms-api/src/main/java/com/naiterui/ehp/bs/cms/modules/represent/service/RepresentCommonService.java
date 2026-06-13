package com.naiterui.ehp.bs.cms.modules.represent.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.represent.dto.ClientInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.MyAndManagementDepartmentDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.SearchDeptDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.SearchRepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.po.RepresentDeptHistoryPO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.ModifyClientVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.UserTitle;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/7
 * @Description:
 */
public interface RepresentCommonService {
    /**
     * 获取是否是管理员
     */
    Boolean getIsAdmin(String erpId);

    /**
     *  获取其管理部门
     * @param erpId
     * @param type
     * @return
     */
    MyAndManagementDepartmentDTO getManagementDept(String erpId,Integer type);

    /**
     * 获取直属部门
     * @param erpId
     * @return
     */
    List<Dept> getDeptDirectlyUnder(String erpId);
    
    /**
     * 获取员工客户
     * @param representId
     * @param pageNo
     * @param pageSize
     */
    Page<ClientInfoDTO> getRepresentClient(Long representId, Integer pageNo, Integer pageSize);
    
    /**
     * 根据代表姓名或编号搜索代表
     * @param key
     */
    List<SearchRepresentInfoDTO> searchRepresentInfoList(String key);
    
    /**
     * 根据部门名字搜索部门
     * @param key
     */
    List<SearchDeptDTO> searchDeptInfoList(String key);

    /**
     * 校验绑定关系是否在审批中
     * @param modifyClient
     */
    String checkBindIsApproval(ModifyClientVO modifyClient);

    /**
     * 换绑保存
     * @param modifyClient
     */
    void modifyClient(ModifyClientVO modifyClient) throws BusinessException;

    /**
     * 换绑保存
     * @param bindCheck
     * @param oldRepresentId
     * @param newRepresentId
     * @param doctorIdSet
     * @throws BusinessException
     */
    void modifyIMGroup(String bindCheck, Long oldRepresentId, Long newRepresentId, Set<Long> doctorIdSet) throws BusinessException;

    /**
     * 获取员工所有职位
     */
    List<UserTitle> getAllUserTitle();
    
    /**
     * 初始化部门
     */
    void initDept() throws FileNotFoundException;

    /**
     * 保存部门修改历史记录
     * @param po
     */
    void saveRepresentDeptHistory(RepresentDeptHistoryPO po);

    /**
     * 换绑退团
     */
    void exitGroup(ModifyClientVO modifyClientVO) throws BusinessException;
}