package com.naiterui.ehp.bs.cms.modules.dataCenter.utils;

import cn.strong.common.base.Result;
import cn.strong.erp.query.model.Department;
import cn.strong.erp.query.model.DepartmentVo;
import cn.strong.erp.query.model.StaffVo;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.AccountDataAuthorityCfgMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.EmployOperMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.SalesTiledMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.query.SalesTiledQuery;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.CommonService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.CityTileVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.SalesTiledVO;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IStaffFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.CMSMapper;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2021/1/21
 * @Description: 通用条件筛选
 */
@Slf4j
@Component
public class CommonConditionScreeningUtil {
    @Autowired
    private CommonService commonService;
    @Autowired
    private RepresentCommonService representCommonService;

    @Autowired
    private IStaffFeignClient staffFeignClient;
    @Autowired
    private CMSMapper cmsMapper;
    @Autowired
    private SalesTiledMapper salesTiledMapper;
    @Autowired
    private DeptMapper deptMapper;
    @Autowired
    private EmployOperMapper employOperMapper;
    @Autowired
    private AccountDataAuthorityCfgMapper accountDataAuthorityCfgMapper;

    public PageVO<SalesTiledVO> handleFilter(SalesTiledQuery query,Boolean needPage){
        Page<SalesTiledVO> resultPage = new Page<>();
        //所有的区
        List<Long> areaList = commonService.handleQueryCity(query.getCityIds());
        Integer pageNo = query.getPageNo();
        Integer pageSize = query.getPageSize();
        Page<SalesTiledVO> page = null;
        if(needPage){
            page = new Page<>(pageNo == null ? 1 : pageNo, pageSize == null ? 10 : pageSize);
        }
        String dateLte = query.handleDateLte();
        query.setDateLte(dateLte);
        List<SalesTiledVO> singleSalesTiledList = new ArrayList<>();
        //处理单个筛选
        Page<SalesTiledVO> singleSalesTiledVOPage = handelSingleFilter(query, areaList, singleSalesTiledList, page);
        if(CollectionUtils.isEmpty(singleSalesTiledList)){
            return PageVO.toPageVo(resultPage.getRecords(), resultPage.getTotal(), (int) resultPage.getSize(), (int) resultPage.getCurrent());
        }
        Set<Long> doctorIdSet = singleSalesTiledList.stream().map(SalesTiledVO::getDoctorId).collect(Collectors.toSet());
        List<SalesTiledVO> rangeSalesTiledList = new ArrayList<>();
        //处理范围筛选
        Page<SalesTiledVO> rangeSalesTiledVOPage = handelRangeFilter(query, doctorIdSet, page, singleSalesTiledVOPage,rangeSalesTiledList);
        if(CollectionUtils.isEmpty(rangeSalesTiledList)){
            return PageVO.toPageVo(resultPage.getRecords(), resultPage.getTotal(), (int) resultPage.getSize(), (int) resultPage.getCurrent());
        }
        Map<Long, List<SalesTiledVO>> singleMap = singleSalesTiledList.stream().collect(Collectors.groupingBy(SalesTiledVO::getDoctorId));
        Map<Long, List<SalesTiledVO>> rangeMap = rangeSalesTiledList.stream().collect(Collectors.groupingBy(SalesTiledVO::getDoctorId));

        if(needPage){
            if(singleSalesTiledVOPage != null && CollectionUtils.isNotEmpty(singleSalesTiledVOPage.getRecords())){
                fusionRangList(singleSalesTiledList,rangeMap);
                resultPage.setTotal(singleSalesTiledVOPage.getTotal());
                resultPage.setSize(singleSalesTiledVOPage.getSize());
                resultPage.setCurrent(singleSalesTiledVOPage.getCurrent());
                resultPage.setRecords(singleSalesTiledList);
            }

            if(rangeSalesTiledVOPage != null && CollectionUtils.isNotEmpty(rangeSalesTiledVOPage.getRecords())){
                fusionSingleList(rangeSalesTiledList,singleMap);
                resultPage.setTotal(rangeSalesTiledVOPage.getTotal());
                resultPage.setSize(rangeSalesTiledVOPage.getSize());
                resultPage.setCurrent(rangeSalesTiledVOPage.getCurrent());
                resultPage.setRecords(rangeSalesTiledList);
            }
        } else {
            fusionRangList(singleSalesTiledList,rangeMap);
            resultPage.setRecords(singleSalesTiledList);
        }
        List<SalesTiledVO> recordList = resultPage.getRecords();
        Map<Long, CityTileVO> areaMap = commonService.handleCityProvince(recordList.stream().map(SalesTiledVO::getCityId).collect(Collectors.toList()));
        recordList.forEach(r->{
            CityTileVO cityTileVO = areaMap.get(r.getCityId());
            if(cityTileVO != null){
                r.setCityName(cityTileVO.getCityName());
                r.setProviceName(cityTileVO.getProvinceName());  
            }
        });
        return PageVO.toPageVo(recordList, resultPage.getTotal(), (int) resultPage.getSize(), (int) resultPage.getCurrent());
    }

