package com.naiterui.ehp.bs.cms.modules.common.utils.ExcelUtil;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.CMSMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.RepresentCommonMapper;
import com.naiterui.ehp.bs.cms.modules.represent.po.BsUserManageDeptPO;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.represent.utils.DeptUtils;
import com.naiterui.ehp.bs.cms.modules.represent.vo.BsUserInfoVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.InitDeptUserVO;
import com.naiterui.ehp.bs.cms.modules.represent.vo.UserTitle;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/11/19
 * @Description: easyExcel Listener 
 */
@Slf4j
@Component
public class InitDeptUserExcelListener extends AnalysisEventListener<InitDeptUserVO> {
    @Autowired
    private DeptMapper deptMapper;
    @Autowired
    private CMSMapper cmsMapper;
    @Autowired
    private RepresentCommonMapper representCommonMapper;
    @Autowired
    private RepresentCommonService commonService;

    private static InitDeptUserExcelListener initDeptUserExcelListener;
    
    @PostConstruct
    public void init(){
        initDeptUserExcelListener = this;
    }

    
    /**
     * 批处理阈值
     */
    private static final int BATCH_COUNT = 10000;
    List<InitDeptUserVO> list = new ArrayList<>(BATCH_COUNT);

    @Override
    public void invoke(InitDeptUserVO initDeptUserVO, AnalysisContext analysisContext) {
        list.add(initDeptUserVO);
        if (list.size() >= BATCH_COUNT) {
            saveData();
            list.clear();
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        saveData();
    }

    private void saveData(){
        //所有部门
        List<Dept> allDeptList = initDeptUserExcelListener.deptMapper.getAllSelect();
        Map<String, List<Dept>> deptNameMap = allDeptList.stream().collect(Collectors.groupingBy(Dept::getName));
        //所有职位
        List<UserTitle> allUserTitleList = initDeptUserExcelListener.commonService.getAllUserTitle();
        Map<String, List<UserTitle>> titleNameMap = allUserTitleList.stream().collect(Collectors.groupingBy(UserTitle::getTitleName));
        //所有的医助
        List<BsUserInfoVO> erpList = initDeptUserExcelListener.representCommonMapper.selectAllRepresent();
        Map<String, List<BsUserInfoVO>> erpIdMap = erpList.stream().collect(Collectors.groupingBy(BsUserInfoVO::getErpId));
        List<BsUserManageDeptPO> insertBsUserManageDeptList = new ArrayList<>();
        List<BsUserInfoVO> updateBsUserInfoList = new ArrayList<>();
        list.forEach(l->{
            List<BsUserInfoVO> bsUserInfoList = erpIdMap.get(l.getErpId());
            if(CollectionUtils.isNotEmpty(bsUserInfoList)){
                BsUserInfoVO bsUser = bsUserInfoList.get(0);
                List<UserTitle> userTitleList = titleNameMap.get(l.getTitle());
                List<Dept> excelDeptList = deptNameMap.get(l.getDeptName());
                if(CollectionUtils.isNotEmpty(userTitleList) || CollectionUtils.isNotEmpty(excelDeptList)){
                    BsUserInfoVO bsUserInfoVO = new BsUserInfoVO();
                    bsUserInfoVO.setErpId(bsUser.getErpId());
                    if(CollectionUtils.isNotEmpty(userTitleList)){
                        bsUserInfoVO.setTitleId(userTitleList.get(0).getId());  
                    }
                    if(CollectionUtils.isNotEmpty(excelDeptList)){
                        bsUserInfoVO.setDepartmentId(excelDeptList.get(0).getId());
                    }
                    updateBsUserInfoList.add(bsUserInfoVO);
                }
                //管辖部门
                String manageDept = l.getManageDept();
                if(StringUtils.isNotEmpty(manageDept)){
                    List<Dept> deptList = new ArrayList<>();
                    Set<Long> deptIdSet = new HashSet<>();
                    String[] split = manageDept.split(",");
                    for(int i =0;i<split.length;i++){
                        List<Dept> deptNameList = deptNameMap.get(split[i]);
                        if(CollectionUtils.isNotEmpty(deptNameList)){
                            Dept dept = deptNameList.get(0);
                            deptList.add(dept);
                            deptIdSet.add(dept.getId());
                        }
                    }
                    Set<Long> departmentDirectlyUnderSet = DeptUtils.getDepartmentDirectlyUnder(deptIdSet);
                    deptList.forEach(d->{
                        if(departmentDirectlyUnderSet.contains(d.getId())){
                            d.setDeptDirectlyUnderStatus(OtherContants.YES);
                        }
                    });
                    deptList.forEach(d-> {
                        BsUserManageDeptPO bsUserInfo = new BsUserManageDeptPO();
                        bsUserInfo.setErpId(bsUser.getErpId());
                        bsUserInfo.setDeptId(d.getId());
                        bsUserInfo.setDeptParentId(d.getParentId());
                        bsUserInfo.setDeptDirectlyUnderStatus(d.getDeptDirectlyUnderStatus());
                        insertBsUserManageDeptList.add(bsUserInfo);
                    });
                }
            }
        });
        List<BsUserManageDeptPO> bsUserManageDeptPOList = initDeptUserExcelListener.cmsMapper.setAllRepresentManagementDept();
        Set<String> existKeys = bsUserManageDeptPOList.stream().collect(Collectors.groupingBy(e -> e.getErpId() + "_" + e.getDeptId())).keySet();
        List<BsUserManageDeptPO> distinctInsertBsUserManageDeptList = insertBsUserManageDeptList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(
                () -> new TreeSet<>(Comparator.comparing(o -> o.getErpId() + ":" + o.getDeptId()))), ArrayList::new));
        List<BsUserManageDeptPO> unExistInsertBsUserManageDeptList = distinctInsertBsUserManageDeptList.stream().filter(d -> !existKeys.contains(d.getErpId() + "_" + d.getDeptId())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(unExistInsertBsUserManageDeptList)){
            log.info("unExistInsertBsUserManageDeptList:{}", JSON.toJSONString(unExistInsertBsUserManageDeptList));
            //插入员工管辖部门
            initDeptUserExcelListener.cmsMapper.insertRepresentManagementDeptMany(unExistInsertBsUserManageDeptList);
        }
        if(CollectionUtils.isNotEmpty(updateBsUserInfoList)){
            log.info("updateBsUserInfoList:{}", JSON.toJSONString(updateBsUserInfoList));
            //更新员工所属部门
            initDeptUserExcelListener.representCommonMapper.updateBsUserInfoList(updateBsUserInfoList);
        }
    }
    
}