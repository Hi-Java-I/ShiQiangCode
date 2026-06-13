package com.naiterui.ehp.bs.cms.modules.app.service.impl;

import cn.strong.common.base.Result;
import cn.strong.erp.query.model.Department;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.app.dto.CooperationDeptHospitalDTO;
import com.naiterui.ehp.bs.cms.modules.app.entity.BsHospitalDept;
import com.naiterui.ehp.bs.cms.modules.app.mapper.BsHospitalDeptMapper;
import com.naiterui.ehp.bs.cms.modules.app.service.IBsHospitalDeptService;
import com.naiterui.ehp.bs.cms.modules.app.vo.BsHospitalDeptVO;
import com.naiterui.ehp.bs.cms.modules.app.vo.HospitalInfoVO;
import com.naiterui.ehp.bs.cms.modules.common.entity.Hospital;
import com.naiterui.ehp.bs.cms.modules.common.mapper.HospitalMapper;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IErpFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IStaffFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.vo.DeptInfoVO;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.UserMapper;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 66 医院 部门 关联表 服务实现类
 * </p>
 *
 * @author cf
 * @since 2022-09-20
 */
@Slf4j
@Service
public class BsHospitalDeptServiceImpl extends ServiceImpl<BsHospitalDeptMapper, BsHospitalDept> implements IBsHospitalDeptService {
    @Resource
    private BsHospitalDeptMapper bsHospitalDeptMapper;

    @Resource
    private HospitalMapper hospitalMapper;

    @Resource
    private IErpFeignClient erpFeignClient;

    @Autowired
    private IUserService iUserService;

    @Autowired
    private IStaffFeignClient staffFeignClient;

