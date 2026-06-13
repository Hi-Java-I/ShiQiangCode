package com.naiterui.ehp.bs.cms.modules.dataCenter.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.SortUtils;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployConverExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployDailyExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployOperExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.OperHomeDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.SalesHomeDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.EmployOperMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.ChildDeptHasRespresent;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.CurrentPeriodOrderPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.RepreDoctorPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.CommonService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.EmployOperService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.CityTileVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployCoverVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperComVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperDailyVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperHomeVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployeeSalesQueryVO;
import com.naiterui.ehp.bs.cms.modules.represent.dto.MyAndManagementDepartmentDTO;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.CMSMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.RepresentCommonMapper;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.represent.utils.DeptUtils;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.DeptMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.naiterui.ehp.bs.cms.common.constants.CacheConstants.REGIN_ACCOUNT;

/**
 * @Auther: lw
 * @Date: 2020/5/23
 * @Description:
 */
@Slf4j
@Service
public class EmployOperServiceImpl implements EmployOperService{

    @Autowired
    private CommonService commonService;
    @Autowired
    private EmployOperMapper employOperMapper;
    @Autowired
    private SortUtils sortUtils;
    @Autowired
    private RepresentCommonMapper representCommonMapper;
    @Autowired
    private RepresentCommonService representCommonService;
    
    @Override
    public PageVO<EmployDailyExcelDTO> queryDailyPage(EmployOperDailyVO query) throws BusinessException {
        if(query.getPageNo() == null){
            query.setPageNo(1);
        }
        if(query.getPageSize() == null){
            query.setPageSize(10);
        }
        //处理条件并转为DTO
        List<EmployDailyExcelDTO> employDailyList = dailyPageToDto(query);
        if(CollectionUtils.isEmpty(employDailyList)){
            //无数据的分页参数
            Page<EmployDailyExcelDTO> page = new Page<>(query.getPageNo(), query.getPageSize());
            PageVO<EmployDailyExcelDTO> emptPage = PageVO.toPageVo(page);
            return emptPage;
        }
        //除默认排序之外 都需要根据代表分组
        boolean isGroup = false;
        //销售单数为默认排序
        if(query.getOrderByField() == null){
            query.setOrderByField("recomNum");
            query.setOrderBy("desc");
            isGroup = true;
        }
        //排序
        List<EmployDailyExcelDTO> employDailyExcelList = sortUtils.sortEmployList(employDailyList, query.getOrderByField(), query.getOrderBy());
        return dailyPageUtil(query.getPageNo(), query.getPageSize(), employDailyExcelList, isGroup);
    }

    @Override
    public void exportDailyData(EmployOperDailyVO query, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        //处理条件并转为DTO
        List<EmployDailyExcelDTO> employDailyList = dailyPageToDto(query);
        List<EmployDailyExcelDTO> sortList = new ArrayList<>();
        if(!CollectionUtils.isEmpty(employDailyList)){
            //除默认排序之外 都需要根据代表分组
            boolean isGroup = false;
            //销售单数为默认排序
            if(query.getOrderByField() == null){
                query.setOrderByField("recomNum");
                query.setOrderBy("desc");
                isGroup = true;
            }
            //排序
            List<EmployDailyExcelDTO> employDailyExcelList = sortUtils.sortEmployList(employDailyList, query.getOrderByField(), query.getOrderBy());
            if(isGroup){
                employDailyExcelList.stream().collect(Collectors.groupingBy(EmployDailyExcelDTO::getRepreId))
                        .entrySet().stream().sorted(Map.Entry.comparingByKey()).forEachOrdered(b -> sortList.addAll(b.getValue()));
            }else {
                sortList.addAll(employDailyExcelList);
            }
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("员工日常数据", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), EmployDailyExcelDTO.class).sheet("员工日常数据").doWrite(sortList);
    }


    /**
     * 日常数据分页
     * @param pageNo
     * @param pageSize
     * @param list
     * @param isPreGroup
     * @return
     */
    public PageVO<EmployDailyExcelDTO> dailyPageUtil(int pageNo, int pageSize, List<EmployDailyExcelDTO> list,boolean isPreGroup){
        List<EmployDailyExcelDTO> pageList=list.stream().skip(((pageNo-1))*pageSize).limit (pageSize).collect(Collectors.toList());
        List<EmployDailyExcelDTO> sortList = new ArrayList<>();
        //代表分组
        if(isPreGroup){
            pageList.stream().collect(Collectors.groupingBy(EmployDailyExcelDTO::getRepreId))
                    .entrySet().stream().sorted(Map.Entry.comparingByKey()).forEachOrdered(b -> sortList.addAll(b.getValue()));
        }else{
            sortList.addAll(pageList);
        }
        //总数据量
        Integer size = list.size();
        return PageVO.toPageVo(sortList,size.longValue() , pageSize, pageNo);
    }

    @Override
    public PageVO<EmployOperExcelDTO> queryOperPage(EmployOperVO query) throws BusinessException {
        if(query.getPageNo() == null){
            query.setPageNo(1);
        }
        if(query.getPageSize() == null){
            query.setPageSize(10);
        }
        //处理条件并转为DTO
        List<EmployOperExcelDTO> employOperList = operToDto(query);
        if(CollectionUtils.isEmpty(employOperList)){
            //无数据的分页参数
            Page<EmployOperExcelDTO> page = new Page<>(query.getPageNo(), query.getPageSize());
            PageVO<EmployOperExcelDTO> emptPage = PageVO.toPageVo(page);
            return emptPage;
        }
        //除默认排序之外 都需要根据代表分组
        boolean isGroup = false;
        //销售单数为默认排序
        if(query.getOrderByField() == null){
            query.setOrderByField("recomNum");
            query.setOrderBy("desc");
            isGroup = true;
        }
        //排序
        List<EmployOperExcelDTO> employOperExcelList = sortUtils.sortEmployList(employOperList, query.getOrderByField(), query.getOrderBy());
        return toOperPageUtil(query.getPageNo(),query.getPageSize(),employOperExcelList,isGroup);
    }

    @Override
    public void exportOperList(EmployOperVO query, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        List<EmployOperExcelDTO> sortList = new ArrayList();
        //处理条件并转为DTO
        List<EmployOperExcelDTO> employOperList = operToDto(query);
        if(!CollectionUtils.isEmpty(employOperList)){
            //排序
            List<EmployOperExcelDTO> employOperExcelList = sortUtils.sortEmployList(employOperList, query.getOrderByField(), query.getOrderBy());
            //除默认排序之外 都需要根据代表分组
            boolean isGroup = false;
            //销售单数为默认排序
            if(query.getOrderByField() == null){
                query.setOrderByField("recomNum");
                query.setOrderBy("desc");
                isGroup = true;
            }
            if(isGroup){
                employOperExcelList.stream().collect(Collectors.groupingBy(EmployOperExcelDTO::getRepreId))
                        .entrySet().stream().sorted(Map.Entry.comparingByKey()).forEachOrdered(b -> sortList.addAll(b.getValue()));
            }else {
                sortList.addAll(employOperExcelList);
            }
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("员工运营数据", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), EmployOperExcelDTO.class).sheet("员工运营数据").doWrite(sortList);
    }