    /**
     * 将单个筛选数据和范围筛选数据融合在一起
     * @param list
     * @param map
     */
    private void fusionRangList(List<SalesTiledVO> list,Map<Long, List<SalesTiledVO>> map){
        list.forEach(s->{
            List<SalesTiledVO> salesTiledVOList = map.get(s.getDoctorId());
            if(CollectionUtils.isNotEmpty(salesTiledVOList)){
                SalesTiledVO salesTiledVO = salesTiledVOList.get(0);
                s.setRecordStatusStr(salesTiledVO.getRecordStatusStr());
                s.setRecordedTime(salesTiledVO.getRecordedTime());
                s.setBuyConversionRate(salesTiledVO.getBuyConversionRate());
                s.setNewBindPatientNum(salesTiledVO.getNewBindPatientNum());
                s.setAllRecomNum(salesTiledVO.getAllRecomNum());
                s.setBuyRecomNum(salesTiledVO.getBuyRecomNum());
                s.setAllBingingPatientNum(salesTiledVO.getAllBingingPatientNum());
            }
        });    
    }
    
    /**
     * 将范围筛选数据和单个筛选数据融合在一起
     * @param list
     * @param map
     */
    private void fusionSingleList(List<SalesTiledVO> list,Map<Long, List<SalesTiledVO>> map){
        list.forEach(s->{
            List<SalesTiledVO> salesTiledVOList = map.get(s.getDoctorId());
            if(CollectionUtils.isNotEmpty(salesTiledVOList)){
                SalesTiledVO salesTiledVO = salesTiledVOList.get(0);
               s.setDepartmentId(salesTiledVO.getDepartmentId());
               s.setCityId(salesTiledVO.getCityId());
               s.setRepresentName(salesTiledVO.getRepresentName());
               s.setDoctorName(salesTiledVO.getDoctorName());
               s.setUnitName(salesTiledVO.getUnitName());
               s.setEgion(salesTiledVO.getEgion());
            }
        });    
    }
    /**
     * 处理单个筛选
     * @param query
     * @param areaList
     * @param singleSalesTiledList
     * @return
     */
    private Page<SalesTiledVO> handelSingleFilter(SalesTiledQuery query, List<Long> areaList, List<SalesTiledVO> singleSalesTiledList,Page<SalesTiledVO> page) {
        String erpId = UserUtils.getUser().getErpId();
        Set<Long> managementDeptIdSet = new HashSet<>();
        if(erpId != null && !representCommonService.getIsAdmin(erpId)){
            //部分人员特殊处理：查询表里面的管辖部门
            List<Long> specialDeptIdList = accountDataAuthorityCfgMapper.getSpecialDealAccount(erpId);
            if (specialDeptIdList.isEmpty()) {
                Result<StaffVo> staff = staffFeignClient.staffBaseInfo(erpId);
                if (staff != null) {
                    StaffVo staffInfo = staff.getData();
                    Long staffDeptId = staffInfo.getDptId();
                    getDeptIdSet(staffDeptId, managementDeptIdSet);
                }
            } else {
                specialDeptIdList.forEach(l -> getDeptIdSet(l, managementDeptIdSet));
            }
        }
        //获取医生和代表信息
        QueryWrapper<SalesTiledVO> ew = buildWrapper(query.getRepreName(), query.getUnitName(), query.getEmployName(), query.getIsAuthenticate(), areaList,managementDeptIdSet,erpId);
        Page<SalesTiledVO> repreDoctorPage = null;
        //获取医生和代表信息:有新增绑定患者数，销售单数，付款销售单数，总绑定患者数筛选
        if(query.hasRangeFilter() || page == null){
            singleSalesTiledList.addAll(salesTiledMapper.selectRepreDoctorRelation(ew));
        }else{
            repreDoctorPage = new Page<>();
            //获取医生和代表信息:无新增绑定患者数，销售单数，付款销售单数，总绑定患者数筛选
            repreDoctorPage = salesTiledMapper.selectRepreDoctorRelationPage(page,ew);
            singleSalesTiledList.addAll(repreDoctorPage.getRecords());
        }
        if(CollectionUtils.isEmpty(singleSalesTiledList)){
            return repreDoctorPage;
        }
        Set<Long> departmentIdSet = singleSalesTiledList.stream().filter(s -> s.getDepartmentId() != null).map(SalesTiledVO::getDepartmentId).collect(Collectors.toSet());
        if(CollectionUtils.isNotEmpty(departmentIdSet)){
            Result<List<DepartmentVo>> deptList = staffFeignClient.allDepartment();
            Map<Long, List<Department>> deptMap = deptList.getData().stream().collect(Collectors.groupingBy(Department::getId));
            singleSalesTiledList.forEach(r->{
                if(r.getDepartmentId() != null){
                    List<Department> depts = deptMap.get(r.getDepartmentId());
                    if(CollectionUtils.isNotEmpty(depts)){
                        r.setEgion(depts.get(0).getDptName());
                    }
                }
            });
        }
        return repreDoctorPage;
    }