    @Override
    public CommonResponse<Void> add(BsHospitalDeptVO bsHospitalDeptVO) {
        Ensure.that(bsHospitalDeptVO.getDeptId()).isNotNull().orThrowBusinessException("部门id不得为空");
        Ensure.that(bsHospitalDeptVO.getHospitalId()).isNotNull().orThrowBusinessException("医院id不得为空");
        //校验是否已经存在数据
        LambdaQueryWrapper<BsHospitalDept> eq = Wrappers.<BsHospitalDept>lambdaQuery().eq(BsHospitalDept::getHospitalId, bsHospitalDeptVO.getHospitalId()).
               eq(BsHospitalDept::getDeleteFlag,0);
        BsHospitalDept one = bsHospitalDeptMapper.selectOne(eq);
        if(one !=null){
            return CommonResponse.fail("医院已被绑定");
        }

        BsHospitalDept bsHospitalDept = new BsHospitalDept();
        BeanUtils.copyProperties(bsHospitalDeptVO,bsHospitalDept);
        JwtUser user = UserUtils.getUser();
        bsHospitalDept.setCreatedBy(user.getId());
        bsHospitalDept.setChangedBy(user.getId());
        bsHospitalDeptMapper.insert(bsHospitalDept);
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Page<BsHospitalDeptVO>> list(BsHospitalDeptVO bsHospitalDeptVO) {
        Integer pageSize = bsHospitalDeptVO.getPageSize();
        Integer currPage = bsHospitalDeptVO.getCurrPage();

        if(pageSize==null||currPage ==null){
            return CommonResponse.fail("分页参数不得为空");
        }
        Page<BsHospitalDept> bsHospitalDeptPage = bsHospitalDeptMapper.selectPage(new Page<>(currPage, pageSize),
                Wrappers.lambdaQuery(BsHospitalDept.class).orderByDesc(BsHospitalDept::getChangedAt));
        List<BsHospitalDept> records = bsHospitalDeptPage.getRecords();
        Page<BsHospitalDeptVO> voPage = new Page<>();
        if(CollectionUtils.isNotEmpty(records)){
            List<BsHospitalDeptVO> deptVOS = new ArrayList<>();
            //获取最新医院字及数量
            List<Long> hospitalIds = records.stream().map(BsHospitalDept::getHospitalId).collect(Collectors.toList());
            List<HospitalInfoVO> hospitalInfoVOS = hospitalMapper.countByIds(hospitalIds);
            Map<Long, HospitalInfoVO> hospitalInfoMaps = hospitalInfoVOS.stream().collect(Collectors.toMap(HospitalInfoVO::getHospitalId, Function.identity()));

            //获取最新部门名字
            List<Long> deptIds = records.stream().map(BsHospitalDept::getDeptId).collect(Collectors.toList());
            cn.strong.common.base.Result<List<DeptInfoVO>> departments = erpFeignClient.getDepartmentById(deptIds);
            Map<Long, String> deptMaps = departments.getData().stream().collect(Collectors.toMap(DeptInfoVO::getId, DeptInfoVO::getName));

            //获取操作人名字
            List<Long> userIds = records.stream().map(BsHospitalDept::getCreatedBy).collect(Collectors.toList());
            List<User> users = iUserService.userList(userIds);
            Map<Long, String> userMap = users.stream().collect(Collectors.toMap(User::getId, User::getName));

            for (BsHospitalDept record : records) {
                BsHospitalDeptVO hospitalDeptVO = new BsHospitalDeptVO();
                HospitalInfoVO hospitalInfoVO = hospitalInfoMaps.get(record.getHospitalId());
                BeanUtils.copyProperties(record,hospitalDeptVO);
                //设置医院名字及医生数量
                hospitalDeptVO.setHospitalName(hospitalInfoVO.getHospitalName());
                hospitalDeptVO.setDoctorCount(hospitalInfoVO.getCount());
                //设置部门名字
                hospitalDeptVO.setDeptName( deptMaps.get(record.getDeptId()));
                //设置 操作用户名字
                hospitalDeptVO.setOperationName(userMap.get(record.getCreatedBy()));
                deptVOS.add(hospitalDeptVO);
            }
            BeanUtils.copyProperties(bsHospitalDeptPage,voPage);
            voPage.setRecords(deptVOS);
        }
        return CommonResponse.success(voPage);
    }

    @Override
    public CommonResponse<Void> delete(Long id) {
        BsHospitalDept bsHospitalDept = new BsHospitalDept();
        bsHospitalDept.setId(id);
        this.update(Wrappers.<BsHospitalDept>lambdaUpdate().eq(BsHospitalDept::getId,id).set(BsHospitalDept::getDeleteFlag,1));
        return CommonResponse.success();
    }

    @Override
    public List<CooperationDeptHospitalDTO> getCooperationHospitals(List<Long> deptIdList) {
        LambdaQueryWrapper<BsHospitalDept> queryWrapper = Wrappers.<BsHospitalDept>lambdaQuery()
                .in(BsHospitalDept::getDeptId, deptIdList)
                .eq(BsHospitalDept::getDeleteFlag, 0);
        List<BsHospitalDept> list = bsHospitalDeptMapper.selectList(queryWrapper);
        List<CooperationDeptHospitalDTO> returnList = new ArrayList<>();
        if (!list.isEmpty()) {
            Set<Long> hospitalIdList = list.stream().map(BsHospitalDept::getHospitalId).collect(Collectors.toSet());
            List<Hospital> hospitalList = hospitalMapper.findByIds(hospitalIdList);
            List<Long> deptIdsList = list.stream().map(BsHospitalDept::getDeptId).collect(Collectors.toList());
            Result<List<Department>> result = staffFeignClient.getDepartmentList(deptIdsList);
            List<Department> departmentList = result.getData();
            list.forEach(l -> {
                CooperationDeptHospitalDTO dto = new CooperationDeptHospitalDTO();
                dto.setHospitalId(l.getHospitalId());
                dto.setHospitalName(getHospitalName(l.getHospitalId(), hospitalList));
                dto.setDepartmentId(l.getDeptId());
                dto.setDepartmentName(getDeptName(l.getDeptId(), departmentList));
                returnList.add(dto);
            });
        }
        return returnList;
    }

    private String getDeptName(Long deptId, List<Department> departmentList) {
        Optional<Department> department = departmentList.stream().filter(item -> Objects.equals(deptId, item.getDptId())).findFirst();
        if (department.isPresent()) {
            return department.get().getDptName();
        } else {
            return StringUtils.EMPTY;
        }
    }

    private String getHospitalName(Long hospitalId, List<Hospital> hospitalList) {
        Optional<Hospital> hospital = hospitalList.stream().filter(item -> Objects.equals(hospitalId, item.getId())).findFirst();
        if (hospital.isPresent()) {
            return hospital.get().getName();
        } else {
            return StringUtils.EMPTY;
        }
    }

}
