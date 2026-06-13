package com.naiterui.ehp.bs.cms.modules.represent.service.impl;


import cn.strong.common.base.Result;
import cn.strong.erp.query.model.StaffVo;
import com.alibaba.fastjson.JSON;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.user.api.BsDataPermissionFacade;
import com.drstrong.health.user.vo.BsDataPermissionVO;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.feign.AssistantFeignClient;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.TimingCollectMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.TimingCollectService;
import com.naiterui.ehp.bs.cms.modules.represent.dto.MyAndManagementDepartmentDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IStaffFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.CMSMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.OrganizationMapper;
import com.naiterui.ehp.bs.cms.modules.represent.po.BsUserManageDeptPO;
import com.naiterui.ehp.bs.cms.modules.represent.po.RepresentDeptHistoryPO;
import com.naiterui.ehp.bs.cms.modules.represent.service.OrganizationService;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.represent.utils.DeptUtils;
import com.naiterui.ehp.bs.cms.modules.represent.utils.TitleUtils;
import com.naiterui.ehp.bs.cms.modules.represent.vo.*;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDeptService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/11/6
 * @Description:
 */
@Service
@Slf4j
public class OrganizationServiceImpl implements OrganizationService {

    @Autowired
    private OrganizationMapper organizationServiceMapper;
    @Autowired
    private CMSMapper cmsMapper;
    @Autowired
    private DeptMapper deptMapper;
    @Autowired
    private RepresentCommonService commonService;
    @Autowired
    private IDeptService deptService;
    @Autowired
    private AssistantFeignClient assistantFeignClient;
    @Autowired
    private TimingCollectMapper timingCollectMapper;
    @Autowired
    private TimingCollectService timingCollectService;
    @Autowired
    private IStaffFeignClient staffFeignClient;
    @Autowired
    private BsDataPermissionFacade bsDataPermissionFacade;


    @Override
    public List<Dept> getManagementDept() throws BusinessException{
        String erpId = UserUtils.getUser().getErpId();
        if (erpId == null) {
            throw new BusinessException("系统异常，请联系技术支持，异常原因：erp ID不存在");
        }
        //如果是超级管理员，返回所有数据
        if (commonService.getIsAdmin(erpId)) {
            return deptService.queryList();
        }
        //获取管辖部门
        List<Dept> managementDepartmentList = commonService.getManagementDept(erpId, 0).getManagementDepartmentList();
        if (CollectionUtils.isNotEmpty(managementDepartmentList)) {
            //转为树形结构
            managementDepartmentList = BaseTree.listToTree(managementDepartmentList);
        }
        return managementDepartmentList;
    }

    @Override
    public Page<RepresentInfoDTO> getRepresentInfoList(Integer pageNo, Integer pageSize, Long deptId, String userName, String erpId) throws BusinessException {
        //处理分页数据
        PageParamsVO pageParamsVO = new PageParamsVO();
        pageParamsVO.setPageNo(pageNo);
        pageParamsVO.setPageSize(pageSize);
        Set<Long> deptIdSet = new HashSet<>();
        String loginErpId = UserUtils.getUser().getErpId();
        if (loginErpId == null) {
            throw new BusinessException("系统异常，请联系技术支持，异常原因：erp ID不存在");
        }
//        //如果是超级管理员，返回所有数据
        if (deptId == null) {
            if (!commonService.getIsAdmin(loginErpId)) {
                //管辖部门
                MyAndManagementDepartmentDTO managementDept = commonService.getManagementDept(loginErpId, OtherContants.ORGANIZATION_ONLY_MANAGEMENT_DEPT);
                List<Dept> managementDepartmentList = managementDept.getManagementDepartmentList();
                deptIdSet = managementDepartmentList.stream().map(Dept::getId).collect(Collectors.toSet());

                if (CollectionUtils.isEmpty(deptIdSet)) {
                    return new Page<>();
                }
            }
        } else {
            deptIdSet.add(deptId);
        }

        QueryWrapper<RepresentInfoDTO> ew = buildRepresentInfoWrapper(deptIdSet, userName, erpId, 0);
        Page<RepresentInfoDTO> representInfoDTOPage = organizationServiceMapper.selectDeptRepresent(pageParamsVO.getPage(), ew);
        //根据职位id获取名字和按照职位排序
        representInfoDTOPage.setRecords(TitleUtils.handlerTitleIdToNameAndOrder(representInfoDTOPage.getRecords()));
        //根据部门查询其人员
        return representInfoDTOPage;

    }

