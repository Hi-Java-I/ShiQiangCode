package com.naiterui.ehp.bs.cms.modules.represent.utils;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.represent.dto.MyAndManagementDepartmentDTO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.SearchDeptDTO;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Auther: lw
 * @Date: 2020/11/20
 * @Description:
 */
@Component
public class DeptUtils {
    
    @Autowired
    private RepresentCommonService representCommonService;
    @Autowired
    private DeptMapper deptMapper;

    private static DeptUtils underDeptUtils;

    @PostConstruct
    public void init(){
        underDeptUtils = this;
    }
    /**
     * 获取指定部门下所有的下属部门
     * @param erpId
     * @param higherDeptSet
     * @return
     * @throws BusinessException
     */
    public static Map<Long,Set<Long>> getAllSubdivisions(String erpId,Set<Long> higherDeptSet) {
        Map<Long,Set<Long>> underDeptMap = new LinkedHashMap<>();
        Map<Long,Set<Long>> higherDeptSetMap = new LinkedHashMap<>();
        if(StringUtils.isNotEmpty(erpId) && CollectionUtils.isNotEmpty(higherDeptSet)){
            MyAndManagementDepartmentDTO managementDept = underDeptUtils.representCommonService.getManagementDept(erpId, OtherContants.ORGANIZATION_ONLY_MANAGEMENT_DEPT);
            List<Dept> managementDeptList = managementDept.getManagementDepartmentList();
            List<Dept> deptTreeList = BaseTree.listToTree(managementDeptList);
            deptTreeList.forEach(de->{
                underDeptMap.put(de.getId(), new LinkedHashSet<>());
                recursion(de,underDeptMap);
            }); 
        }
        
        underDeptMap.forEach((k,v)->{
            if(higherDeptSet.contains(k)){
                higherDeptSetMap.put(k,v);
            }
        });
        return higherDeptSetMap;
    }

    /**
     * 递归处理数据
     * @param depts
     * @param underDeptMap
     */
    public static void recursion(Long parentId, List<? super BaseTree> depts,Map<Long,Set<Long>> underDeptMap) {
        Set<Long> underList = underDeptMap.get(parentId);
        for (Object d : depts) {
            Dept dept = (Dept) d;
            Long id = dept.getId();
            Long interParentId = dept.getParentId();
            if (CollectionUtils.isEmpty(underList)) {
                underList = new LinkedHashSet<>();
                underList.add(interParentId);
                underList.add(id);
            } else {
                underList.add(interParentId);
                underList.add(id);
            }
            Set<Long> existUnderList = underDeptMap.get(interParentId);
            if (CollectionUtils.isEmpty(existUnderList)) {
                existUnderList = new LinkedHashSet<>();
                existUnderList.add(id);
            } else {
                existUnderList.add(id);
            }
            underDeptMap.put(interParentId,existUnderList);
            List<? super BaseTree> children = dept.getChildren();
            if (CollectionUtils.isNotEmpty(children)) {
                recursion(parentId,children, underDeptMap);
            }else{
                underDeptMap.put(id,new LinkedHashSet<>());
            }
        }
        underDeptMap.put(parentId,underList);
    }

    /**
     * 获取直属部门
     * @param newManagementDepartmentIdSet
     * @return
     */
    public static Set<Long> getDepartmentDirectlyUnder(Set<Long> newManagementDepartmentIdSet){
        List<Dept> managementDeptList = underDeptUtils.deptMapper.getByIds(newManagementDepartmentIdSet);
        List<Dept> deptList = BaseTree.listToTree(managementDeptList);
        Set<Long> directlyUnderList = new HashSet<>();
        deptList.stream().forEach(d->directlyUnderList.add(d.getId()));
        return directlyUnderList;
    }
    
    /**
     * 处理搜索部门名称
     * @param deptList
     * @param name
     * @return
     */
    public static List<SearchDeptDTO> searchDeptList(List<Dept> deptList, String name) {
        List<SearchDeptDTO> resultDeptList = new ArrayList<>();
        deptList.stream().forEach(d->{
            if(d.getName().contains(name)){
                SearchDeptDTO searchDeptDTO = new SearchDeptDTO();
                searchDeptDTO.setDeptId(d.getId());
                searchDeptDTO.setDeptName(d.getName());
                resultDeptList.add(searchDeptDTO);
            }
            recursion(d.getChildren(),name,resultDeptList);
        });
        return resultDeptList;
    }

    /**
     * 递归数据
     * @param depts
     * @param name
     * @param resultDeptList
     */
    public static void recursion(List<? super BaseTree> depts,String name,List<SearchDeptDTO> resultDeptList) {
        for (Object d : depts) {
            Dept dept = (Dept) d;
            if(dept.getName().contains(name)) {
                SearchDeptDTO searchDeptDTO = new SearchDeptDTO();
                searchDeptDTO.setDeptId(dept.getId());
                searchDeptDTO.setDeptName(dept.getName());
                resultDeptList.add(searchDeptDTO);
            }
            List<? super BaseTree> children = dept.getChildren();
            if (CollectionUtils.isNotEmpty(children)) {
                recursion(children,name,resultDeptList);
            }
        }
    }

    /**
     * 遍历获取父部门下的所有子部门
     * @param d
     * @param resultMap
     */
    public static void recursion(Dept d,Map<Long,Set<Long>> resultMap){
        Long parentId = d.getParentId();
        Long id = d.getId();
        List<? super BaseTree> children = d.getChildren();
        if(CollectionUtils.isEmpty(children)){
            resultMap.put(id,new LinkedHashSet<>());
        }
        Set<Long> parentChildIdSet = resultMap.get(parentId);
        if(CollectionUtils.isEmpty(parentChildIdSet)){
            parentChildIdSet = new LinkedHashSet<>();
            parentChildIdSet.add(id);
        }else{
            parentChildIdSet.add(id);
        }
        resultMap.forEach((k,v)->{
            if(v.contains(parentId)){
                Set<Long> ids = resultMap.get(k);
                ids.add(id);
            }
        });
        resultMap.put(parentId,parentChildIdSet);
        if(CollectionUtils.isNotEmpty(children)){
            children.forEach(c->{
                Dept de = (Dept) c;
                recursion(de,resultMap);
            });
        }
    }
}