package com.naiterui.ehp.bs.cms.modules.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bs.cms.common.constants.CacheConstants;
import com.naiterui.ehp.bs.cms.common.constants.ThrowBussinessMessageContants;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.RedisKeysUtils;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.CMSMapper;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class DeptServiceImpl extends ServiceImpl<DeptMapper, Dept> implements IDeptService {

    @Autowired
    private CMSMapper cmsMapper;

    @Resource
    RedisKeysUtils redisKeysUtils;
    
    @Override
    @Cacheable(value = CacheConstants.DEPT_LIST)
    public List<Dept> queryList() {
        List<Dept> deptList = this.list(new QueryWrapper<>());
        return BaseTree.listToTree(deptList);
    }

    @Override
    public List<Dept> select() {
        List<Dept> deptList = this.baseMapper.getAllSelect();
        // 添加一级部门
        Dept root = new Dept();
        root.setId(-1L);
        root.setName("顶级部门");
        root.setParentId(-2L);
        deptList.add(root);
        return BaseTree.listToTree(deptList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
//    @CacheEvict(value = CacheConstants.DEPT_LIST, allEntries = true)
    public boolean save(Dept dept) {
        if(isDeptNameRepeat(null,dept.getName())){
            throw new RuntimeException(ThrowBussinessMessageContants.DEPT_NAME_NOT_REPEATED);
        }
        boolean save = super.save(dept);
        // 通过自定义的操作类删除 key,因为CacheEvict注解会执行 keys 命令导致 redis cpu 飙升
        redisKeysUtils.deleteKeysAsync(Sets.newHashSet(CacheConstants.DEPT_LIST));
        return save;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
//    @CacheEvict(value = CacheConstants.DEPT_LIST, allEntries = true)
    public boolean updateById(Dept dept) {
        if(isDeptNameRepeat(dept.getId(),dept.getName())){
            throw new RuntimeException(ThrowBussinessMessageContants.DEPT_NAME_NOT_REPEATED);
        }
        Long id = dept.getId();
        Long parentId = dept.getParentId();
        if(id != null && parentId != null){
            cmsMapper.updateRepresentManagementDeptParentId(UserUtils.getUser().getId(),id,parentId);
        }
        boolean flag = super.updateById(dept);
        // 通过自定义的操作类删除 key,因为CacheEvict注解会执行 keys 命令导致 redis cpu 飙升
        redisKeysUtils.deleteKeysAsync(Sets.newHashSet(CacheConstants.DEPT_LIST));
        return flag;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
//    @CacheEvict(value = CacheConstants.DEPT_LIST, allEntries = true)
    public void delete(long id) throws BusinessException {
        Dept dept = this.baseMapper.hasDeptOrUser(id);
        // 判断是否有子部门或者是否有人
        if (dept != null && (dept.getParentId() != null || dept.getId() != null)) {
            throw new BusinessException("不能删除此部门");
        }
        super.removeById(id);
        Set<Long> deptIdSet = new HashSet<>();
        //删除管辖部门
        deptIdSet.add(id);
        cmsMapper.deleteRepresentManagementDept(UserUtils.getUser().getId(),null,deptIdSet);
        // 通过自定义的操作类删除 key,因为CacheEvict注解会执行 keys 命令导致 redis cpu 飙升
        redisKeysUtils.deleteKeysAsync(Sets.newHashSet(CacheConstants.DEPT_LIST));
    }

    @Override
    public List<Long> getIdByPatientId(Long patientId) {
        List<Long> sonIds = Lists.newArrayList(patientId);
        this.findSon(patientId, sonIds);
        return sonIds;
    }

    private void findSon(Long patientId, List<Long> deptIds) {
        List<Long> detpIdList = this.baseMapper.queryDetpIdList(patientId);
        if (!CollectionUtils.isEmpty(detpIdList)) {
            deptIds.addAll(detpIdList);
        }
        detpIdList.forEach(aLong -> findSon(aLong, deptIds));
    }

    /**
     * 判断部门名称是否重复
     * @return
     */
    private Boolean isDeptNameRepeat(Long deptId,String deptName){
        if(StringUtils.isEmpty(deptName)){
            return false;
        }
        Long sqlDeptId = this.baseMapper.queryDetpIdByName(deptName);
        if(sqlDeptId != null && sqlDeptId.equals(deptId)){
            return false;
        }
        return sqlDeptId != null;
    }
}