    @Override
    public Boolean getIsBindDoctor(Long representId) {
        return organizationServiceMapper.selectIsBindDoctor(representId) != null;
    }

    @Override
    public void saveRepresentResigns(RepresentResignsVO representResigns) throws BusinessException {
        Long userId = UserUtils.getUser().getId();
        Long oldRepresentId = representResigns.getOldRepresentId();
        Long newRepresentId = representResigns.getNewRepresentId();

        if (newRepresentId != null && oldRepresentId == newRepresentId) {
            throw new BusinessException("换绑后的员工不能和换绑前相同");
        }
        //先判断代表是否存在（离职也是不存在）
        List<Long> representIdList = new ArrayList<>();
        representIdList.add(oldRepresentId);
        representIdList.add(newRepresentId);
        List<BsUserInfoVO> representInfoDTOList = organizationServiceMapper.selectRepresentInfoList(representIdList);
        if (CollectionUtils.isEmpty(representInfoDTOList.stream().filter(r -> r.getRepresentId().equals(oldRepresentId)).collect(Collectors.toList()))) {
            throw new BusinessException("换绑前的员工不存在，请刷新页面后重试");
        } else if (newRepresentId != null && CollectionUtils.isEmpty(representInfoDTOList.stream().filter(r -> r.getRepresentId().equals(newRepresentId)).collect(Collectors.toList()))) {
            throw new BusinessException("换绑后的员工不存在，请刷新页面后重试");
        }
        //代表没有绑定医生离职
        if (newRepresentId == null) {
            if (organizationServiceMapper.selectIsBindDoctor(oldRepresentId) != null) {
                throw new BusinessException("当前员工绑定有医生，请选择换绑的员工");
            }
            //离职
            BsUserInfoVO bsUserInfoVO = new BsUserInfoVO(oldRepresentId, userId.toString(), new Date());
            bsUserInfoVO.setAccountStatus(1);
            organizationServiceMapper.updateBsUserInfo(bsUserInfoVO);
        } else {
            //换绑之前执行汇总定时任务
//            timingCollectService.operationSummary(null,null);
//            timingCollectService.salesSummary(null,null);
            //查询之前代表绑定的医生Id
            Set<Long> doctorIdSet = organizationServiceMapper.selectRepresentDoctor(oldRepresentId);
            //换绑和离职
            representResigns(userId, oldRepresentId, newRepresentId,doctorIdSet);
            //修改三方聊天群组
            commonService.modifyIMGroup(ModifyClientVO.SELECT_REPRESENT, oldRepresentId, newRepresentId, doctorIdSet);
        }
        BsUserInfoVO bsUserInfoVO = organizationServiceMapper.selectBsUserInfo(null, oldRepresentId);
        assistantFeignClient.representResign(bsUserInfoVO.getErpId());
    }

    /**
     * 获取员工组织架构-员工信息
     *
     * @param deptIdSet
     * @param userName
     * @param erpId
     * @param accountStatus 账户状态0:正常，1:离职
     * @return
     */
    private QueryWrapper<RepresentInfoDTO> buildRepresentInfoWrapper(Set<Long> deptIdSet, String userName, String erpId, Integer accountStatus) {
        QueryWrapper<RepresentInfoDTO> entityWrapper = new QueryWrapper<>();
        entityWrapper.in(CollectionUtils.isNotEmpty(deptIdSet),"bui.department_id", deptIdSet);
        entityWrapper.like(StringUtils.isNotBlank(userName), "bui.user_name", userName);
        entityWrapper.eq(StringUtils.isNotBlank(erpId), "bui.erp_id", erpId);
        entityWrapper.eq(accountStatus != null, "bui.account_status", accountStatus);
        entityWrapper.isNotNull("bui.department_id");
        return entityWrapper;
    }

