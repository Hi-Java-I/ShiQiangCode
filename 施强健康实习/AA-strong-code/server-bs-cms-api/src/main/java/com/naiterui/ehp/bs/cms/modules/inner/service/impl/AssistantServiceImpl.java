package com.naiterui.ehp.bs.cms.modules.inner.service.impl;

import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bp.bo.assistant.DoctorSalesDeptInterCollectBO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.TimingCollectMapper;
import com.naiterui.ehp.bs.cms.modules.inner.service.AssistantService;
import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.CMSMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.RepresentCommonMapper;
import com.naiterui.ehp.bs.cms.modules.represent.po.BsUserManageDeptPO;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.represent.utils.DeptUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/11/13
 * @Description:
 */
@Service
@Slf4j
public class AssistantServiceImpl implements AssistantService{
    
    @Autowired
    private RepresentCommonService representCommonService;

    @Autowired
    private TimingCollectMapper timingCollectMapper;

    @Autowired
    private RepresentCommonMapper representCommonMapper;

    @Autowired
    private DeptMapper deptMapper;

    @Autowired
    private CMSMapper cmsMapper;
    
    @Override
    public  List<DoctorSalesDeptInterCollectBO> getRepresentDeptSales(String startDate, String endDate, Long deptId, String erpId, Integer type,  String userName) {
        List<DoctorSalesDeptInterCollectBO> resultList = new ArrayList<>();
        if(StringUtils.isEmpty(userName)) { //如果没有搜索员工名
            if(type == 0 || deptId == null){ //首次进入数据
                //获取直属部门
                List<Dept> deptDirectlyUnderList = representCommonService.getDeptDirectlyUnder(erpId);
                log.debug("deptDirectlyUnderList==>{}", JSON.toJSONString(deptDirectlyUnderList));
                Set<Long> deptIdSet = deptDirectlyUnderList.stream().map(Dept::getId).collect(Collectors.toSet());
                if(CollectionUtils.isNotEmpty(deptIdSet)){
                    resultList = handleRespresentDeptData(startDate, endDate, erpId, deptIdSet);
                }
                //代表数据
                List<DoctorSalesDeptInterCollectBO> respresentSalesList = handleRespresentDeptData(startDate, endDate, deptId);
                if(CollectionUtils.isNotEmpty(respresentSalesList)){
                    resultList.addAll(respresentSalesList);
                }
            }else { //点击部门获取数据
                BsUserManageDeptPO bsUserManageDeptPO = new BsUserManageDeptPO();
                bsUserManageDeptPO.setErpId(erpId);
                bsUserManageDeptPO.setDeptParentId(deptId);
                //点击部门下的管辖部门
                Set<Long> deptIdList = cmsMapper.selectManagementDeptIdSet(bsUserManageDeptPO);
                if(CollectionUtils.isNotEmpty(deptIdList)){
                    //部门数据
                    resultList = handleRespresentDeptData(startDate, endDate, erpId, deptIdList);
                }
                //代表数据
                List<DoctorSalesDeptInterCollectBO> respresentSalesList = handleRespresentDeptData(startDate, endDate, deptId);
                if(CollectionUtils.isNotEmpty(respresentSalesList)){
                    resultList.addAll(respresentSalesList);
                }
            }
        }else { //根据员工名字模糊查询自己管辖部门的人
            BsUserManageDeptPO bsUserManageDeptPO = new BsUserManageDeptPO();
            bsUserManageDeptPO.setErpId(erpId);
            Set<Long> managementDeptSet = cmsMapper.selectManagementDeptIdSet(bsUserManageDeptPO);
            if(CollectionUtils.isNotEmpty(managementDeptSet)){
                Set<String> erpIdSet = representCommonMapper.selectSelfManagementUser(managementDeptSet, userName);
                if(CollectionUtils.isNotEmpty(erpIdSet)){
                    resultList = timingCollectMapper.selectDataByDateAndErp(startDate, endDate, erpIdSet,managementDeptSet);
                }
            }
        }
        //处理汇总数据并返回
        return handleCollectorData(resultList);
    }