    @Override
    public PageVO<EmployConverExcelDTO> queryConverPage(EmployCoverVO query) {
        if(query.getPageNo() == null){
            query.setPageNo(1);
        }
        if(query.getPageSize() == null){
            query.setPageSize(10);
        }
        //查询数据并拼装为DTO
        List<EmployConverExcelDTO> employConverExcelList = coverToDTO(query);
        if(CollectionUtils.isEmpty(employConverExcelList)){
            //无数据的分页参数
            Page<EmployConverExcelDTO> page = new Page<>(query.getPageNo(), query.getPageSize());
            PageVO<EmployConverExcelDTO> emptPage = PageVO.toPageVo(page);
            return emptPage;
        }
        //除默认排序之外 都需要根据代表分组
        boolean isGroup = false;
        //销售单数为默认排序
        if(query.getOrderByField() == null){
            query.setOrderByField("recomNum");
            query.setOrderBy("desc");
            isGroup = true;
        }
        //排序
        List<EmployConverExcelDTO> employOperExcelList = sortUtils.sortEmployList(employConverExcelList, query.getOrderByField(), query.getOrderBy());
        return toConverPageUtil(query.getPageNo(),query.getPageSize(),employOperExcelList,isGroup);
    }

    @Override
    public void exportConverList(EmployCoverVO query, HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<EmployConverExcelDTO> sortList = new ArrayList();

        //查询数据并拼装为DTO
        List<EmployConverExcelDTO> employConverExcelList = coverToDTO(query);
        if(!CollectionUtils.isEmpty(employConverExcelList)){
            boolean isGroup = false;
            //销售单数为默认排序
            if(query.getOrderByField() == null){
                query.setOrderByField("recomNum");
                query.setOrderBy("desc");
                isGroup = true;
            }
            //排序
            List<EmployConverExcelDTO> employCoverExcelList = sortUtils.sortEmployList(employConverExcelList, query.getOrderByField(), query.getOrderBy());

            if(isGroup){
                employCoverExcelList.stream().collect(Collectors.groupingBy(EmployConverExcelDTO::getRepreId))
                        .entrySet().stream().sorted(Map.Entry.comparingByKey()).forEachOrdered(b -> sortList.addAll(b.getValue()));
            }else {
                sortList.addAll(employCoverExcelList);
            }
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("员工转换率数据", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), EmployConverExcelDTO.class).sheet("员工转换率数据").doWrite(sortList);
    }

    @Override
    public List<OperHomeDTO> home(PageParamsVO pageParamsVO, EmployOperHomeVO employHomeOperVO) throws BusinessException {
        //处理查询结束时间
        pageParamsVO.setDateLte(pageParamsVO.handleDataCenterDateLte());
        if(pageParamsVO.getDateGte() ==null || pageParamsVO.getDateGte().isEmpty()
                || DateUtils.getDateStringDiff(pageParamsVO.getDateGte(), pageParamsVO.getDateLte(), NewPageParamsVO.MONTH_TYPE) > 32){
            throw new BusinessException("查询数据时间需要在一个月之内");
        }
        JwtUser user = UserUtils.getUser();
        String erpId = user.getErpId();
        //管辖部门
        MyAndManagementDepartmentDTO managementDept = representCommonService.getManagementDept(erpId, OtherContants.ORGANIZATION_ONLY_MANAGEMENT_DEPT);
        List<Dept> managementDepartmentList = managementDept.getManagementDepartmentList();
        if (CollectionUtils.isNotEmpty(managementDepartmentList)) {
            List<OperHomeDTO> handleList = handldeHomeData(erpId, managementDepartmentList, pageParamsVO, employHomeOperVO);
            return BaseTree.listOperHomeDTOToTree(handleList);
        }
        return new ArrayList<>(0);
    }