    /**
     * 代表离职（包含换绑、bs_user_info状态设置）
     *
     * @param userId
     * @param oldRepresentId
     * @param newRepresentId
     */
    @Override
    @DS(DsName.EHP)
    @Transactional(rollbackFor = Exception.class)
    public void representResigns(Long userId, Long oldRepresentId, Long newRepresentId, Set<Long> doctorIdSet) throws BusinessException {
        
        if (CollectionUtils.isNotEmpty(doctorIdSet)) {
            log.info("代表离职医生解绑,doctorIdSet:{},userId:{}", JSON.toJSONString(doctorIdSet),userId);
            //解除之前代表绑定的医生
            organizationServiceMapper.removeRepresentDoctorRelation(userId, doctorIdSet);
            //插入新的代表和医生的关系
            organizationServiceMapper.insertRepresentDoctor(userId, newRepresentId, doctorIdSet);
        }
        BsUserInfoVO bsUserInfoVO = new BsUserInfoVO(oldRepresentId, userId.toString(), new Date());
        bsUserInfoVO.setAccountStatus(1);
        //代表离职
        organizationServiceMapper.updateBsUserInfo(bsUserInfoVO);
        
    }

    @Override
    public MyAndManagementDepartmentDTO getMyAndBelongDepartment(String erpId) {
        return commonService.getManagementDept(erpId, 1);
    }

    @Override
    @DS(DsName.EHP)
    @Transactional(rollbackFor = Exception.class)
    public void modifyRepresentInfo(ModifyRepresentInfoVO modifyRepresentInfo) throws BusinessException {
        Long userId = UserUtils.getUser().getId();
        Long representId = modifyRepresentInfo.getRepresentId();
        Long myDepartmentId = modifyRepresentInfo.getMyDepartmentId();
        Long userTitleId = modifyRepresentInfo.getUserTitleId();
        BsUserInfoVO bsUserInfoVO = new BsUserInfoVO(representId, userId.toString(), new Date());
        if (myDepartmentId != null) {
            bsUserInfoVO.setDepartmentId(myDepartmentId);
        }else{
            BsUserInfoVO existBsUserInfoVO = organizationServiceMapper.selectBsUserInfo(null, representId);
            if(existBsUserInfoVO != null && existBsUserInfoVO.getDepartmentId() == null){
                throw new BusinessException("所属部门不能为空");
            }
        }
        if (userTitleId != null) {
            bsUserInfoVO.setTitleId(userTitleId);
        }
        //更新代表部门和职位
        organizationServiceMapper.updateBsUserInfo(bsUserInfoVO);
    }

    @DS(DsName.CMS)
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void modifyCmsUserDept(ModifyRepresentInfoVO modifyRepresentInfo) {
        Set<Long> newManagementDepartmentIdSet = modifyRepresentInfo.getManagementDepartmentIdList();
        //预防没部门下面逻辑报错
        if (CollectionUtils.isEmpty(newManagementDepartmentIdSet)) {
            newManagementDepartmentIdSet = new HashSet<>();
        }
        String erpId = modifyRepresentInfo.getErpId();
        Long userId = UserUtils.getUser().getId();
        BsUserManageDeptPO bsUserManageDeptPO = new BsUserManageDeptPO();
        bsUserManageDeptPO.setErpId(erpId);
        //移除所有部门
        cmsMapper.deleteAllRepresentManagementDept(userId, erpId);
        if (CollectionUtils.isNotEmpty(newManagementDepartmentIdSet)) {
            //获取部门信息
            List<Dept> deptList = deptMapper.getByIds(newManagementDepartmentIdSet);
            //直属部门
            Set<Long> departmentDirectlyUnderSet = DeptUtils.getDepartmentDirectlyUnder(newManagementDepartmentIdSet);
            log.debug("departmentDirectlyUnderSet:{}", JSON.toJSONString(departmentDirectlyUnderSet));
            log.debug("deptList:{}", JSON.toJSONString(deptList));
            deptList.forEach(d -> {
                if (departmentDirectlyUnderSet.contains(d.getId())) {
                    d.setDeptDirectlyUnderStatus(OtherContants.YES);
                }
            });
            //新增代表管辖部门
            cmsMapper.insertRepresentManagementDept(userId, erpId, deptList);
        }
        Long myDepartmentId = modifyRepresentInfo.getMyDepartmentId();
        if (myDepartmentId != null) {
            //代表原归属部门
            Long oldDeptId = cmsMapper.selectUserDept(erpId);
            if (oldDeptId == null || !oldDeptId.equals(myDepartmentId)) {
                //更新CMS代表部门
                cmsMapper.updateUserDept(userId, myDepartmentId, erpId);
                RepresentDeptHistoryPO po = new RepresentDeptHistoryPO();
                po.setDeptId(myDepartmentId);
                po.setErpId(erpId);
                po.setCreatedBy(String.valueOf(userId));
                //记录更新历史
                cmsMapper.saveRepresentDeptHistory(po);
            }
        }
    }