    @Override
    public Boolean getIsGrassrootsEmployee(String erpId) {
        BsUserManageDeptPO bsUserManageDeptPO = new BsUserManageDeptPO();
        bsUserManageDeptPO.setErpId(erpId);
        Set<Long> managementDeptSet = cmsMapper.selectManagementDeptIdSet(bsUserManageDeptPO);
        return CollectionUtils.isEmpty(managementDeptSet);
    }

    @Override
    public Set<String> getManageRepresentErpIds(String erpId) {
        //查出管辖部门
        BsUserManageDeptPO bsUserManageDeptPO = new BsUserManageDeptPO();
        bsUserManageDeptPO.setErpId(erpId);
        Set<Long> managementDeptIdSet = cmsMapper.selectManagementDeptIdSet(bsUserManageDeptPO);
        Set<String> resultErpIdSet = new HashSet<>();
        resultErpIdSet.add(erpId);
        if(CollectionUtils.isNotEmpty(managementDeptIdSet)){
            List<RepresentInfoDTO> representInfoDTOList = representCommonMapper.selectDeptReprsent(managementDeptIdSet);
            if(CollectionUtils.isNotEmpty(representInfoDTOList)){
                resultErpIdSet.addAll(representInfoDTOList.stream().map(RepresentInfoDTO::getErpId).collect(Collectors.toSet()));
            }
        }
        return resultErpIdSet;
    }