    @Override
    public void homeExport(PageParamsVO pageParamsVO, EmployOperHomeVO employHomeOperVO,HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException {
        //处理查询结束时间
        pageParamsVO.setDateLte(pageParamsVO.handleDataCenterDateLte());
        if(pageParamsVO.getDateGte() ==null || pageParamsVO.getDateGte().isEmpty()
                || DateUtils.getDateStringDiff(pageParamsVO.getDateGte(), pageParamsVO.getDateLte(), NewPageParamsVO.MONTH_TYPE) > 32){
            throw new BusinessException("导出数据时间需要在一个月之内");
        }
        JwtUser user = UserUtils.getUser();
        String erpId = user.getErpId();
        List<OperHomeDTO> sortOperHomeDTOList = new ArrayList<>();
        //管辖部门
        MyAndManagementDepartmentDTO managementDept = representCommonService.getManagementDept(erpId, OtherContants.ORGANIZATION_ONLY_MANAGEMENT_DEPT);
        List<Dept> managementDepartmentList = managementDept.getManagementDepartmentList();
        if (CollectionUtils.isNotEmpty(managementDepartmentList)) {
            sortOperHomeDTOList = handldeHomeData(erpId, managementDepartmentList, pageParamsVO, employHomeOperVO);

            if(CollectionUtils.isNotEmpty(sortOperHomeDTOList)){
                List<Dept> deptList = BaseTree.listToTree(managementDepartmentList);
                Map<Long, List<OperHomeDTO>> listMap = sortOperHomeDTOList.stream().collect(Collectors.groupingBy(OperHomeDTO::getId));
                List<OperHomeDTO> sortList = new ArrayList<>();
                //遍历排序
                deptList.forEach(d->{
                    List<OperHomeDTO> operHomeDTOList = listMap.get(d.getId());
                    if(CollectionUtils.isNotEmpty(operHomeDTOList)){
                        sortList.add(operHomeDTOList.get(0));
                    }
                    recursion(d.getChildren(),sortList,listMap);
                });
                sortOperHomeDTOList = sortList;
            }
        }
        if(CollectionUtils.isEmpty(sortOperHomeDTOList)){
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("员工运营首页数据", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), OperHomeDTO.class).sheet("员工运营首页数据").doWrite(sortOperHomeDTOList);
    }

    /**
     * 递归数据
     * @param depts
     * @param sortList
     * @param listMap
     */
    public void recursion(List<? super BaseTree> depts,List<OperHomeDTO> sortList,Map<Long, List<OperHomeDTO>> listMap) {
        for (Object d : depts) {
            Dept dept = (Dept) d;
            List<OperHomeDTO> operHomeDTOList = listMap.get(dept.getId());
            if(CollectionUtils.isNotEmpty(operHomeDTOList)){
                sortList.add(operHomeDTOList.get(0));
            }
            List<? super BaseTree> children = dept.getChildren();
            if (CollectionUtils.isNotEmpty(children)) {
                recursion(children,sortList,listMap);
            }
        }
    }
    
    /**
     * 处理首页数据
     * @param erpId
     * @param pageParamsVO
     * @param employHomeOperVO
     * @return
     */
    private List<OperHomeDTO> handldeHomeData(String erpId, List<Dept> managementDepartmentList,PageParamsVO pageParamsVO, EmployOperHomeVO employHomeOperVO) {
        Set<Long> deptIdSet = managementDepartmentList.stream().map(Dept::getId).collect(Collectors.toSet());
        //员工管辖的部门下->查找部门的子部门
        Map<Long, Set<Long>> allSubdivisionMap = DeptUtils.getAllSubdivisions(erpId,deptIdSet);
        Set<Long> allSubdivisionSet = new HashSet<>();
        //所有子部门
        allSubdivisionMap.values().forEach(a -> allSubdivisionSet.addAll(a));
        //所有的部门
        allSubdivisionSet.addAll(deptIdSet);
        //构建查询参数
        QueryWrapper<EmployOperHomeVO> ew = buildHomeWrapper(allSubdivisionSet,pageParamsVO, employHomeOperVO);
        List<OperHomeDTO> operationHomeList = employOperMapper.selectOperHome(pageParamsVO.getDateGte(),pageParamsVO.getDateLte(),ew);
        List<OperHomeDTO> handleList = new ArrayList<>();
        Map<Long, List<Dept>> deptIdMap = managementDepartmentList.stream().collect(Collectors.groupingBy(Dept::getId));
        Map<Long, List<OperHomeDTO>> operHomeDeptIdMap = operationHomeList.stream().collect(Collectors.groupingBy(OperHomeDTO::getId));
        //部门代表
        List<ChildDeptHasRespresent> deptHasRespresentList = representCommonMapper.selectDeptHasRepresent(deptIdSet);
        Map<Long, List<ChildDeptHasRespresent>> deptIdRespresentMap = deptHasRespresentList.stream().collect(Collectors.groupingBy(ChildDeptHasRespresent::getDeptId));
        Boolean filter = employHomeOperVO.isFilter();
        //处理数据
        allSubdivisionMap.forEach((k1,v1)->{
            v1.add(k1);
            Long newBingingPatientNum = 0L;
            Long recomNum = 0L;
            Long saleNum = 0L;
            Long allBingingPatientNum = 0L;
            for (Long v2 : v1) {
                List<OperHomeDTO> list = operHomeDeptIdMap.get(v2);
                if(CollectionUtils.isNotEmpty(list)){
                    OperHomeDTO oper = list.get(0);
                    newBingingPatientNum += oper.getNewBingingPatientNum();
                    recomNum += oper.getRecomNum();
                    saleNum += oper.getSaleNum();
                    allBingingPatientNum += oper.getAllBingingPatientNum();
                }
            }
            List<ChildDeptHasRespresent> respresentList = deptIdRespresentMap.get(k1);
            Dept dept = deptIdMap.get(k1).get(0);
            String deptName = dept.getName();
            Long parentId = dept.getParentId();
            if(!filter){
                OperHomeDTO operHomeDTO = new OperHomeDTO(k1,parentId,deptName,newBingingPatientNum,recomNum,saleNum,allBingingPatientNum,CollectionUtils.isNotEmpty(respresentList));
                handleList.add(operHomeDTO);
            } else if(handleFilter(employHomeOperVO,newBingingPatientNum,recomNum,saleNum,allBingingPatientNum)){
                OperHomeDTO operHomeDTO = new OperHomeDTO(k1,parentId,deptName,newBingingPatientNum,recomNum,saleNum,allBingingPatientNum,CollectionUtils.isNotEmpty(respresentList));
                handleList.add(operHomeDTO);
            }
        });

        return handleList;
    }
    
    /**
     * 判断是否满足筛选条件
     * @param newBingingPatientNum
     * @param recomNum
     * @param saleNum
     * @param allBingingPatientNum
     */
    private Boolean handleFilter(EmployOperHomeVO employHomeOperVO, Long newBingingPatientNum, Long recomNum, Long saleNum, Long allBingingPatientNum){
        Long newBingingPatientNumStart = employHomeOperVO.getNewBingingPatientNumStart();
        Long newBingingPatientNumEnd = employHomeOperVO.getNewBingingPatientNumEnd();
        Long allBingingPatientNumStart = employHomeOperVO.getAllBingingPatientNumStart();
        Long allBingingPatientNumEnd = employHomeOperVO.getAllBingingPatientNumEnd();
        Long recomNumStart = employHomeOperVO.getRecomNumStart();
        Long recomNumEnd = employHomeOperVO.getRecomNumEnd();
        Long saleNumStart = employHomeOperVO.getSaleNumStart();
        Long saleNumEnd = employHomeOperVO.getSaleNumEnd();
        
        //判断是否有搜索
        if(newBingingPatientNumStart != null && newBingingPatientNumEnd != null){
            if(newBingingPatientNum < newBingingPatientNumStart || newBingingPatientNum > newBingingPatientNumEnd) {
                return false;
            }
        }else if(newBingingPatientNumStart != null){
            if(newBingingPatientNum < newBingingPatientNumStart) {
                return false;
            }
        }else if(newBingingPatientNumEnd != null){
            if(newBingingPatientNum > newBingingPatientNumEnd) {
                return false;
            }
        }
        
        if(recomNumStart != null && recomNumEnd != null){
            if(recomNum < recomNumStart || recomNum > recomNumEnd) {
                return false;
            }
        }else if(recomNumStart != null){
            if(recomNum < recomNumStart) {
                return false;
            }
        }else if(recomNumEnd != null){
            if(recomNum > recomNumEnd) {
                return false;
            }
        }
        
        if(saleNumStart != null && saleNumEnd != null){
            if(saleNum < saleNumStart || saleNum > saleNumEnd) {
                return false;
            }
        }else if(saleNumStart != null){
            if(saleNum < saleNumStart) {
                return false;
            }
        }else if(saleNumEnd != null){
            if(saleNum > saleNumEnd) {
                return false;
            }
        }
        
        if(allBingingPatientNumStart != null && allBingingPatientNumEnd != null){
            if(allBingingPatientNum < allBingingPatientNumStart || allBingingPatientNum > allBingingPatientNumEnd) {
                return false;
            }
        }else if(allBingingPatientNumStart != null){
            if(allBingingPatientNum < allBingingPatientNumStart) {
                return false;
            }
        }else if(allBingingPatientNumEnd != null){
            if(allBingingPatientNum > allBingingPatientNumEnd) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * 查询并转为DTO
     * @param query
     */
    private List<EmployConverExcelDTO> coverToDTO(EmployCoverVO query) {
        //代表，员工，单位，省份与城市搜索处理
        List<RepreDoctorPO> bussDoctorReleationList = handleFilter(query);
        if(CollectionUtils.isEmpty(bussDoctorReleationList)){
            return new ArrayList<>();
        }
        String dateGte = query.getDateGte();
        //处理查询结束时间
        String dateLte = handleDateLte(query);
        //需要查询的医生ids
        List<Long> selectDoctorIds = bussDoctorReleationList.stream().map(RepreDoctorPO::getDoctorId).distinct().collect(Collectors.toList());
        //构建筛选条件
        QueryWrapper<EmployCoverVO> firstPartWrapper = buildFirstPartWrapper(query);
        QueryWrapper<EmployCoverVO> secondPartWrapper = buildSecondPartWrapper(query);

        //是否注册成功,是否备案成功,总开单数,付款销售单数,付款销售单金额,付款客单价,总开单金额,开单客单价,备案通过世间
        List<EmployConverExcelDTO> coverFirstPartList = new ArrayList<>();
        //未付款销售单,未付款销售单金额,未付款客单价,咨询费总金额,上线首单时间
        List<EmployConverExcelDTO> coverSecondPartList = new ArrayList<>();
        //当期全退服务数，当期全退金额，当期部分退服务数，当期部分已退金额，当期部分未退金额
        List<EmployConverExcelDTO> coverThirdPartList = new ArrayList<>();
        //查询超过500 分每次500查
        List<List<Long>> partitionList = Lists.partition(selectDoctorIds, EmployeeSalesQueryVO.NUM);
        partitionList.forEach(p-> {
            List<EmployConverExcelDTO> firstList = employOperMapper.selectCoverFirstPart(dateGte, dateLte, p, firstPartWrapper);
            if(!CollectionUtils.isEmpty(firstList)){
                coverFirstPartList.addAll(firstList);
            }
            List<EmployConverExcelDTO> secondList = employOperMapper.selectCoverSecondPart(dateGte, dateLte, p, secondPartWrapper);
            if(!CollectionUtils.isEmpty(secondList)){
                coverSecondPartList.addAll(secondList);
            }
            
            List<EmployConverExcelDTO> thirdPartList = handleCurrentPeriodAllChargeBack(dateGte, dateLte, p);
            if(!CollectionUtils.isEmpty(thirdPartList)){
                coverThirdPartList.addAll(thirdPartList);
            }
        });

        
        //是否只是查询日期，那样就需要取全部代表数据
        boolean isAll = true;
        boolean firstPartHasFilter = firstPartWrapper.getSqlSegment() != null;
        boolean secondPartHasFilter = secondPartWrapper.getSqlSegment() != null;
        if(firstPartHasFilter || secondPartHasFilter){
            isAll = false;
        }
        //遍历bussDoctorReleationList,拼装为DTO
        return toCoverDTO(bussDoctorReleationList, coverFirstPartList, coverSecondPartList, coverThirdPartList,firstPartHasFilter,secondPartHasFilter,isAll);

    }

    /**
     * 转化率转拼接为DTO
     * @param bussDoctorReleationList
     * @param coverFirstPartList
     * @param coverSecondPartList
     * @param isAll
     * @return
     */
    private List<EmployConverExcelDTO> toCoverDTO(List<RepreDoctorPO> bussDoctorReleationList, List<EmployConverExcelDTO> coverFirstPartList,List<EmployConverExcelDTO> coverSecondPartList,List<EmployConverExcelDTO> coverThirdPartList,boolean firstPartHasFilter,boolean secondPartHasFilter,boolean isAll) {
        List<EmployConverExcelDTO> employeeSalesExcelList = new ArrayList<>();

        //<市/区，省市>
        Map<Long, CityTileVO> areaMap = commonService.handleCityProvince(bussDoctorReleationList.stream().map(RepreDoctorPO::getCityId).collect(Collectors.toList()));
        //是否注册成功,是否备案成功,总开单数,付款销售单数,付款销售单金额,付款客单价,总开单金额,开单客单价,备案通过世间map
        Map<Long, List<EmployConverExcelDTO>> firstPartMap = coverFirstPartList.stream().collect(Collectors.groupingBy(EmployConverExcelDTO::getDoctorId));
        Set<Long> firstPartDocIdSet = firstPartMap.keySet();
        //未付款销售单,未付款销售单金额,未付款客单价,咨询费总金额,上线首单时间
        Map<Long, List<EmployConverExcelDTO>> secondPartMap = coverSecondPartList.stream().collect(Collectors.groupingBy(EmployConverExcelDTO::getDoctorId));
        Set<Long> secondPartDocIdSet = secondPartMap.keySet();
        Map<Long, List<EmployConverExcelDTO>> thirdPartMap = coverThirdPartList.stream().collect(Collectors.groupingBy(EmployConverExcelDTO::getDoctorId));
        //过滤后的doctorId
        Set<Long> filterAfterDocId = new HashSet<>();
        if(firstPartHasFilter && secondPartHasFilter){
            firstPartDocIdSet.addAll(secondPartDocIdSet);
            filterAfterDocId= firstPartDocIdSet;
        }else if(firstPartHasFilter){
            filterAfterDocId = firstPartDocIdSet;
        }else if(secondPartHasFilter){
            filterAfterDocId = secondPartDocIdSet;
        }
        for (RepreDoctorPO re : bussDoctorReleationList) {
            List<EmployConverExcelDTO> firstList = firstPartMap.get(re.getDoctorId());
            List<EmployConverExcelDTO> secondList = secondPartMap.get(re.getDoctorId());
            List<EmployConverExcelDTO> thirdPartList = thirdPartMap.get(re.getDoctorId());
            //填充为新的DTO
            EmployConverExcelDTO employ = new EmployConverExcelDTO();
            //没有过滤取所有
            if (isAll) {
                employ.setEgion(re.getDepartmentName()).setRepreName(re.getRepreName()).setUnitName(re.getUnitName())
                        .setEmployName(re.getDoctorName());
                employ.setRepreId(re.getRepreId());
                //省市
                CityTileVO cityTileVO = areaMap.get(re.getCityId());
                if (cityTileVO != null) {
                    employ.setProviceName(cityTileVO.getProvinceName()).setCityName(cityTileVO.getCityName());
                }
            }

            if (!CollectionUtils.isEmpty(firstList)) {
                //是否注册成功,是否备案成功,总开单数,付款销售单数,付款销售单金额,付款客单价,总开单金额,开单客单价,备案时间
                EmployConverExcelDTO e = firstList.get(0);
                if(isAll || filterAfterDocId.contains(e.getDoctorId())){
                    if (!isAll) {
                        employ.setEgion(re.getDepartmentName()).setRepreName(re.getRepreName()).setUnitName(re.getUnitName())
                                .setEmployName(re.getDoctorName());
                        employ.setRepreId(re.getRepreId());
                        //省市
                        CityTileVO cityTileVO = areaMap.get(re.getCityId());
                        if (cityTileVO != null) {
                            employ.setProviceName(cityTileVO.getProvinceName()).setCityName(cityTileVO.getCityName());
                        }
                    }
                    employ.setCertStatusStr(e.getCertStatusStr()).setRecordStatusStr(e.getRecordStatusStr()).setRecomNum(e.getRecomNum()).setBuyRecomNum(e.getBuyRecomNum())
                            .setBuySales(e.getBuySales()).setBuyUnitSales(e.getBuyUnitSales()).setAllSales(e.getAllSales()).setAllUnitRecomSales(e.getAllUnitRecomSales()).setRecordedTime(e.getRecordedTime());
                }
            }

            if (!CollectionUtils.isEmpty(secondList)) {

                //未付款销售单,未付款销售单金额,未付款客单价,咨询费总金额,上线首单时间
                EmployConverExcelDTO e = secondList.get(0);
                if(isAll || filterAfterDocId.contains(e.getDoctorId())){{
                    if (!isAll) {
                        employ.setEgion(re.getDepartmentName()).setRepreName(re.getRepreName()).setUnitName(re.getUnitName())
                                .setEmployName(re.getDoctorName());
                        employ.setRepreId(re.getRepreId());
                        //省市
                        CityTileVO cityTileVO = areaMap.get(re.getCityId());
                        if (cityTileVO != null) {
                            employ.setProviceName(cityTileVO.getProvinceName()).setCityName(cityTileVO.getCityName());
                        }
                    }
                    employ.setNotBuyRecomNum(e.getNotBuyRecomNum()).setNotBuySales(e.getNotBuySales()).setNotBuyUnitSales(e.getNotBuyUnitSales())
                            .setInterviewSales(e.getInterviewSales()).setFirstOrderTime(e.getFirstOrderTime());
                }}
            }
            if(CollectionUtils.isNotEmpty(thirdPartList)){
                EmployConverExcelDTO e = thirdPartList.get(0);
                employ.setCurrentPeriodAllChargebackNum(e.getCurrentPeriodAllChargebackNum());
                employ.setCurrentPeriodAllChargebackAmount(e.getCurrentPeriodAllChargebackAmount());
                employ.setCurrentPeriodPartChargebackNum(e.getCurrentPeriodPartChargebackNum());
                employ.setCurrentPeriodPartChargebackAmount(e.getCurrentPeriodPartChargebackAmount());
                employ.setCurrentPeriodPartNoChargebackAmount(e.getCurrentPeriodPartNoChargebackAmount());
            }
            //有数据插入
            if (employ.getRepreId() != null) {
                employeeSalesExcelList.add(employ);
            }
        }
        return employeeSalesExcelList;
    }

    /**
     * 处理退单信息
     * @param dateGte
     * @param dateLte
     * @param doctorIdList
     * @return
     */
    private List<EmployConverExcelDTO> handleCurrentPeriodAllChargeBack(String dateGte,String dateLte,List<Long> doctorIdList) {
        List<EmployConverExcelDTO> thirdPartList = new ArrayList<>();
        List<CurrentPeriodOrderPO> thirdPartPOList = employOperMapper.selectCurrentPeriodOrder(dateGte, dateLte, doctorIdList);
        if(CollectionUtils.isNotEmpty(thirdPartPOList)){
            thirdPartPOList.stream().collect(Collectors.groupingBy(CurrentPeriodOrderPO::getDoctorId)).forEach((k,v)->{
                int size = v.size();
                List<CurrentPeriodOrderPO> noSpliteOrder = v.stream().filter(c -> c.getParentOrderSn() == null).collect(Collectors.toList());
                List<CurrentPeriodOrderPO> spliteOrder = v.stream().filter(c -> c.getParentOrderSn() != null).collect(Collectors.toList());

                List<CurrentPeriodOrderPO> spliteOrderPartChargeBackList = new ArrayList(size);
                List<CurrentPeriodOrderPO> spliteOrderPartNoChargeBackList = new ArrayList(size);
                List<CurrentPeriodOrderPO> spliteOrderAllChargeBackList = new ArrayList(size);
                List<CurrentPeriodOrderPO> noSpliteOrderAllChargeBackList = noSpliteOrder.stream().filter(c -> (c.getCancelReason() != null && c.getCancelReason() != 0) || (c.getReturned() != null && (c.getReturned() == 1 || c.getReturned() == 2))).collect(Collectors.toList());
                Map<String, List<CurrentPeriodOrderPO>> parentOrderSnMap = spliteOrder.stream().collect(Collectors.groupingBy(CurrentPeriodOrderPO::getParentOrderSn));
                parentOrderSnMap.forEach((k1,v1)->{
                    List<CurrentPeriodOrderPO> spliteOrderChargeBackList = v1.stream().filter(c -> (c.getCancelReason() != null && c.getCancelReason() != 0) || (c.getReturned() != null && (c.getReturned() == 1 || c.getReturned() == 2))).collect(Collectors.toList());
                    if(spliteOrderAllChargeBackList.size() == v1.size()){
                        spliteOrderAllChargeBackList.addAll(spliteOrderChargeBackList);
                    }else{
                        spliteOrderPartChargeBackList.addAll(spliteOrderChargeBackList);
                        spliteOrderPartNoChargeBackList.addAll(v1.stream().filter(c -> (c.getCancelReason() != null && c.getCancelReason() == 0) && (c.getReturned() == null || c.getReturned() == 0)).collect(Collectors.toList()));
                    }
                });
                spliteOrderPartNoChargeBackList.addAll(noSpliteOrder.stream().filter(c -> (c.getCancelReason() != null && c.getCancelReason() == 0) && (c.getReturned() == null || c.getReturned() == 0)).collect(Collectors.toList()));
                spliteOrderAllChargeBackList.addAll(noSpliteOrderAllChargeBackList);
                //全退服务数
                long currentPeriodAllChargebackNum = spliteOrderAllChargeBackList.stream().map(s -> s.getRecomId()).distinct().count();
                //当期全退金额
                BigDecimal currentPeriodAllChargebackAmount = new BigDecimal("0");
                for (int i = 0; i < spliteOrderAllChargeBackList.size(); i++) {
                    currentPeriodAllChargebackAmount = currentPeriodAllChargebackAmount.add(new BigDecimal(spliteOrderAllChargeBackList.get(i).getSales()));
                }

                //部分退服务数
                long currentPeriodPartChargebackNum = spliteOrderPartChargeBackList.stream().map(s -> s.getRecomId()).distinct().count();

                //当期部分已退金额
                BigDecimal currentPeriodPartChargebackAmount = new BigDecimal("0");
                for (int i = 0; i < spliteOrderPartChargeBackList.size(); i++) {
                    currentPeriodPartChargebackAmount = currentPeriodPartChargebackAmount.add(new BigDecimal(spliteOrderPartChargeBackList.get(i).getSales()));
                }
                //当期部分未退金额
                BigDecimal currentPeriodPartNoChargebackAmount = new BigDecimal("0");
                for (int i = 0; i < spliteOrderPartNoChargeBackList.size(); i++) {
                    currentPeriodPartNoChargebackAmount = currentPeriodPartNoChargebackAmount.add(new BigDecimal(spliteOrderPartNoChargeBackList.get(i).getSales()));
                }
                EmployConverExcelDTO employConverExcelDTO = new EmployConverExcelDTO();
                employConverExcelDTO.setDoctorId(k);
                employConverExcelDTO.setCurrentPeriodAllChargebackNum(currentPeriodAllChargebackNum);
                employConverExcelDTO.setCurrentPeriodAllChargebackAmount(currentPeriodAllChargebackAmount.toString());
                employConverExcelDTO.setCurrentPeriodPartChargebackNum(currentPeriodPartChargebackNum);
                employConverExcelDTO.setCurrentPeriodPartChargebackAmount(currentPeriodPartChargebackAmount.toString());
                employConverExcelDTO.setCurrentPeriodPartNoChargebackAmount(currentPeriodPartNoChargebackAmount.toString());
                thirdPartList.add(employConverExcelDTO);
            });
        }
        return thirdPartList;
    }

    /**
     * 转化率第一部分sql过滤条件
     * @param query
     * @return
     */
    private QueryWrapper<EmployCoverVO> buildFirstPartWrapper(EmployCoverVO query) {
        QueryWrapper<EmployCoverVO> ew = new QueryWrapper<>();
        //总开单数
        ew.ge(StringUtils.isNotBlank(query.getRecomNumStart()), "recomNum", query.getRecomNumStart());
        ew.le(StringUtils.isNotBlank(query.getRecomNumEnd()), "recomNum", query.getRecomNumEnd());
        //付款销售单数
        ew.ge(StringUtils.isNotBlank(query.getBuyRecomNumStart()),"buyRecomNum",query.getBuyRecomNumStart());
        ew.le(StringUtils.isNotBlank(query.getBuyRecomNumEnd()),"buyRecomNum",query.getBuyRecomNumEnd());

        //付款销售单金额
        ew.ge(StringUtils.isNotBlank(query.getBuySalesStart()),"buySales",query.getBuySalesStart());
        ew.le(StringUtils.isNotBlank(query.getBuySalesEnd()),"buySales",query.getBuySalesEnd());

        //付款客单价
        ew.ge(StringUtils.isNotBlank(query.getBuyUnitSalesStart()),"buyUnitSales",query.getBuyUnitSalesStart());
        ew.le(StringUtils.isNotBlank(query.getBuyUnitSalesEnd()),"buyUnitSales",query.getBuyUnitSalesEnd());

        //总开单金额
        ew.ge(StringUtils.isNotBlank(query.getAllSalesStart()),"allSales",query.getAllSalesStart());
        ew.le(StringUtils.isNotBlank(query.getAllSalesEnd()),"allSales",query.getAllSalesEnd());

        //开单客单价
        ew.ge(StringUtils.isNotBlank(query.getAllUnitRecomSalesStart()),"allUnitRecomSales",query.getAllUnitRecomSalesStart());
        ew.le(StringUtils.isNotBlank(query.getAllUnitRecomSalesEnd()),"allUnitRecomSales",query.getAllUnitRecomSalesEnd());

        //备案时间
        ew.ge(StringUtils.isNotBlank(query.getRecordTimeStart()),"recordedTime",query.getRecordTimeStart());
        ew.le(StringUtils.isNotBlank(query.getRecordTimeEnd()),"recordedTime",query.getRecordTimeEnd());

        ew.eq(StringUtils.isNotBlank(query.getCertStatusStr()),"certStatusStr",query.getCertStatusStr());
        ew.eq(StringUtils.isNotBlank(query.getRecordStatusStr()),"recordStatusStr",query.getRecordStatusStr());
        return ew;
    }

    /**
     * 转化率第二部分sql过滤条件
     * @param query
     * @return
     */
    private QueryWrapper<EmployCoverVO> buildSecondPartWrapper(EmployCoverVO query) {
        QueryWrapper<EmployCoverVO> ew = new QueryWrapper<>();
        //咨询费总金额
        ew.ge(StringUtils.isNotBlank(query.getInterviewSalesStart()),"interviewSales",query.getInterviewSalesStart());
        ew.le(StringUtils.isNotBlank(query.getInterviewSalesEnd()),"interviewSales",query.getInterviewSalesEnd());

        //上线首单时间
        ew.ge(StringUtils.isNotBlank(query.getFirstOrderTimeStart()),"firstOrderTime",query.getFirstOrderTimeStart());
        ew.le(StringUtils.isNotBlank(query.getFirstOrderTimeEnd()),"firstOrderTime",query.getFirstOrderTimeEnd());

        //未付款销售单
        ew.ge(StringUtils.isNotBlank(query.getNotBuyRecomNumStart()),"notBuyRecomNum",query.getNotBuyRecomNumStart());
        ew.le(StringUtils.isNotBlank(query.getNotBuyRecomNumEnd()),"notBuyRecomNum",query.getNotBuyRecomNumEnd());
        //未付款销售单金额
        ew.ge(StringUtils.isNotBlank(query.getNotBuySalesStart()),"notBuySales",query.getNotBuySalesStart());
        ew.le(StringUtils.isNotBlank(query.getNotBuySalesEnd()),"notBuySales",query.getNotBuySalesEnd());
        //未付款客单价
        ew.ge(StringUtils.isNotBlank(query.getNotBuyUnitSalesStart()),"notBuyUnitSales",query.getNotBuyUnitSalesStart());
        ew.le(StringUtils.isNotBlank(query.getNotBuyUnitSalesEnd()),"notBuyUnitSales",query.getNotBuyUnitSalesEnd());
        return ew;
    }

    private List<EmployOperExcelDTO> operToDto(EmployOperVO query) throws BusinessException {
        //代表，员工，单位，省份与城市搜索处理
        List<RepreDoctorPO> bussDoctorReleationList = handleFilter(query);
        if(CollectionUtils.isEmpty(bussDoctorReleationList)){
            return new ArrayList<>();
        }
        String dateGte = query.getDateGte();
        //处理查询结束时间
        String dateLte = handleDateLte(query);
        if(query.getDateGte() ==null || query.getDateGte().isEmpty() || DateUtils.getDateStringDiff(query.getDateGte(), query.getDateLte(), NewPageParamsVO.MONTH_TYPE) > 32){
            throw new BusinessException("查询数据时间需要在一个月之内");
        }
        //需要查询的医生ids
        List<Long> selectDoctorIds = bussDoctorReleationList.stream().map(RepreDoctorPO::getDoctorId).distinct().collect(Collectors.toList());
        //构建筛选条件
        QueryWrapper<EmployOperVO> queryWrapper = buildOperEntityWrapper(query);
        //查询超过500 分每次500查
        List<List<Long>> partitionList = Lists.partition(selectDoctorIds, EmployeeSalesQueryVO.NUM);
        List<EmployOperExcelDTO> employOperExcelist = new ArrayList<>();
        partitionList.forEach(p->{
            List<EmployOperExcelDTO> employList = employOperMapper.selectOperPage(dateGte, dateLte, p, queryWrapper);
            if(!CollectionUtils.isEmpty(employList)){
                employOperExcelist.addAll(employList);
            }
        });
        //查询销售数据
        //没有过滤，就取所有代表
        boolean isAll = (queryWrapper.getSqlSegment() == null);
        return toOperDTO(bussDoctorReleationList, employOperExcelist,isAll);
    }

    /**
     * 运营数据分页
     * @param pageNo
     * @param pageSize
     * @param list
     * @param isPreGroup
     * @return
     */
    public PageVO<EmployOperExcelDTO> toOperPageUtil(int pageNo, int pageSize, List<EmployOperExcelDTO> list,boolean isPreGroup){
        List<EmployOperExcelDTO> pageList=list.stream().skip(((pageNo-1))*pageSize).limit (pageSize).collect(Collectors.toList());
        List<EmployOperExcelDTO> sortList = new ArrayList<>();
        //代表分组
        if(isPreGroup){
            pageList.stream().collect(Collectors.groupingBy(EmployOperExcelDTO::getRepreId))
                    .entrySet().stream().sorted(Map.Entry.comparingByKey()).forEachOrdered(b -> sortList.addAll(b.getValue()));
        }else{
            sortList.addAll(pageList);
        }
        //总数据量
        Integer size = list.size();
        return PageVO.toPageVo(sortList,size.longValue() , pageSize, pageNo);
    }

    /**
     * 转换率数据分页
     * @param pageNo
     * @param pageSize
     * @param list
     * @param isPreGroup
     * @return
     */
    public PageVO<EmployConverExcelDTO> toConverPageUtil(int pageNo, int pageSize, List<EmployConverExcelDTO> list,boolean isPreGroup){
        List<EmployConverExcelDTO> pageList=list.stream().skip(((pageNo-1))*pageSize).limit (pageSize).collect(Collectors.toList());
        List<EmployConverExcelDTO> sortList = new ArrayList<>();
        //代表分组
        if(isPreGroup){
            pageList.stream().collect(Collectors.groupingBy(EmployConverExcelDTO::getRepreId))
                    .entrySet().stream().sorted(Map.Entry.comparingByKey()).forEachOrdered(b -> sortList.addAll(b.getValue()));
        }else{
            sortList.addAll(pageList);
        }
        //总数据量
        Integer size = list.size();
        return PageVO.toPageVo(sortList,size.longValue() , pageSize, pageNo);
    }

    /**
     * 构建运营数据过滤器
     * @param query
     * @return
     */
    private QueryWrapper<EmployOperVO> buildOperEntityWrapper(EmployOperVO query) {
        QueryWrapper<EmployOperVO> entityWrapper = new QueryWrapper<>();
        //问诊量
        entityWrapper.ge(StringUtils.isNotBlank(query.getInterviewNumStart()), "interviewNum", query.getInterviewNumStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getInterviewNumEnd()), "interviewNum", query.getInterviewNumEnd());

        //复诊量
        entityWrapper.ge(StringUtils.isNotBlank(query.getReferNumStart()), "referNum", query.getReferNumStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getReferNumEnd()), "referNum", query.getReferNumEnd());

        //员工开单数
        entityWrapper.ge(StringUtils.isNotBlank(query.getRecomNumStart()), "recomNum", query.getRecomNumStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getRecomNumEnd()), "recomNum", query.getRecomNumEnd());
        //付款销售单数
        entityWrapper.ge(StringUtils.isNotBlank(query.getBuyRecomNumStart()), "bugRecomNum", query.getBuyRecomNumStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getBuyRecomNumEnd()), "bugRecomNum", query.getBuyRecomNumEnd());
        //员工总销售额
        entityWrapper.ge(StringUtils.isNotBlank(query.getSalesStart()), "sales", query.getSalesStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getSalesEnd()), "sales", query.getSalesEnd());
        //总咨询费
        entityWrapper.ge(StringUtils.isNotBlank(query.getInterviewSalesStart()), "interviewSales", query.getInterviewSalesStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getInterviewSalesEnd()), "interviewSales", query.getInterviewSalesEnd());
        return entityWrapper;
    }

    /**
     * 处理日常数据条件并转为DTO
     * @param query
     * @return
     */
    private List<EmployDailyExcelDTO> dailyPageToDto(EmployOperDailyVO query) throws BusinessException {
        //代表，员工，单位，省份与城市搜索处理
        List<RepreDoctorPO> bussDoctorReleationList = handleFilter(query);
        if(CollectionUtils.isEmpty(bussDoctorReleationList)){
            return new ArrayList<>();
        }
        String dateGte = query.getDateGte();
        //处理查询结束时间
        String dateLte = handleDateLte(query);
        if(query.getDateGte() ==null || query.getDateGte().isEmpty()
                || DateUtils.getDateStringDiff(query.getDateGte(), query.getDateLte(), NewPageParamsVO.MONTH_TYPE) > 32){
            throw new BusinessException("查询数据时间需要在一个月之内");
        }
        //需要查询的医生ids
        List<Long> selectDoctorIds = bussDoctorReleationList.stream().map(RepreDoctorPO::getDoctorId).distinct().collect(Collectors.toList());
        //构建筛选条件
        QueryWrapper<EmployOperDailyVO> queryWrapper = buildDailyEntityWrapper(query);
        //查询销售数据
        List<EmployDailyExcelDTO> employDailyList = new ArrayList<>();
        //查询超过500 分每次500查
        List<List<Long>> partitionList = Lists.partition(selectDoctorIds, EmployeeSalesQueryVO.NUM);
        partitionList.forEach(p->{
            List<EmployDailyExcelDTO> selectDTOList = employOperMapper.selectOperDailPage(dateGte, dateLte, p, queryWrapper);
            if(!CollectionUtils.isEmpty(selectDTOList)){
                employDailyList.addAll(selectDTOList);
            }
        });
        //转换为DTO
        return toDailyDTO(bussDoctorReleationList, employDailyList);
    }

















    private List<EmployDailyExcelDTO> toDailyDTO(List<RepreDoctorPO> bussDoctorReleationList, List<EmployDailyExcelDTO> employDailyList){
        List<EmployDailyExcelDTO> employeeSalesExcelList = new ArrayList<>();

        //<市/区，省市>
        Map<Long, CityTileVO> areaMap = commonService.handleCityProvince(bussDoctorReleationList.stream().map(RepreDoctorPO::getCityId).collect(Collectors.toList()));
        Map<Long, List<EmployDailyExcelDTO>> docSaleMap = employDailyList.stream().collect(Collectors.groupingBy(EmployDailyExcelDTO::getDoctorId));
        bussDoctorReleationList.forEach(re->{
            //销售额度
            List<EmployDailyExcelDTO> dailyList = docSaleMap.get(re.getDoctorId());
            if(!CollectionUtils.isEmpty(dailyList)){
                dailyList.forEach(sa->{
                    EmployDailyExcelDTO employ= new EmployDailyExcelDTO();
                    employ.setEgion(re.getDepartmentName()).setRepreName(re.getRepreName()).setUnitName(re.getUnitName())
                            .setEmployName(re.getDoctorName());
                    employ.setRepreId(re.getRepreId());
                    //省市
                    CityTileVO cityTileVO = areaMap.get(re.getCityId());
                    if(cityTileVO != null){
                        employ.setProviceName(cityTileVO.getProvinceName()).setCityName(cityTileVO.getCityName());
                    }
                    employ.setNewBindNum(sa.getNewBindNum()).setRecomNum(sa.getRecomNum()).setBugRecomNum(sa.getBugRecomNum())
                            .setConverRate(sa.getConverRate()).setCertStatusStr(sa.getCertStatusStr())
                            .setAllPatientNum(sa.getAllPatientNum());
                    //备案通过后
                    if(sa.getRecordStatus() !=null && (sa.getRecordStatus() == recordStatus || sa.getRecordStatus() == agreeRecordStatus)){
                        employ.setRecordedTime(sa.getRecordedTime());
                    }
                    employeeSalesExcelList.add(employ);
                });
            }
        });
        return employeeSalesExcelList;
    }

    private QueryWrapper<EmployOperDailyVO> buildDailyEntityWrapper(EmployOperDailyVO query) {
        QueryWrapper<EmployOperDailyVO> entityWrapper = new QueryWrapper<>();
        //新增绑定患者数
        entityWrapper.ge(StringUtils.isNotBlank(query.getNewBindNumStart()), "newBindNum", query.getNewBindNumStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getNewBindNumEnd()), "newBindNum", query.getNewBindNumEnd());
        //销售单数
        entityWrapper.ge(StringUtils.isNotBlank(query.getRecomNumStart()), "recomNum", query.getRecomNumStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getRecomNumEnd()), "recomNum", query.getRecomNumEnd());
        //付款销售单数
        entityWrapper.ge(StringUtils.isNotBlank(query.getBuyRecomNumStart()), "bugRecomNum", query.getBuyRecomNumStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getBuyRecomNumEnd()), "bugRecomNum", query.getBuyRecomNumEnd());
        //总绑定客户数
        entityWrapper.ge(StringUtils.isNotBlank(query.getAllPatientNumStart()), "allPatientNum", query.getAllPatientNumStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getAllPatientNumEnd()), "allPatientNum", query.getAllPatientNumEnd());
        entityWrapper.eq(StringUtils.isNotBlank(query.getCertStatusStr()),"certStatusStr",query.getCertStatusStr());
        return entityWrapper;
    }

    private List<EmployOperExcelDTO> toOperDTO(List<RepreDoctorPO> bussDoctorReleationList, List<EmployOperExcelDTO> employDailyList,boolean isAll){
        List<EmployOperExcelDTO> employeeSalesExcelList = new ArrayList<>();

        //<市/区，省市>
        Map<Long, CityTileVO> areaMap = commonService.handleCityProvince(bussDoctorReleationList.stream().map(RepreDoctorPO::getCityId).collect(Collectors.toList()));
        Map<Long, List<EmployOperExcelDTO>> docSaleMap = employDailyList.stream().collect(Collectors.groupingBy(EmployOperExcelDTO::getDoctorId));
        bussDoctorReleationList.forEach(re->{
            //销售额度
            List<EmployOperExcelDTO> dailyList = docSaleMap.get(re.getDoctorId());
            if(!CollectionUtils.isEmpty(dailyList)){
                dailyList.forEach(sa->{
                    EmployOperExcelDTO employ= new EmployOperExcelDTO();
                    employ.setEgion(re.getDepartmentName()).setRepreName(re.getRepreName()).setUnitName(re.getUnitName())
                            .setEmployName(re.getDoctorName());
                    employ.setRepreId(re.getRepreId());
                    //省市
                    CityTileVO cityTileVO = areaMap.get(re.getCityId());
                    if(cityTileVO != null){
                        employ.setProviceName(cityTileVO.getProvinceName()).setCityName(cityTileVO.getCityName());
                    }
                    employ.setInterviewNum(sa.getInterviewNum()).setReferNum(sa.getReferNum()).setRecomNum(sa.getRecomNum())
                            .setBugRecomNum(sa.getBugRecomNum()).setSales(sa.getSales()).setInterviewSales(sa.getInterviewSales());
                    employeeSalesExcelList.add(employ);
                });
            }else if(isAll){
                EmployOperExcelDTO employ= new EmployOperExcelDTO();
                employ.setEgion(re.getDepartmentName()).setRepreName(re.getRepreName()).setUnitName(re.getUnitName())
                        .setEmployName(re.getDoctorName());
                employ.setRepreId(re.getRepreId());
                //省市
                CityTileVO cityTileVO = areaMap.get(re.getCityId());
                if(cityTileVO != null){
                    employ.setProviceName(cityTileVO.getProvinceName()).setCityName(cityTileVO.getCityName());
                }
                employeeSalesExcelList.add(employ);
            }
        });
        return employeeSalesExcelList;
    }

    /**
     * 代表，员工，单位，省份与城市搜索处理
     * @param query
     * @return
     */
    private List<RepreDoctorPO> handleFilter(EmployOperComVO query){
        List<RepreDoctorPO> emptyList = new ArrayList<>(1);
        Long deptId = null;
        String deptIdStr = query.getDeptId();
        //之所以这样处理，是因为前端会传":deptId"
        try{
            deptId = Long.valueOf(deptIdStr);
        }catch (Exception e){

        }
        if(deptId == null){
            Long userId = UserUtils.getUser().getId();
            //缓存获取用户部门
            String depId = RedisUtil.hashOps().hget(REGIN_ACCOUNT, String.valueOf(userId));
            if(depId == null){
                return emptyList;
            }
            deptId = Long.valueOf(depId);
        }
        //获取医药代表，医生，医院，区
        List<RepreDoctorPO> bussDoctorReleationList = new ArrayList<>();
        if(RedisUtil.keyOps().existsKey("data_center_old")){
            bussDoctorReleationList = commonService.getBussinessDoctorReleation(deptId);
        }else{
            bussDoctorReleationList = commonService.getBussinessDoctorReleationNew(deptId);
        }

        //模糊查询代表
        //代表姓名
        String repreName = query.getRepreName();
        if(!StringUtils.isEmpty(repreName)){
            bussDoctorReleationList = bussDoctorReleationList.stream().filter(b -> b.getRepreName() != null && b.getRepreName().contains(repreName)).collect(Collectors.toList());
        }
        //没有代表就无数据
        if(CollectionUtils.isEmpty(bussDoctorReleationList)){
            return emptyList;
        }

        //模糊查询单位
        //单位名称
        String unitName = query.getUnitName();
        if(!StringUtils.isEmpty(unitName)){
            bussDoctorReleationList = bussDoctorReleationList.stream().filter(b -> b.getUnitName() != null && b.getUnitName().contains(unitName)).collect(Collectors.toList());
        }
        //没有代表无数据
        if(CollectionUtils.isEmpty(bussDoctorReleationList)){
            return emptyList;
        }

        //模糊查询医生
        //医生姓名(员工)
        String doctorName = query.getDoctorName();
        if(!StringUtils.isEmpty(doctorName)){
            bussDoctorReleationList = bussDoctorReleationList.stream().filter(b -> b.getDoctorName() != null && b.getDoctorName().contains(doctorName)).collect(Collectors.toList());
        }
        //没有代表无数据
        if(CollectionUtils.isEmpty(bussDoctorReleationList)){
            return emptyList;
        }
        //所有的区
        List<Long> areaList = commonService.handleQueryCity(query.getCityIds());

        if(!CollectionUtils.isEmpty(areaList)){
            bussDoctorReleationList = bussDoctorReleationList.stream().filter(b -> areaList.contains(b.getCityId())).collect(Collectors.toList());
        }

        //没有代表无数据
        if(CollectionUtils.isEmpty(bussDoctorReleationList)){
            return emptyList;
        }

        return bussDoctorReleationList;
    }

    /**
     * 处理查询的结束日期
     * @param query
     * @return
     */
    private String handleDateLte(EmployOperComVO query){
        String dateLte = query.getDateLte();
        String dateType = query.getDateType();
        //处理日期
        if (StringUtils.isNotBlank(dateLte)) {
            //按日查询
            if (EmployOperDailyVO.DAY_TYPE.equals(dateType)) {
                return DateUtils.parseDateToString(DateUtils.plus(DateUtils.parseStrToDate(dateLte), 1, ChronoUnit.DAYS),DateUtils.DATE_FORMAT);
            } else if(EmployOperDailyVO.MONTH_TYPE.equals(dateType)){
                return DateUtils.parseDateToString(DateUtils.plus(DateUtils.parseStrToMonthDate(dateLte), 1, ChronoUnit.MONTHS),DateUtils.YEAR_MONTH_FORMAT);
            }
        }
        return null;
    }

    /**
     * 运营首页
     * @param pageParamsVO
     * @param employHomeOperVO
     * @return
     */
    private QueryWrapper<EmployOperHomeVO> buildHomeWrapper(Set<Long> deptIdList,PageParamsVO pageParamsVO,EmployOperHomeVO employHomeOperVO) {
        QueryWrapper<EmployOperHomeVO> ew = new QueryWrapper<>();
        //部门
        ew.in("bui.department_id",deptIdList);
        return ew;
    }
}