    @DS(DsName.EHP)
    @Override
    public void updateCollectDataDept(ModifyRepresentInfoVO modifyRepresentInfo) {
        String erpId = modifyRepresentInfo.getErpId();
        Long departmentId = modifyRepresentInfo.getMyDepartmentId();
        timingCollectMapper.updateOperationsDeptIdByErpId(departmentId,erpId);
        timingCollectMapper.updateEmployeeDeptIdByErpId(departmentId,erpId);
    }

    @Override
    public Boolean getIsGrassrootsEmployee(String erpId) {
        BsUserManageDeptPO bsUserManageDeptPO = new BsUserManageDeptPO();
        bsUserManageDeptPO.setErpId(erpId);
        Set<Long> managementDeptSet = cmsMapper.selectManagementDeptIdSet(bsUserManageDeptPO);
        return CollectionUtils.isEmpty(managementDeptSet);
    }

    /**
     * 查询组织架构列表
     * @param pageSize
     * @param pageCount
     * @param staffSn
     * @param trueName
     * @return
     */
    @Override
    public Page<RepresentInfoDTO> staffInfoQuery(Integer pageSize, Integer pageCount, String staffSn, String trueName) {
        PageParamsVO pageParamsVO = new PageParamsVO();
        pageParamsVO.setPageNo(pageCount);
        pageParamsVO.setPageSize(pageSize);
        QueryWrapper<RepresentInfoDTO> ew = buildRepresentInfoWrapper(null, trueName.trim(), staffSn.trim(), 0);
        Page<RepresentInfoDTO> representInfoDTOPage = organizationServiceMapper.selectDeptRepresent(pageParamsVO.getPage(), ew);
        List<String> erpList = representInfoDTOPage.getRecords().stream().map(RepresentInfoDTO::getErpId).collect(Collectors.toList());
        if (erpList.size() == 0){
            return representInfoDTOPage;
        }
        Result<List<cn.strong.erp.query.model.StaffVo>> listResult = staffFeignClient.baseInfoList(erpList);
        representInfoDTOPage.getRecords().stream().forEach(e->{
            for (StaffVo staffVo:listResult.getData()){
                if (e.getErpId().equals(staffVo.getStaffSn())){
                    e.setDptName(staffVo.getDptName());
                    e.setStuffState(staffVo.getStuffState());
                    e.setJobName(staffVo.getJobName());
                }
            }
        });
        return representInfoDTOPage;
    }

    /**
     * 查询员工明细
     * @param staffSn
     * @return
     */
    @Override
    public ErpStaffDetailVo staffDetailInfo(String staffSn) {
        ErpStaffDetailVo erpStaffDetailVo = staffFeignClient.staffDetailInfo(staffSn).getData();
        BsUserInfoVO bsUserInfoVO = organizationServiceMapper.selectBsUserInfo(staffSn,null);
        if (erpStaffDetailVo !=null){
            erpStaffDetailVo.setRepresentId( bsUserInfoVO.getRepresentId());
        }else {
            erpStaffDetailVo = new ErpStaffDetailVo();
            erpStaffDetailVo.setRepresentId(bsUserInfoVO.getRepresentId());
            erpStaffDetailVo.setTrueName(bsUserInfoVO.getUserName());
            erpStaffDetailVo.setStaffSn(bsUserInfoVO.getErpId());
        }

        BsDataPermissionVO result = bsDataPermissionFacade.selectByErpId(staffSn).getData();
        // 新增权限部门信息
        erpStaffDetailVo.setDeptIds(Optional.ofNullable(result).map(BsDataPermissionVO::getDeptIds).orElse(new LinkedList<>()));
        return erpStaffDetailVo;
    }

}