    /**
     * 处理部门数据
     * @param startDate
     * @param endDate
     * @param erpId
     * @param deptIdSet
     * @return
     */
    private List<DoctorSalesDeptInterCollectBO> handleRespresentDeptData(String startDate, String endDate, String erpId, Set<Long> deptIdSet) {
        //员工管辖的部门下->查找部门的子部门
        Map<Long, Set<Long>> allSubdivisionMap = DeptUtils.getAllSubdivisions(erpId, deptIdSet);
        log.debug("allSubdivisionMap==>{}", JSON.toJSONString(allSubdivisionMap));
        Set<Long> allSubdivisionSet = new HashSet<>();
        //所有的部门
        allSubdivisionSet.addAll(deptIdSet);
        //所有部门
        allSubdivisionMap.values().forEach(a -> allSubdivisionSet.addAll(a));
        //根据部门获取数据
        List<DoctorSalesDeptInterCollectBO> salesList = timingCollectMapper.selectDataByDateAndDept(startDate, endDate, allSubdivisionSet);
        log.debug("salesList==>{}", JSON.toJSONString(salesList));
        Map<String, List<DoctorSalesDeptInterCollectBO>> deptIdSalesMap = salesList.stream().collect(Collectors.groupingBy(DoctorSalesDeptInterCollectBO::getId));
        //部门信息
        List<Dept> deptList = deptMapper.getByIds(deptIdSet);
        Map<Long, List<Dept>> deptMap = deptList.stream().collect(Collectors.groupingBy(Dept::getId));
        List<DoctorSalesDeptInterCollectBO> resultList = new ArrayList<>();
        allSubdivisionMap.forEach((k1,v1)->{
            BigDecimal currentPeriodSales = new BigDecimal("0");
            BigDecimal upToNowSales = new BigDecimal("0");
            BigDecimal upToNowChineseSales = new BigDecimal("0");
            BigDecimal currentPeriodSpecialSales = new BigDecimal("0");
            BigDecimal currentPeriodChineseSales = new BigDecimal("0");
            BigDecimal upToNowSpecialSales = new BigDecimal("0");
            Long currentPeriodRecomNum = 0L;
            Long buyRecomNum = 0L;
            Long currentPeriodPatientNum = 0L;
            Long allPatientNum = 0L;
            Long reConsultationNum = 0L;
            Long noStartDoctorNum = 0L;
            v1.add(k1);
            for(Long v2 : v1){
                List<DoctorSalesDeptInterCollectBO> doctorSalesList = deptIdSalesMap.get(String.valueOf(v2));
                if(CollectionUtils.isNotEmpty(doctorSalesList)){
                    DoctorSalesDeptInterCollectBO sales = doctorSalesList.get(0);
                    currentPeriodSales = currentPeriodSales.add(sales.getCurrentPeriodSales());
                    upToNowSales = upToNowSales.add(sales.getUpToNowSales());
                    upToNowChineseSales = upToNowChineseSales.add(sales.getUpToNowChineseSales());
                    currentPeriodSpecialSales = currentPeriodSpecialSales.add(sales.getCurrentPeriodSpecialSales());
                    currentPeriodChineseSales = currentPeriodChineseSales.add(sales.getCurrentPeriodChineseSales());
                    upToNowSpecialSales = upToNowSpecialSales.add(sales.getUpToNowSpecialSales());
                    currentPeriodRecomNum += sales.getCurrentPeriodRecomNum();
                    buyRecomNum += sales.getBuyRecomNum();
                    currentPeriodPatientNum += sales.getCurrentPeriodPatientNum();
                    allPatientNum += sales.getAllPatientNum();
                    reConsultationNum += sales.getReConsultationNum();
                    noStartDoctorNum += sales.getNoStartDoctorNum();
                }
            }
            DoctorSalesDeptInterCollectBO interCollectBO = new DoctorSalesDeptInterCollectBO();
            String strDeptIdStr = String.valueOf(k1);
            interCollectBO.setId(strDeptIdStr);
            Dept dept = deptMap.get(k1).get(0);
            if(dept != null){
                String name = dept.getName();
                if(name != null){
                    interCollectBO.setName(name);
                }
            }
            interCollectBO.setType(DoctorSalesDeptInterCollectBO.DEPT_TYPE);
            interCollectBO.setCurrentPeriodSales(currentPeriodSales);
            interCollectBO.setCurrentPeriodChineseSales(currentPeriodChineseSales != null ? currentPeriodChineseSales : new BigDecimal("0"));
            interCollectBO.setUpToNowSales(upToNowSales);
            interCollectBO.setUpToNowChineseSales(upToNowChineseSales != null ? upToNowChineseSales : new BigDecimal("0"));
            interCollectBO.setCurrentPeriodRecomNum(currentPeriodRecomNum);
            interCollectBO.setBuyRecomNum(buyRecomNum);
            interCollectBO.setCurrentPeriodPatientNum(currentPeriodPatientNum);
            interCollectBO.setAllPatientNum(allPatientNum);
            interCollectBO.setReConsultationNum(reConsultationNum);
            interCollectBO.setNoStartDoctorNum(noStartDoctorNum);
            interCollectBO.setCurrentPeriodSpecialSales(currentPeriodSpecialSales);
            interCollectBO.setUpToNowSpecialSales(upToNowSpecialSales);
            resultList.add(interCollectBO);
        });
        log.debug("handleRespresentDeptDataresultList==>{}", JSON.toJSONString(resultList));
        List<DoctorSalesDeptInterCollectBO> sortList = resultList.stream().sorted(Comparator.comparing(DoctorSalesDeptInterCollectBO::getCurrentPeriodSpecialSales).reversed()).collect(Collectors.toList());
        return sortList;
    }
    
    /**
     * 处理部门数据
     * @param startDate
     * @param endDate
     * @param deptId
     * @return
     */
    private List<DoctorSalesDeptInterCollectBO> handleRespresentDeptData(String startDate, String endDate, Long deptId) {
        Set<Long> depIdSet = new HashSet<>();
        depIdSet.add(deptId);
        //获取当前部门下的人
        List<RepresentInfoDTO> representInfoDTOList = representCommonMapper.selectDeptReprsent(depIdSet);
        log.debug("representInfoDTOList==>{}", JSON.toJSONString(representInfoDTOList));
        Set<String> erpIdSet = representInfoDTOList.stream().map(RepresentInfoDTO::getErpId).collect(Collectors.toSet());
        if(CollectionUtils.isNotEmpty(erpIdSet)){
            List<DoctorSalesDeptInterCollectBO> collectBOList = timingCollectMapper.selectDataByDateAndErp(startDate, endDate, erpIdSet,depIdSet);
            log.debug("collectBOList==>{}", JSON.toJSONString(collectBOList));
            //代表销售
            return collectBOList;
        }
        return new ArrayList<>(0);
    }
    