    private void getDeptIdSet(Long deptId, Set<Long> managementDeptIdSet) {
        managementDeptIdSet.add(deptId);
        Result<DepartmentVo> result = staffFeignClient.getRecursiveChildrenDepartment(deptId);
        if (result != null && result.getData() != null) {
            DepartmentVo data = result.getData();
            getChildList(data, managementDeptIdSet);
        }
    }

    private void getChildList(DepartmentVo departmentVo, Set<Long> managementDeptIdSet){
        if (departmentVo.getChild() == null){
            return;
        }
        Iterator it = departmentVo.getChild().iterator();
        while (it.hasNext()) {
            DepartmentVo department= (DepartmentVo) it.next();
            DepartmentVo departmentChild = new DepartmentVo();
            managementDeptIdSet.add(department.getId());
            BeanUtils.copyProperties(department, departmentChild);
            getChildList(departmentChild, managementDeptIdSet);
        }
    }

    /**
     * 范围筛选数据
     * @param query
     * @param doctorIdSet
     * @param page
     * @param singleSalesTiledVOPage
     * @return
     */
    private Page<SalesTiledVO> handelRangeFilter(SalesTiledQuery query,Set<Long> doctorIdSet, Page<SalesTiledVO> page,Page<SalesTiledVO> singleSalesTiledVOPage, List<SalesTiledVO> salesTiledVOList){
        QueryWrapper<SalesTiledVO> ew = buildRangeWrapper(query);
        Page<SalesTiledVO> salesTiledVOPage = new Page<>();
        if(singleSalesTiledVOPage == null && page != null){
            salesTiledVOPage = salesTiledMapper.selectRangeDataPage(page, doctorIdSet, query.getDateLte(), query.getDateGte(), ew);
            salesTiledVOList.addAll(salesTiledVOPage.getRecords());
        }else {
            salesTiledVOList.addAll(salesTiledMapper.selectRangeData(doctorIdSet, query.getDateLte(), query.getDateGte(), ew));
        }
        return salesTiledVOPage;
    }
    
    /**
     * 获取员工组织架构-员工信息
     *
     * @param repreName
     * @param unitName
     * @param doctorName
     * @param areaList
     * @return
     */
    private QueryWrapper<SalesTiledVO> buildWrapper(String repreName, String unitName, String employName, Boolean isAuthenticate, List<Long> areaList,Set<Long> deptIdSet,String erpId) {
        QueryWrapper<SalesTiledVO> entityWrapper = new QueryWrapper<>();
        entityWrapper.like(StringUtils.isNotBlank(repreName),"bui.user_name", repreName);
        entityWrapper.like(StringUtils.isNotBlank(unitName), "dh.name", unitName);
        entityWrapper.like(StringUtils.isNotBlank(employName), "d.name", employName);
        if(isAuthenticate != null){
            if(isAuthenticate){
                entityWrapper.eq("d.status", 1);
            }else{
                entityWrapper.ne("d.status", 1);
            }
        }
        entityWrapper.in(CollectionUtils.isNotEmpty(areaList),"dh.city_id",areaList);
        entityWrapper.eq("bud.ud_status", 0);
        entityWrapper.eq("bui.account_status", 0);
        entityWrapper.in(CollectionUtils.isNotEmpty(deptIdSet),"bui.department_id",deptIdSet).or().eq("bui.erp_id",erpId);
        return entityWrapper;
    }


    private QueryWrapper<SalesTiledVO> buildRangeWrapper(SalesTiledQuery query) {
        QueryWrapper<SalesTiledVO> entityWrapper = new QueryWrapper<>();
        Long allBingingPatientNumStart = query.getAllBingingPatientNumStart();
        Long allBingingPatientNumEnd = query.getAllBingingPatientNumEnd();
        String buyRecomNumStart = query.getBuyRecomNumStart();
        String buyRecomNumEnd = query.getBuyRecomNumEnd();
        String recomNumStart = query.getRecomNumStart();
        String recomNumEnd = query.getRecomNumEnd();
        Long newBingingPatientNumStart = query.getNewBingingPatientNumStart();
        Long newBingingPatientNumEnd = query.getNewBingingPatientNumEnd();
        
        //新增绑定患者数
        entityWrapper.ge(newBingingPatientNumStart !=null, "newBindPatientNum", newBingingPatientNumStart);
        entityWrapper.le(newBingingPatientNumEnd != null, "newBindPatientNum", newBingingPatientNumEnd);
        //销售单数
        entityWrapper.ge(StringUtils.isNotBlank(recomNumStart), "allRecomNum", recomNumStart);
        entityWrapper.le(StringUtils.isNotBlank(recomNumEnd), "allRecomNum", recomNumEnd);
        //付款销售单数
        entityWrapper.ge(StringUtils.isNotBlank(buyRecomNumStart), "buyRecomNum", buyRecomNumStart);
        entityWrapper.le(StringUtils.isNotBlank(buyRecomNumEnd), "buyRecomNum", buyRecomNumEnd);
        //总绑定客户数
        entityWrapper.ge(allBingingPatientNumStart != null, "allBingingPatientNum", allBingingPatientNumStart);
        entityWrapper.le(allBingingPatientNumEnd != null, "allBingingPatientNum", allBingingPatientNumEnd);
        return entityWrapper;
    }
    
}