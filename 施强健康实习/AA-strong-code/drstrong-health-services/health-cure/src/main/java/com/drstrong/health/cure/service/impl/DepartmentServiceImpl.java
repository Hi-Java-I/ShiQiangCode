package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.cure.constants.ReserveCommonConstant;
import com.drstrong.health.cure.entity.Department;
import com.drstrong.health.cure.mapper.DepartmentMapper;
import com.drstrong.health.cure.service.IDepartmentService;
import com.drstrong.health.cure.vo.dept.DepartmentCascadeVO;
import com.drstrong.health.cure.vo.dept.DepartmentCommonVO;
import com.drstrong.health.cure.vo.dept.DepartmentVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 医生科室 服务实现类
 * </p>
 *
 * @author zkp
 * @since 2021-09-07
 */
@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements IDepartmentService {

    @Autowired
    private DepartmentMapper departmentMapper;

    @Override
    public CommonResponse<List<DepartmentCascadeVO>> getDepartmentList() {
        // 获取所有的部门列表信息
        QueryWrapper<Department> queryWrapper = Wrappers.query();
        queryWrapper.eq("available", true);
        queryWrapper.orderByAsc("sort");
        List<Department> list = departmentMapper.selectList(queryWrapper);

        // 同一个父类进行放在要给key中。Map<parentId, children>
        Map<Integer, List<DepartmentVO>> map = new LinkedHashMap<>();
        // 根据id，存储当前部门信息。 父级科室Map
        Map<Integer, DepartmentVO> fstDepartMap = new LinkedHashMap<>();

        list.forEach(dep -> {
            DepartmentVO vo = new DepartmentVO();
            Integer id = dep.getId();
            vo.setDepartId(dep.getId());
            vo.setDepartName(dep.getName());
            int parentId = dep.getParentId();
            vo.setParentId(parentId);
            List<DepartmentVO> children = map.get(parentId);
            if (parentId != 0) {
                if (children == null) {
                    children = new ArrayList<>();
                }
                children.add(vo);
                map.put(parentId, children);
            } else {
                fstDepartMap.put(id, vo);
            }
        });

        // 二级关系处理
        List<DepartmentCascadeVO> result = new ArrayList<>();
        if (fstDepartMap.size() > 0) {
            for (Integer fstDepartId : fstDepartMap.keySet()) {
                DepartmentVO depart = fstDepartMap.get(fstDepartId);
                DepartmentCascadeVO vo = new DepartmentCascadeVO();
                vo.setDepartId(depart.getDepartId());
                vo.setDepartName(depart.getDepartName());
                vo.setSecondDepart(map.get(fstDepartId));
                result.add(vo);
            }

        }
        return CommonResponse.success(result);
    }

    @Override
    public PageResult<DepartmentCommonVO> queryPage(String name, Integer id, Integer pageNum, Integer pageSize) {
        Page<Department> page = this.page(new Page<>(pageNum, pageSize), Wrappers.<Department>lambdaQuery().like(StringUtils.isNotBlank(name), Department::getName, name)
                .eq(Objects.nonNull(id), Department::getId, id)
                .eq(Department::getAvailable, Boolean.TRUE));
        if (Objects.isNull(page) || CollectionUtil.isEmpty(page.getRecords())) {
            return new PageResult<>(null,ReserveCommonConstant.ZERO_INTEGER,pageSize,pageNum);
        }
        List<DepartmentCommonVO> list = page.getRecords().stream().map(department -> {
            return new DepartmentCommonVO(department.getId(), department.getName());
        }).collect(Collectors.toList());
        return new PageResult<DepartmentCommonVO>(list, (int) page.getTotal(), (int) page.getSize() , (int) page.getCurrent());
    }
}
