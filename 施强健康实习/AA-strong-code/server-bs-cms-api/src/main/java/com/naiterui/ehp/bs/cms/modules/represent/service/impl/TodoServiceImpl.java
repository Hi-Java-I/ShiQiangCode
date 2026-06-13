package com.naiterui.ehp.bs.cms.modules.represent.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.CMSMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.OrganizationMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.TodoMapper;
import com.naiterui.ehp.bs.cms.modules.represent.service.TodoService;
import com.naiterui.ehp.bs.cms.modules.represent.utils.TitleUtils;
import com.naiterui.ehp.bs.cms.modules.represent.vo.BsUserInfoVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.SaveRepresentDeptVO;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/10
 * @Description:
 */
@Service
public class TodoServiceImpl implements TodoService {

    @Autowired
    private TodoMapper todoMapper;
    @Autowired
    private DeptMapper deptMapper;
    @Autowired
    private CMSMapper cmsMapper;
    @Autowired
    private OrganizationMapper organizationMapper;

    @Override
    public Page<RepresentInfoDTO> getTodoRepresent(Integer pageNo, Integer pageSize, String searchKey) {
        //处理分页数据
        PageParamsVO pageParamsVO = new PageParamsVO();
        pageParamsVO.setPageNo(pageNo);
        pageParamsVO.setPageSize(pageSize);
        if(StringUtils.isBlank(searchKey)){
            searchKey = null;
        }
        //获取所有未有部门的代表
        Page<RepresentInfoDTO> representInfoDTOPage = todoMapper.selectTodoRepresentListPage(pageParamsVO.getPage(), null,searchKey);
        return representInfoDTOPage;
    }

    @Override
    public void saveRepresentDept(SaveRepresentDeptVO saveRepresentDept) throws BusinessException {
        JwtUser user = UserUtils.getUser();
        Long userId = user.getId();
        Long representId = saveRepresentDept.getRepresentId();
        Long myDepartmentId = saveRepresentDept.getMyDepartmentId();
        String erpId = saveRepresentDept.getErpId();
        if (todoMapper.selectTodoRepresentListById(representId) == null) {
            throw new BusinessException("该员工已经添加过架构，请刷新页面");
        }
        //更新员工所属部门
        BsUserInfoVO bsUserInfoVO = new BsUserInfoVO(representId, userId.toString(), new Date());
        bsUserInfoVO.setDepartmentId(myDepartmentId);
        organizationMapper.updateBsUserInfo(bsUserInfoVO);

        //设置管辖的部门
        Set<Long> departmentIdList = saveRepresentDept.getManagementDepartmentIdList();
        if(CollectionUtils.isNotEmpty(departmentIdList)){
            //获取部门信息
            List<Dept> deptList = deptMapper.getByIds(departmentIdList);
            //插入员工管辖部门
            cmsMapper.insertRepresentManagementDept(userId, erpId, deptList);
        }
    }
}