    /**
     * 处理汇总数据
     * @param resultList
     */
    private List<DoctorSalesDeptInterCollectBO> handleCollectorData(List<DoctorSalesDeptInterCollectBO> resultList) {
        if(CollectionUtils.isEmpty(resultList)){
            return new ArrayList<>(0);
        }
        DoctorSalesDeptInterCollectBO bo = new DoctorSalesDeptInterCollectBO();
        bo.setType(DoctorSalesDeptInterCollectBO.COLLECT_TYPE);
        bo.setName("汇总");
        bo.setId("0");
        BigDecimal currentPeriodSales = new BigDecimal("0");
        BigDecimal upToNowSales = new BigDecimal("0");
        BigDecimal upToNowSpecialSales = new BigDecimal("0");
        BigDecimal upToNowChineseSales = new BigDecimal("0.00");
        BigDecimal currentPeriodChineseSales = new BigDecimal("0.00");
        BigDecimal currentPeriodSpecialSales = new BigDecimal("0");
        Long currentPeriodRecomNum = 0L;
        Long currentPeriodPatientNum = 0L;
        Long buyRecomNum = 0L;
        Long allPatientNum = 0L;
        Long reConsultationNum = 0L;
        Long noStartDoctorNum = 0L;
        for(DoctorSalesDeptInterCollectBO d : resultList){
            currentPeriodSales = currentPeriodSales.add(d.getCurrentPeriodSales());
            upToNowSales = upToNowSales.add(d.getUpToNowSales());
            upToNowSpecialSales = upToNowSpecialSales.add(d.getUpToNowSpecialSales());
            upToNowChineseSales = upToNowChineseSales.add(d.getUpToNowChineseSales());
            currentPeriodChineseSales = currentPeriodChineseSales.add(d.getCurrentPeriodChineseSales());
            currentPeriodSpecialSales = currentPeriodSpecialSales.add(d.getCurrentPeriodSpecialSales());
            currentPeriodRecomNum +=d.getCurrentPeriodRecomNum();
            buyRecomNum += d.getBuyRecomNum();
            currentPeriodPatientNum += d.getCurrentPeriodPatientNum();
            allPatientNum += d.getAllPatientNum();
            reConsultationNum += d.getReConsultationNum();
            noStartDoctorNum += d.getNoStartDoctorNum();
        }
        bo.setCurrentPeriodSales(currentPeriodSales);
        bo.setUpToNowSales(upToNowSales);
        bo.setCurrentPeriodPatientNum(currentPeriodPatientNum);
        bo.setCurrentPeriodRecomNum(currentPeriodRecomNum);
        bo.setBuyRecomNum(buyRecomNum);
        bo.setAllPatientNum(allPatientNum);
        bo.setReConsultationNum(reConsultationNum);
        bo.setNoStartDoctorNum(noStartDoctorNum);
        bo.setType(DoctorSalesDeptInterCollectBO.COLLECT_TYPE);
        bo.setUpToNowSpecialSales(upToNowSpecialSales);
        bo.setCurrentPeriodChineseSales(currentPeriodChineseSales);
        bo.setUpToNowChineseSales(upToNowChineseSales);
        bo.setCurrentPeriodSpecialSales(currentPeriodSpecialSales);
        List<DoctorSalesDeptInterCollectBO> newList = new ArrayList<>(resultList.size() + 1);
        newList.add(bo);
        newList.addAll(resultList);
        return newList;
    }

}