package com.naiterui.ehp.bs.cms.modules.dataCenter.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.base.Result;
import cn.strong.erp.query.model.StaffVo;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.feign.AssistantFeignClient;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.MailUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ProfileUtil;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.common.mapper.CityMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.*;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.EmployeeSalesMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.ChildDeptHasRespresent;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.EmployeeSalesPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.RepreDoctorPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.CommonService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.EmployeeSalesService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.CityTileVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmploySalesHomeVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployeeSalesQueryVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.RegionAccountLinkVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.CmsCityVO;
import com.naiterui.ehp.bs.cms.modules.report.EmailEnum;
import com.naiterui.ehp.bs.cms.modules.represent.dto.MyAndManagementDepartmentDTO;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IErpFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.IStaffFeignClient;
import com.naiterui.ehp.bs.cms.modules.represent.feign.plus.StaffFeignFacadeApiPlus;
import com.naiterui.ehp.bs.cms.modules.represent.feign.response.StaffDetailInfo;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.OrganizationMapper;
import com.naiterui.ehp.bs.cms.modules.represent.mapper.RepresentCommonMapper;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.represent.utils.DeptUtils;
import com.naiterui.ehp.bs.cms.modules.represent.vo.BsUserInfoVO;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.user.entity.DaDoctorAssistant;
import com.naiterui.ehp.bs.cms.modules.user.service.IDaDoctorAssistantService;
import com.naiterui.ehp.bs.cms.modules.user.vo.SimpleDaDoctorAssistantVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.naiterui.ehp.bs.cms.common.constants.CacheConstants.REGIN_ACCOUNT;

/**
 * @Auther: lw
 * @Date: 2020/5/23
 * @Description: 代表销售
 */
@Slf4j
@Service
public class EmployeeSalesServiceImpl implements EmployeeSalesService {

    @Autowired
    private EmployeeSalesMapper employeeSalesMapper;
    @Autowired
    private CityMapper cityMapper;
    @Autowired
    private CommonService commonService;
    @Autowired
    private RepresentCommonService representCommonService;
    @Autowired
    private RepresentCommonMapper representCommonMapper;

    @Autowired
    private AssistantFeignClient assistantFeignClient;
    @Value("${file.base.prefix}")
    private String fileBasePrefix;
    @Autowired
    private OrganizationMapper organizationMapper;
    @Autowired
    private  IStaffFeignClient staffFeignClient;
    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;
    @Autowired
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Resource
    private IErpFeignClient erpFeignClient;

    @Value("${erp.dept.parent.deptIds:1434}")
    private String parentDeptIds;

    @Value("${erp.batch.request.size:100}")
    private Integer splitSize;

    @Resource
    private StaffFeignFacadeApiPlus staffFeignFacadeApiPlus;

    @Override
    public PageVO<EmployeeSalesExcelDTO> queryPage(EmployeeSalesQueryVO employeeSalesQueryVO) throws BusinessException {
        if (employeeSalesQueryVO.getPageNo() == null) {
            employeeSalesQueryVO.setPageNo(1);
        }
        if (employeeSalesQueryVO.getPageSize() == null) {
            employeeSalesQueryVO.setPageSize(10);
        }
        //前置筛选（代表，单位，员工姓名，省份，城市）和转为DTO
        List<EmployeeSalesExcelDTO> employeeSalesExcelList = preScreToDto(employeeSalesQueryVO);
        if (CollectionUtils.isEmpty(employeeSalesExcelList)) {
            //无数据的分页参数
            Page<EmployeeSalesExcelDTO> page = new Page<>(employeeSalesQueryVO.getPageNo(), employeeSalesQueryVO.getPageSize());
            PageVO<EmployeeSalesExcelDTO> emptPage = PageVO.toPageVo(page);
            return emptPage;
        }
        //需要代表分组
        List<Integer> isPreGroup = new ArrayList<>(1);
        //药品销售额排序处理     
        List<EmployeeSalesExcelDTO> employeeSalesExcelDTOList = handleToFilter(employeeSalesExcelList, employeeSalesQueryVO, isPreGroup);
        //分页
        PageVO<EmployeeSalesExcelDTO> pageVO = pageUtil(employeeSalesQueryVO.getPageNo(), employeeSalesQueryVO.getPageSize(), employeeSalesExcelDTOList, CollectionUtils.isEmpty(isPreGroup));
        return pageVO;
    }

    @Override
    public void export(EmployeeSalesQueryVO employeeSalesQueryVO, HttpServletRequest request, HttpServletResponse response) throws Exception {
        //前置筛选（代表，单位，员工姓名，省份，城市）和转为DTO
        List<EmployeeSalesExcelDTO> employeeSalesExcelList = preScreToDto(employeeSalesQueryVO);
        //无数据表示需要代表分组
        List<Integer> isPreGroup = new ArrayList<>(1);
        //药品销售额排序处理     
        List<EmployeeSalesExcelDTO> employeeSalesExcelDTOList = handleToFilter(employeeSalesExcelList, employeeSalesQueryVO, isPreGroup);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("员工销售数据", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), EmployeeSalesExcelDTO.class).sheet("员工销售数据").doWrite(employeeSalesExcelDTOList);
    }

    @Override
    public List<CmsCityVO> getCity() {
        List<CmsCityVO> cmsCityVOList = BaseTree.toCmsCityTree(cityMapper.findCmsAll());
        //获取省市，去掉子集
        List<CmsCityVO> cmsProviceCityList = new ArrayList<>();
        cmsCityVOList.forEach(province -> {
            //转换后的市
            List<CmsCityVO> cityList = new ArrayList<>();
            //市
            List<CmsCityVO> cityChildList = province.getChildren();
            cityChildList.forEach(c2 -> {
                CmsCityVO cmsCityVO = new CmsCityVO();
                cmsCityVO.setValue(c2.getValue());
                cmsCityVO.setLabel(c2.getLabel());
                cityList.add(cmsCityVO);
            });
            CmsCityVO cmsProvinceVO = new CmsCityVO();
            cmsProvinceVO.setValue(province.getValue());
            cmsProvinceVO.setLabel(province.getLabel());
            cmsProvinceVO.setChildren(cityList);
            cmsProviceCityList.add(cmsProvinceVO);
        });
        return cmsProviceCityList;
    }

    /**
     * 前置筛选（代表，单位，员工姓名，省份，城市）和转为DTO
     *
     * @param employeeSalesQueryVO
     */
    private List<EmployeeSalesExcelDTO> preScreToDto(EmployeeSalesQueryVO employeeSalesQueryVO) throws BusinessException {
        List<EmployeeSalesExcelDTO> emptyList = new ArrayList<>(1);
        Long deptId = null;
        String deptIdStr = employeeSalesQueryVO.getDeptId();
        //之所以这样处理，是因为前端会传":deptId"
        try {
            deptId = Long.valueOf(deptIdStr);
        } catch (Exception e) {

        }
        if (deptId == null) {
            Long userId = UserUtils.getUser().getId();
            //缓存获取用户部门
            String depId = RedisUtil.hashOps().hget(REGIN_ACCOUNT, String.valueOf(userId));
            if (depId == null) {
                return emptyList;
            }
            deptId = Long.valueOf(depId);
        }
        //获取医药代表，医生，医院，区
        List<RepreDoctorPO> bussDoctorReleationList = new ArrayList<>();
        if (RedisUtil.keyOps().existsKey("data_center_old")) {
            bussDoctorReleationList = commonService.getBussinessDoctorReleation(deptId);
        } else {
            bussDoctorReleationList = commonService.getBussinessDoctorReleationNew(deptId);
        }

        //模糊查询代表
        //代表姓名
        String repreName = employeeSalesQueryVO.getRepreName();
        if (!StringUtils.isEmpty(repreName)) {
            bussDoctorReleationList = bussDoctorReleationList.stream().filter(b -> b.getRepreName() != null && b.getRepreName().contains(repreName)).collect(Collectors.toList());
        }
        //没有代表就无数据
        if (CollectionUtils.isEmpty(bussDoctorReleationList)) {
            return emptyList;
        }

        //模糊查询单位
        //单位名称
        String unitName = employeeSalesQueryVO.getUnitName();
        if (!StringUtils.isEmpty(unitName)) {
            bussDoctorReleationList = bussDoctorReleationList.stream().filter(b -> b.getUnitName() != null && b.getUnitName().contains(unitName)).collect(Collectors.toList());
        }
        //没有代表无数据
        if (CollectionUtils.isEmpty(bussDoctorReleationList)) {
            return emptyList;
        }

        //模糊查询医生
        //医生姓名
        String doctorName = employeeSalesQueryVO.getEmployName();
        if (!StringUtils.isEmpty(doctorName)) {
            bussDoctorReleationList = bussDoctorReleationList.stream().filter(b -> b.getDoctorName() != null && b.getDoctorName().contains(doctorName)).collect(Collectors.toList());
        }
        //没有代表无数据
        if (CollectionUtils.isEmpty(bussDoctorReleationList)) {
            return emptyList;
        }
        //所有的区
        List<Long> areaList = commonService.handleQueryCity(employeeSalesQueryVO.getCityIds());

        if (CollectionUtils.isNotEmpty(areaList)) {
            bussDoctorReleationList = bussDoctorReleationList.stream().filter(b -> areaList.contains(b.getCityId())).collect(Collectors.toList());
        }

        //没有代表无数据
        if (CollectionUtils.isEmpty(bussDoctorReleationList)) {
            return emptyList;
        }

        //需要查询的医生ids
        List<Long> selectDoctorIds = bussDoctorReleationList.stream().map(RepreDoctorPO::getDoctorId).distinct().collect(Collectors.toList());
        String dateGte = employeeSalesQueryVO.getDateGte();
        //处理截至日期
        String dateLte = handleDateLte(employeeSalesQueryVO);
        if(employeeSalesQueryVO.getDateGte() ==null || employeeSalesQueryVO.getDateGte().isEmpty()
                || DateUtils.getDateStringDiff(employeeSalesQueryVO.getDateGte(), employeeSalesQueryVO.getDateLte(), NewPageParamsVO.MONTH_TYPE) > 32){
            throw new BusinessException("查询数据时间需要在一个月之内");
        }
        //查询销售数据
        List<EmployeeSalesPO> employeeSalesList = new ArrayList<>();
        //查询超过500 分每次500查
        List<List<Long>> partitionList = Lists.partition(selectDoctorIds, EmployeeSalesQueryVO.NUM);
        partitionList.forEach(p -> {
            List<EmployeeSalesPO> emplList = employeeSalesMapper.selectEmployeeSalesPage(p, dateGte, dateLte);
            if (!CollectionUtils.isEmpty(emplList)) {
                employeeSalesList.addAll(emplList);
            }
        });
        //转换为DTO
        return handleToDTO(bussDoctorReleationList, employeeSalesList, employeeSalesQueryVO);
    }

    /**
     * 处理为DTO
     *
     * @param bussDoctorReleationList
     * @param employeeSalesList
     * @return
     */
    private List<EmployeeSalesExcelDTO> handleToDTO(List<RepreDoctorPO> bussDoctorReleationList, List<EmployeeSalesPO> employeeSalesList, EmployeeSalesQueryVO eq) {
        List<EmployeeSalesExcelDTO> employeeSalesExcelList = new ArrayList<>();

        //<市/区，省市>
        Map<Long, CityTileVO> areaMap = commonService.handleCityProvince(bussDoctorReleationList.stream().map(RepreDoctorPO::getCityId).collect(Collectors.toList()));
        Map<Long, List<EmployeeSalesPO>> docSaleMap = employeeSalesList.stream().collect(Collectors.groupingBy(EmployeeSalesPO::getDoctorId));
        bussDoctorReleationList.forEach(re -> {
            //销售额度
            List<EmployeeSalesPO> salesList = docSaleMap.get(re.getDoctorId());
            if (CollectionUtils.isNotEmpty(salesList)) {
                salesList.forEach(sa -> {
                    EmployeeSalesExcelDTO employ = new EmployeeSalesExcelDTO();
                    employ.setEgion(re.getDepartmentName()).setRepreName(re.getRepreName()).setUnitName(re.getUnitName())
                            .setEmployName(re.getDoctorName());
                    employ.setRepreId(re.getRepreId()).setErpId(re.getErpId());
                    //省市
                    CityTileVO cityTileVO = areaMap.get(re.getCityId());
                    if (cityTileVO != null) {
                        employ.setProviceName(cityTileVO.getProvinceName()).setCityName(cityTileVO.getCityName());
                    }
                    employ.setSkuId(sa.getSkuId()).setSkuName(sa.getSkuName()).setSales(new BigDecimal(sa.getSales()));
                    employeeSalesExcelList.add(employ);
                });
            } else {
                EmployeeSalesExcelDTO employ = new EmployeeSalesExcelDTO();
                employ.setEgion(re.getDepartmentName()).setRepreName(re.getRepreName()).setUnitName(re.getUnitName())
                        .setEmployName(re.getDoctorName());
                employ.setRepreId(re.getRepreId()).setErpId(re.getErpId());
                //省市
                CityTileVO cityTileVO = areaMap.get(re.getCityId());
                if (cityTileVO != null) {
                    employ.setProviceName(cityTileVO.getProvinceName()).setCityName(cityTileVO.getCityName());
                }
                employeeSalesExcelList.add(employ);
            }
        });
        return employeeSalesExcelList;
    }

    /**
     * 药品销售额排序处理
     *
     * @param employeeSalesExcelList
     * @param eq
     * @return
     */
    private List<EmployeeSalesExcelDTO> handleToFilter(List<EmployeeSalesExcelDTO> employeeSalesExcelList, EmployeeSalesQueryVO eq, List<Integer> isPreGroup) {
        //商品名称筛选
        if (StringUtils.isNotBlank(eq.getSkuName())) {
            employeeSalesExcelList = employeeSalesExcelList.stream().filter(e -> e.getSkuName() != null && e.getSkuName().contains(eq.getSkuName())).collect(Collectors.toList());
        }
        //销售额筛选
        Long salesStart = eq.getSalesStart();
        Long salesEnd = eq.getSalesEnd();
        if (salesStart != null) {
            employeeSalesExcelList = employeeSalesExcelList.stream().filter(e -> e.getSales() != null && e.getSales().longValue() >= salesStart).collect(Collectors.toList());
        }
        if (salesEnd != null) {
            employeeSalesExcelList = employeeSalesExcelList.stream().filter(e -> e.getSales() != null && e.getSales().longValue() <= salesEnd).collect(Collectors.toList());
        }
        String orderByField = eq.getOrderByField();
        String orderBy = eq.getOrderBy();
        isPreGroup.add(0);
        if (StringUtils.isNotBlank(orderByField)) {
            //药品排序
            if ("skuId".equals(orderByField)) {
                if (EmployeeSalesQueryVO.ORDER_ASC.equals(orderBy)) {
                    employeeSalesExcelList.sort(Comparator.comparing(EmployeeSalesExcelDTO::getSkuId, Comparator.nullsLast(Long::compareTo)));
                } else {
                    employeeSalesExcelList.sort(Comparator.comparing(EmployeeSalesExcelDTO::getSkuId, Comparator.nullsFirst(Long::compareTo)).reversed());
                }
            } else if ("sales".equals(orderByField)) {
                if (EmployeeSalesQueryVO.ORDER_ASC.equals(orderBy)) {
                    employeeSalesExcelList.sort(Comparator.comparing(EmployeeSalesExcelDTO::getSales));
                } else {
                    employeeSalesExcelList.sort(Comparator.comparing(EmployeeSalesExcelDTO::getSales).reversed());
                }
            }

        } else {
            employeeSalesExcelList.sort(Comparator.comparing(EmployeeSalesExcelDTO::getSales).reversed());
        }
        return employeeSalesExcelList;
    }

    /**
     * 转为page
     *
     * @param pageNo   第几页
     * @param pageSize 每页记录数
     * @param list     列表数据
     * @return
     */
    public PageVO<EmployeeSalesExcelDTO> pageUtil(int pageNo, int pageSize, List<EmployeeSalesExcelDTO> list, boolean isPreGroup) {
        List<EmployeeSalesExcelDTO> pageList = list.stream().skip(((pageNo - 1)) * pageSize).limit(pageSize).collect(Collectors.toList());
        List<EmployeeSalesExcelDTO> sortList = new ArrayList<>();
        //代表分组
        if (isPreGroup) {
            pageList.stream().collect(Collectors.groupingBy(EmployeeSalesExcelDTO::getRepreId))
                    .entrySet().stream().sorted(Map.Entry.comparingByKey()).forEachOrdered(b -> sortList.addAll(b.getValue()));
        } else {
            sortList.addAll(pageList);
        }
        //总数据量
        Integer size = list.size();
        return PageVO.toPageVo(sortList, size.longValue(), pageSize, pageNo);
    }

    @Override
    public void regionAccountLink(List<RegionAccountLinkVO> list) throws BusinessException {
        if (CollectionUtils.isEmpty(list)) {
            throw new BusinessException("参数错误");
        }
        list.forEach(l -> RedisUtil.hashOps().hset(REGIN_ACCOUNT, String.valueOf(l.getUserId()), String.valueOf(l.getDeptId())));
    }

    @Override
    public List<SalesHomeDTO> home(PageParamsVO pageParamsVO, EmploySalesHomeVO employSalesHomeVO) throws BusinessException {

        //处理查询结束时间
        pageParamsVO.setDateLte(pageParamsVO.handleDataCenterDateLte());
        if(pageParamsVO.getDateGte() ==null || pageParamsVO.getDateGte().isEmpty()
                || DateUtils.getDateStringDiff(pageParamsVO.getDateGte(), pageParamsVO.getDateLte(), NewPageParamsVO.MONTH_TYPE) > 32){
            throw new BusinessException("查询数据时间需要在一个月之内");
        }
        String erpId = UserUtils.getUser().getErpId();
        //所有部门
        MyAndManagementDepartmentDTO managementDept = representCommonService.getManagementDept(erpId, OtherContants.ORGANIZATION_ONLY_MANAGEMENT_DEPT);
        List<Dept> managementDepartmentList = managementDept.getManagementDepartmentList();
        if (CollectionUtils.isNotEmpty(managementDepartmentList)) {
            List<SalesHomeDTO> handleList = handldeHomeData(erpId, managementDepartmentList, pageParamsVO, employSalesHomeVO);
            return BaseTree.listSalesHomeDTOToTree(handleList);
        }
        return new ArrayList<>(0);
    }

    @Override
    public void homeExport(PageParamsVO pageParamsVO, EmploySalesHomeVO employSalesHomeVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {

        //处理查询结束时间
        pageParamsVO.setDateLte(pageParamsVO.handleDataCenterDateLte());
        if(pageParamsVO.getDateGte() ==null || pageParamsVO.getDateGte().isEmpty()
                || DateUtils.getDateStringDiff(pageParamsVO.getDateGte(), pageParamsVO.getDateLte(), NewPageParamsVO.MONTH_TYPE) > 32){
            throw new BusinessException("导出数据时间需要在一个月之内");
        }
        JwtUser user = UserUtils.getUser();
        String erpId = user.getErpId();
        List<SalesHomeDTO> sortSalesHomeDTOList = new ArrayList<>();
        //所有部门
        MyAndManagementDepartmentDTO managementDept = representCommonService.getManagementDept(erpId, OtherContants.ORGANIZATION_ONLY_MANAGEMENT_DEPT);
        List<Dept> managementDepartmentList = managementDept.getManagementDepartmentList();
        if (CollectionUtils.isNotEmpty(managementDepartmentList)) {
            //处理首页数据
            sortSalesHomeDTOList = handldeHomeData(erpId, managementDepartmentList, pageParamsVO, employSalesHomeVO);
            if (CollectionUtils.isNotEmpty(sortSalesHomeDTOList)) {
                List<Dept> deptList = BaseTree.listToTree(managementDepartmentList);
                Map<Long, List<SalesHomeDTO>> listMap = sortSalesHomeDTOList.stream().collect(Collectors.groupingBy(SalesHomeDTO::getId));
                List<SalesHomeDTO> sortList = new ArrayList<>();
                //遍历排序
                deptList.forEach(d -> {
                    List<SalesHomeDTO> salesHomeDTOList = listMap.get(d.getId());
                    if (CollectionUtils.isNotEmpty(salesHomeDTOList)) {
                        sortList.add(salesHomeDTOList.get(0));
                    }
                    recursion(d.getChildren(), sortList, listMap);
                });
                sortSalesHomeDTOList = sortList;
            }
        }

        if (CollectionUtils.isEmpty(sortSalesHomeDTOList)) {
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("员工销售首页数据", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), SalesHomeDTO.class).sheet("员工销售首页数据").doWrite(sortSalesHomeDTOList);
    }

    @Override
    public void numberOneSalesEmail(String thisMonthFirstDay, Integer product) throws Exception {
        //防止文件名64位编码后超长
        System.setProperty("mail.mime.splitlongparameters", "false");
        //处理时间
        LocalDate thisMonthFirstDayDate = null;
        if (thisMonthFirstDay == null) {
            thisMonthFirstDayDate = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth()).minusMonths(1);
            thisMonthFirstDay = thisMonthFirstDayDate.toString();
        } else {
            thisMonthFirstDayDate = LocalDate.parse(thisMonthFirstDay, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
        String thisMonth = DateUtils.parseLocalDateToStringByFormat(thisMonthFirstDayDate, DateUtils.YEAR_MONTH_FORMAT);
        int monthValue = thisMonthFirstDayDate.getMonthValue();
        LocalDate nextMonthFirstDayDate = thisMonthFirstDayDate.plusMonths(1);
        String nextMonthFirstDay = nextMonthFirstDayDate.toString();
        String nextMonth = DateUtils.parseLocalDateToStringByFormat(nextMonthFirstDayDate, DateUtils.YEAR_MONTH_FORMAT);
        String haiNandoctorSalesExcelPath = getDoctorSalesForFinance(1, monthValue, thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth);
        String tongLudoctorSalesExcelPath = getDoctorSalesForFinance(2, monthValue, thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth);
        String manpowerSalesExcelPath = getManpowerSalesData(monthValue, thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth);
        String oneERPSalesExcelPath = numberOneERPSalesExport(monthValue, thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth);
        String[] mailFile = new String[]{haiNandoctorSalesExcelPath, tongLudoctorSalesExcelPath, manpowerSalesExcelPath, oneERPSalesExcelPath};
        StringBuilder content = new StringBuilder("数据见附件，请查收！");
        MailUtils.sqSendMail(new String[]{EmailEnum.HU_SHENG_TE.getEmail(), EmailEnum.ZHANG_KUN_PENG.getEmail()},
        		content.toString(), "每月1号所需医生销售数据统计Excel", mailFile);

        String profile = ProfileUtil.getActiveProfile();
        log.info("numberOneSalesEmail: profiles={}, product={}", profile, product);
        if ("product".equals(profile) && Integer.valueOf(1).equals(product)) {
        	//发送人力数据
            MailUtils.sqSendMail(
            		new String[] {EmailEnum.JIANG_ZHU_JIU.getEmail(), EmailEnum.ZHANG_XUAN.getEmail(), EmailEnum.XIA_JIA_LE.getEmail()},
            		content.toString(),
            		"每月1号所需医生销售数据统计Excel",
            		new String[]{manpowerSalesExcelPath},
            		new String[] {EmailEnum.FU_YUE_XIA.getEmail(), EmailEnum.DONG_LI_LI.getEmail()}
            		);
            //发送财务数据
            MailUtils.sqSendMail(
            		new String[] {EmailEnum.ZHANG_LI.getEmail()},
            		content.toString(),
            		"每月1号所需医生销售数据统计Excel",
            		new String[]{haiNandoctorSalesExcelPath, tongLudoctorSalesExcelPath}
            		);
            //发送ERP数据
            MailUtils.sqSendMail(
            		new String[] {EmailEnum.YAN_LAN_SHENG.getEmail()},
            		content.toString(),
            		"每月1号所需医生销售数据统计Excel",
            		new String[]{oneERPSalesExcelPath}
            		);
        }
    }

    @Override
    public void updateInfo() {
        log.info("同步bs_user_info表的用户信息开始");
        //1、查询出需要更新用户信息的数据
        List<BsUserInfoVO> bsUserInfoVOS =  organizationMapper.selectRepresentInfoList(null);
        if(CollectionUtils.isEmpty(bsUserInfoVOS)){
            return;
        }

        //2、过滤出erp档案号不为空的记录，并拆分为每次100条数据
        List<String> erpList = bsUserInfoVOS.stream().filter(vo->StringUtils.isNotEmpty(vo.getErpId())).map(BsUserInfoVO::getErpId).collect(Collectors.toList());
        List<List<String>> partition = Lists.partition(erpList, 50);
        for (List<String> sublist : partition) {
            //3、调用ERP批量查询员工档案的接口
            List<StaffDetailInfo> staffDetailInfoList = staffFeignFacadeApiPlus.getBaseStaffList(sublist);
            List<BsUserInfoVO> bsUserInfoTempList= bsUserInfoVOS.stream().filter(vo-> StringUtils.isNotEmpty(vo.getErpId()) && sublist.contains(vo.getErpId())).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(staffDetailInfoList)) {
                //4、根据绑定erp的档案号获取最新数据，去更新bsUserInfo表的用户信息
                syncUpdateBsUserInfo(bsUserInfoTempList, staffDetailInfoList);
            }
        }
        log.info("同步bs_user_info表的用户信息结束");
    }

    /**
     * 同步ERP的员工信息信息
     * @param bsUserInfoVOS 健康表用户信息
     * @param staffDetailInfoList 子对象列表
     */
    private void syncUpdateBsUserInfo(List<BsUserInfoVO> bsUserInfoVOS, List<StaffDetailInfo> staffDetailInfoList) {
        if (CollectionUtils.isEmpty(bsUserInfoVOS) || CollectionUtils.isEmpty(staffDetailInfoList)) {
            return;
        }

        Map<String, List<StaffDetailInfo>> staffVoMap = staffDetailInfoList.stream().collect(Collectors.groupingBy(StaffDetailInfo::getStaff_sn));

        List<BsUserInfoVO> newUpdteBsUserInfoList = new ArrayList<>();
        bsUserInfoVOS.forEach(bsUserInfo -> {
            List<StaffDetailInfo> staffVoList = staffVoMap.get(bsUserInfo.getErpId());
            if (CollectionUtils.isNotEmpty(staffVoList)) {
                StaffDetailInfo staffVo = staffVoList.get(0);
                if (bsUserInfo.getErpId().equals(staffVo.getStaff_sn())) {
                    //对需要修改的变量进行赋值
                    boolean changed = setUpdateBsUserInfo(bsUserInfo, staffVo);
                    //添加到需要修改的集合中
                    if (changed) {
                        newUpdteBsUserInfoList.add(bsUserInfo);
                    }
                }
            }
        });

        //批量执行更新的操作,减少数据库更新操作
        if (CollectionUtils.isNotEmpty(newUpdteBsUserInfoList)) {
            log.info("批量更新BsUserInfo，实际更新数据:{}条", newUpdteBsUserInfoList.size());
            organizationMapper.updateBatchBsUserInfo(newUpdteBsUserInfoList);
        }
    }

    /**
     * 修改BsUserInfo表的
     * @param bsUserInfoVO 用户信息
     * @param staffVo 员工信息
     */
    private boolean setUpdateBsUserInfo(BsUserInfoVO bsUserInfoVO, StaffDetailInfo staffVo) {
        // 原始值
        Long originalTitleId = bsUserInfoVO.getTitleId();
        Long originalDepartmentId = bsUserInfoVO.getDepartmentId();
        String originalUserName = bsUserInfoVO.getUserName();
        String originalPhone = bsUserInfoVO.getPhone();

        // 新值（来自 staffVo）
        Long newTitleId = staffVo.getJob_id();
        Long newDepartmentId = staffVo.getDpt_id();
        String newUserName = staffVo.getTrue_name();
        String newPhone = StringUtils.isNotEmpty(staffVo.getMobile_pers()) ? staffVo.getMobile_pers() : null;

        // 判断是否有任意字段变化（使用 Objects.equals 安全比较）
        boolean titleIdChanged = !Objects.equals(originalTitleId, newTitleId);
        boolean departmentIdChanged = !Objects.equals(originalDepartmentId, newDepartmentId);
        boolean userNameChanged = !Objects.equals(originalUserName, newUserName);
        boolean phoneChanged = !Objects.equals(originalPhone, newPhone);

        if (!titleIdChanged && !departmentIdChanged && !userNameChanged && !phoneChanged) {
            return false; // 所有字段均未变化
        }

        // 有变化，执行更新
        // 如果 RepresentId 不需要更新，可以注释掉下面这一行
        // bsUserInfoVO.setRepresentId(newRepresentId); // 当前逻辑没变，保留原值

        bsUserInfoVO.setTitleId(newTitleId);
        bsUserInfoVO.setDepartmentId(newDepartmentId);
        bsUserInfoVO.setUserName(newUserName);
        bsUserInfoVO.setPhone(newPhone); // 允许设为 null

        return true;
    }

    /**
     * 修改BsUserInfo表的
     * @param bsUserInfoVO 用户信息
     * @param staffVo 员工信息
     */
//    private boolean setUpdateBsUserInfo(BsUserInfoVO bsUserInfoVO, StaffDetailInfo staffVo){
//        // 判断 RepresentId  TitleId   DepartmentId   UserName  Phone 这几个字段是否有变化  没有变化则直接返回false 不赋值  有变化则按下面的逻辑重新赋值
//
//        bsUserInfoVO.setRepresentId(bsUserInfoVO.getRepresentId());
//        bsUserInfoVO.setTitleId(staffVo.getJob_id());
//        bsUserInfoVO.setDepartmentId(staffVo.getDpt_id());
//        bsUserInfoVO.setUserName(staffVo.getTrue_name());
//        if(StringUtils.isNotEmpty(staffVo.getMobile_pers())) {
//            bsUserInfoVO.setPhone(staffVo.getMobile_pers());
//        }
//    }

    /**
     * 定时任务同步CRM离职员工状态
     */
    @Override
    public void updateUserInfo() {
        //获取所有员工信息
        List<BsUserInfoVO> userList =  representCommonMapper.selectAllRepresent();
        List<SimpleDaDoctorAssistantVO> daList = daDoctorAssistantService.selectAll();
        ArrayList<Long> daQuitList = new ArrayList<>();
        //获取ERP所有离职员工信息
        Result<cn.strong.common.base.Page<StaffVo>> result = staffFeignClient.getLeavingStaffByQuery(99999, 1, null, null, null);
        if (result != null && result.getData().getDataList().size() > 0) {
            List<StaffVo> leaveStaffVoList = result.getData().getDataList();
            userList = userList.stream().map(m -> {
                leaveStaffVoList.stream().filter(m2 -> Objects.equals(m.getErpId(), m2.getStaffSn())).forEach(m2 -> {
                    m.setAccountStatus(m2.getStuffState() == 99 ? 1 : 0);
                });
                return m;
            }).filter(l -> (l.getAccountStatus() != null && l.getAccountStatus() != 0)).collect(Collectors.toList());

            daList.forEach(m -> leaveStaffVoList.forEach(x -> {
                if (m.getErpId().equalsIgnoreCase(x.getStaffSn()) && x.getStuffState() == 99) {
                    daQuitList.add(m.getUcUserId());
                }
            }));
            log.info("[医生助手]离职人员列表 size={}, {}", daQuitList.size(), daQuitList);
            representCommonMapper.updateUserState(userList);
            //清除销售端离职人员的缓存token
            userList.forEach(l -> {
                try {
                    if (null != l) {
                        assistantFeignClient.representResign(l.getErpId());
                    }
                } catch (BusinessException e) {
                    log.error("[同步CRM离职员工状态]清除离职员工登录状态失败, erpId:{},{}", l.getErpId(), e.getMsg(), e);
                    throw new RuntimeException("清除离职员工登录状态失败,erpId:" + l.getErpId());
                }

            });

            // 清除医生助手离职人员登录信息，并且禁用账号
            try {
                daQuitList.forEach(da -> daDoctorAssistantFacade.updateAccountStatus(da, AccountStatusEnum.DISABLE.getValue(),1));
            } catch (Exception e) {
                log.error("DA离职同步状态失败", e);
            }

        }
    }


    @Override
    @Transactional
    @DS(DsName.EHP)
    public void updateDoctorAssistantInfo(Integer updateFlag, String erpIds) {
        // 获取要处理的信息
        List<DaDoctorAssistant> daList = getToHandleDaList(erpIds);
        if (CollectionUtil.isEmpty(daList)) {
            log.info("updateDoctorAssistantInfo 未获取到需要处理的数据，直接结束");
            return;
        }

        // 查询并更新erp相关信息
        List<String> erpIdList = daList.stream().map(DaDoctorAssistant::getErpId).collect(Collectors.toList());

        // 处理更新主岗及部门信息
        handleUpdateMainErpInfo(updateFlag, daList, erpIdList);

        // 处理查询所有部门数据包括兼职
        handleUpdateAllDeptIds(updateFlag, erpIdList);

    }

    private void handleUpdateAllDeptIds(Integer updateFlag, List<String> erpIdList) {
        Result<List<StaffVo>> result = erpFeignClient.getStaffInfoByDptIds(parentDeptIds);
        if (result == null || CollectionUtil.isEmpty(result.getData())) {
            log.error("查询父部门下的人员信息失败, result={}", result);
            return;
        }
        List<StaffVo> staffs = result.getData();
        List<DaDoctorAssistant> daDoctorAssistants = daDoctorAssistantService.list(Wrappers.<DaDoctorAssistant>lambdaQuery()
                .eq(DaDoctorAssistant::getDelFlag, 0).in(DaDoctorAssistant::getErpId, erpIdList));
        Map<String, List<StaffVo>> erpStaffVoMap = staffs.stream().collect(Collectors.groupingBy(StaffVo::getStaffSn));
        for (DaDoctorAssistant daDoctorAssistant : daDoctorAssistants) {
            String dptIds = daDoctorAssistant.getDepartmentId() + "";
            List<StaffVo> staffVos = erpStaffVoMap.get(daDoctorAssistant.getErpId());
            if (CollectionUtil.isNotEmpty(staffVos)) {
                // 将 staffVos 中的 dptId 字段过滤成Set
                Set<Long> dptIdSet = staffVos.stream().map(StaffVo::getDptId).collect(Collectors.toSet());
                dptIdSet.add(daDoctorAssistant.getDepartmentId());
                // 将 dptIdSet 转换成字符串，用英文逗号隔开
                dptIds = StrUtil.join(",", dptIdSet);
            }
            daDoctorAssistant.setDepartmentIds(dptIds);
        }
        List<String> updateErpIdList = daDoctorAssistants.stream().map(DaDoctorAssistant::getErpId).collect(Collectors.toList());
        if (updateFlag == 1) {
            daDoctorAssistantService.updateBatchById(daDoctorAssistants);
            log.info("updateDoctorAssistantInfo 更新daDoctorAssistant信息成功，toUpdateDaList.size={}, updateErpIdList={}", daDoctorAssistants.size(), updateErpIdList);
        }
    }

    private void handleUpdateMainErpInfo(Integer updateFlag, List<DaDoctorAssistant> daList, List<String> erpIdList) {
        List<StaffVo> staffVoList = new ArrayList<>();
        List<List<String>> lists = ListUtil.split(erpIdList, splitSize);
        for (List<String> list : lists) {
            Result<List<StaffVo>> listResult = staffFeignClient.baseInfoList(list);
            log.info("updateDoctorAssistantInfo staffFeignClient.baseInfoList(list) 根据erpId获取信息 list={}, listResult={}", list, listResult);
            if (listResult == null || CollectionUtil.isEmpty(listResult.getData())) {
                log.error("updateDoctorAssistantInfo 根据erpIds获取信息为空，erpIdList={}", erpIdList);
                continue;
            }
            staffVoList.addAll(listResult.getData());
        }
        if (CollectionUtil.isEmpty(staffVoList)) {
            log.error("updateDoctorAssistantInfo 根据erpIds获取信息为空，erpIdList={}", erpIdList);
            return;
        }
        List<DaDoctorAssistant> updateDaInfoList = new ArrayList<>();
        Date now = new Date();
        Map<String, DaDoctorAssistant> erpIdToDaInfoMap = daList.stream().collect(Collectors.toMap(DaDoctorAssistant::getErpId, Function.identity()));
        for (StaffVo staffVo : staffVoList) {
            DaDoctorAssistant daDoctorAssistant = erpIdToDaInfoMap.get(staffVo.getStaffSn());
            daDoctorAssistant.setDepartmentId(staffVo.getDptId() == null ? daDoctorAssistant.getDepartmentId() : staffVo.getDptId());
            daDoctorAssistant.setDepartmentName(StrUtil.isEmpty(staffVo.getDptName()) ? daDoctorAssistant.getDepartmentName() : staffVo.getDptName());
            daDoctorAssistant.setJobId(staffVo.getJobId() == null ? daDoctorAssistant.getJobId() : staffVo.getJobId());
            daDoctorAssistant.setJobName(StrUtil.isEmpty(staffVo.getJobName()) ? daDoctorAssistant.getJobName() : staffVo.getJobName());
            daDoctorAssistant.setCompanyId(staffVo.getCompanyId() == null ? daDoctorAssistant.getCompanyId() : staffVo.getCompanyId());
            daDoctorAssistant.setCompanyName(StrUtil.isEmpty(staffVo.getCompanyName()) ? daDoctorAssistant.getCompanyName() : staffVo.getCompanyName());
            daDoctorAssistant.setChangedAt(now);

            updateDaInfoList.add(daDoctorAssistant);
        }

        if (CollectionUtil.isNotEmpty(updateDaInfoList)) {
            List<String> updateErpIdList = updateDaInfoList.stream().map(DaDoctorAssistant::getErpId).collect(Collectors.toList());
            if (updateFlag == 1) {
                daDoctorAssistantService.updateBatchById(updateDaInfoList);
                log.info("updateDoctorAssistantInfo 更新daDoctorAssistant信息成功，updateDaInfoList.size={}, updateErpIdList={}", updateDaInfoList.size(), updateErpIdList);
            } else {
                log.info("updateDoctorAssistantInfo updateFlag = 0 不更新数据, 待更新 updateDaInfoList.size={}, updateErpIdList={}", updateDaInfoList.size(), updateErpIdList);
            }
        }
    }

    private List<DaDoctorAssistant> getToHandleDaList(String erpIds) {
        if (StringUtils.isEmpty(erpIds)) {
            List<DaDoctorAssistant> daList = daDoctorAssistantService.list(Wrappers.<DaDoctorAssistant>lambdaQuery()
                    .eq(DaDoctorAssistant::getDelFlag, 0));
            log.info("getToHandleDaList 待处理医助为全部医生助手信息, daList.size={}", daList.size());
            return daList;
        }
        String[] split = erpIds.split(",");
        try {
            List<String> erpIdList = Arrays.asList(split);
            if (CollectionUtil.isEmpty(erpIdList)) {
                log.info("getToHandleDaList 参数erpIds为空，未获取到需要处理的数据, erpIds={}", erpIds);
                return null;
            }
            List<DaDoctorAssistant> daList = daDoctorAssistantService.list(Wrappers.<DaDoctorAssistant>lambdaQuery()
                    .eq(DaDoctorAssistant::getDelFlag, 0).in(DaDoctorAssistant::getErpId, erpIdList));
            log.info("getToHandleDaList 获取到待处理医助信息 daList.size={}, erpIds={}", daList.size(), erpIds);
            return daList;
        } catch (Exception e) {
            log.error("getToHandleDaList 转化异常，erpIds={}", erpIds, e);
        }
        return null;
    }

    /**
     * 获取财务销售所需数据
     *
     * @param type
     * @param monthValue
     * @param thisMonthFirstDay
     * @param thisMonth
     * @param nextMonthFirstDay
     * @param nextMonth
     * @return
     * @throws Exception
     */
    private String getDoctorSalesForFinance(Integer type, int monthValue, String thisMonthFirstDay, String thisMonth, String nextMonthFirstDay, String nextMonth) throws Exception {
        //可以防止中文乱码
        String fileName = "";
        if (type == 1) {
            fileName = "海" + monthValue + "月份销售数据去除常用药包含中医";
        } else if (type == 2) {
            fileName = "桐" + monthValue + "月份销售数据去除常用药包含中医";
        }

        String basePath = "/" + fileBasePrefix + "/report/";
//        String basePath = "D://";
        //完整Excel
        String dayDataPath = basePath + fileName + ".xlsx";
        //完整Excel
        File dayDataFile = new File(dayDataPath);
        if (!dayDataFile.exists()) {
            dayDataFile.createNewFile();
        }
        OutputStream dayDataOutputStream = new FileOutputStream(dayDataFile);

        ExcelWriter excelWriter = EasyExcel.write(dayDataOutputStream).build();
        //医生和代表（未换代表医生销售数据）
        List<SalesExcelExport> notChangeBussinessList = employeeSalesMapper.selectNotChangeBussinessSalesExport(thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth, type);
        WriteSheet notChangeBussinessWriteSheet = EasyExcel.writerSheet(0, "医生和代表").head(SalesExcelExport.class).build();
        excelWriter.write(notChangeBussinessList, notChangeBussinessWriteSheet);
        //医生（换代表医生销售数据）
        List<SalesExcelExport> changeBussinessList = employeeSalesMapper.selectChangeBussinessSalesExport(thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth, type);
        WriteSheet changeBussinessWriteSheet = EasyExcel.writerSheet(1, "医生").head(SalesExcelExport.class).build();
        excelWriter.write(changeBussinessList, changeBussinessWriteSheet);
        //代表（换代表医生销售数据）
        List<SalesExcelExport> changeBussinessTiledList = employeeSalesMapper.selectChangeBussinessTiledSalesExport(thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth, type);
        WriteSheet changeBussinessTiledWriteSheet = EasyExcel.writerSheet(2, "代表").head(SalesExcelExport.class).build();
        excelWriter.write(changeBussinessTiledList, changeBussinessTiledWriteSheet);
        excelWriter.finish();
        return dayDataPath;
    }

    /**
     * 人力所需销售数据
     *
     * @param monthValue
     * @param thisMonthFirstDay
     * @param thisMonth
     * @param nextMonthFirstDay
     * @param nextMonth
     * @return
     * @throws Exception
     */
    public String getManpowerSalesData(int monthValue, String thisMonthFirstDay, String thisMonth, String nextMonthFirstDay, String nextMonth) throws Exception {
        //可以防止中文乱码
        String fileName = monthValue + "月份人力所需Excel";
        //防止文件名64位编码后超长
        System.setProperty("mail.mime.splitlongparameters", "false");
        String basePath = "/" + fileBasePrefix + "/report/";
//            String basePath = "D://";
        //完整Excel
        String dayDataPath = basePath + fileName + ".xlsx";
        //完整Excel
        File dayDataFile = new File(dayDataPath);
        if (!dayDataFile.exists()) {
            dayDataFile.createNewFile();
        }
        OutputStream dayDataOutputStream = new FileOutputStream(dayDataFile);

        ExcelWriter excelWriter = EasyExcel.write(dayDataOutputStream).build();
        //人力数据
        List<ManpowerSalesExport> manpowerSalesList = employeeSalesMapper.selectManpowerSalesExport(thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth);
        WriteSheet nmanpowerSalesWriteSheet = EasyExcel.writerSheet(0, "人力数据").head(ManpowerSalesExport.class).build();
        excelWriter.write(manpowerSalesList, nmanpowerSalesWriteSheet);
        excelWriter.finish();
        return dayDataPath;
    }

    /**
     * ERP所需销售数据
     *
     * @param monthValue
     * @param thisMonthFirstDay
     * @param thisMonth
     * @param nextMonthFirstDay
     * @param nextMonth
     * @return
     * @throws IOException
     */
    public String numberOneERPSalesExport(int monthValue, String thisMonthFirstDay, String thisMonth, String nextMonthFirstDay, String nextMonth) throws IOException {

        //可以防止中文乱码
        String fileName = monthValue + "月份ERP所需Excel";
        //防止文件名64位编码后超长
        System.setProperty("mail.mime.splitlongparameters", "false");
        String basePath = "/" + fileBasePrefix + "/report/";
//            String basePath = "D://";
        //完整Excel
        String dayDataPath = basePath + fileName + ".xlsx";
        //完整Excel
        File dayDataFile = new File(dayDataPath);
        if (!dayDataFile.exists()) {
            dayDataFile.createNewFile();
        }
        OutputStream dayDataOutputStream = new FileOutputStream(dayDataFile);

        ExcelWriter excelWriter = EasyExcel.write(dayDataOutputStream).build();
        //ERP数据
        List<ERPSalesExport> ERPSalesList = employeeSalesMapper.selectERPSalesExport(thisMonthFirstDay, thisMonth, nextMonthFirstDay, nextMonth);
        WriteSheet ERPSalesWriteSheet = EasyExcel.writerSheet(0, "ERP所需数据").head(ERPSalesExport.class).build();
        excelWriter.write(ERPSalesList, ERPSalesWriteSheet);
        excelWriter.finish();
        return dayDataPath;
    }

    /**
     * 运营首页
     *
     * @param deptIdList
     * @param employSalesHomeVO
     * @return
     */
    private QueryWrapper<SalesHomeDTO> buildHomeWrapper(Set<Long> deptIdList, EmploySalesHomeVO employSalesHomeVO) {
        QueryWrapper<SalesHomeDTO> ew = new QueryWrapper<>();
        //部门
        ew.in("bui.department_id", deptIdList);
        return ew;
    }

    /**
     * 处理截至日期
     *
     * @param e
     * @return
     */
    private String handleDateLte(EmployeeSalesQueryVO e) {
        String dateLte = e.getDateLte();
        //0按日，1按月
        String dateType = e.getDateType();
        if (StringUtils.isNotBlank(dateLte)) {
            //按日查询
            if (EmployeeSalesQueryVO.DAY_TYPE.equals(dateType)) {
                Date plus = DateUtils.plus(DateUtils.parseStrToDate(dateLte), 1, ChronoUnit.DAYS);
                return DateUtils.parseDateToString(plus, DateUtils.DATE_FORMAT);
            } else if (EmployeeSalesQueryVO.MONTH_TYPE.equals(dateType)) {
                Date plus = DateUtils.plus(DateUtils.parseStrToMonthDate(dateLte), 1, ChronoUnit.MONTHS);
                return DateUtils.parseDateToString(plus, DateUtils.YEAR_MONTH_FORMAT);
            }
        }
        return "";
    }

    /**
     * 处理首页数据
     *
     * @param erpId
     * @param managementDepartmentList
     * @param pageParamsVO
     * @param employSalesHomeVO
     * @return
     */
    private List<SalesHomeDTO> handldeHomeData(String erpId, List<Dept> managementDepartmentList, PageParamsVO pageParamsVO, EmploySalesHomeVO employSalesHomeVO) {
        Set<Long> deptIdSet = managementDepartmentList.stream().map(Dept::getId).collect(Collectors.toSet());
        //员工管辖的部门下->查找部门的子部门
        Map<Long, Set<Long>> allSubdivisionMap = DeptUtils.getAllSubdivisions(erpId, deptIdSet);
        Set<Long> allSubdivisionSet = new HashSet<>();
        //所有子部门
        allSubdivisionMap.values().forEach(a -> allSubdivisionSet.addAll(a));
        //所有的部门
        allSubdivisionSet.addAll(deptIdSet);
        //构建查询参数
        QueryWrapper<SalesHomeDTO> ew = buildHomeWrapper(allSubdivisionSet, employSalesHomeVO);
        List<SalesHomeDTO> salesHomeList = employeeSalesMapper.selectSalesHome(pageParamsVO.getDateGte(), pageParamsVO.getDateLte(), ew);
        List<SalesHomeDTO> handleList = new ArrayList<>();
        Map<Long, List<Dept>> deptIdMap = managementDepartmentList.stream().collect(Collectors.groupingBy(Dept::getId));
        Map<Long, List<SalesHomeDTO>> saleHomeDeptIdMap = salesHomeList.stream().collect(Collectors.groupingBy(SalesHomeDTO::getId));
        //当前部门是否有代表(代表有绑定医生)
        List<ChildDeptHasRespresent> deptHasRespresentList = representCommonMapper.selectDeptHasRepresent(allSubdivisionSet);
        Map<Long, List<ChildDeptHasRespresent>> deptIdRespresentMap = deptHasRespresentList.stream().collect(Collectors.groupingBy(ChildDeptHasRespresent::getDeptId));
        //处理数据
        allSubdivisionMap.forEach((k1, v1) -> {
            v1.add(k1);
            BigDecimal chineseSales = new BigDecimal("0.00");
            BigDecimal westernSales = new BigDecimal("0.00");
            BigDecimal allSales = new BigDecimal("0.00");
            Long recomDoctorNum = 0L;
            Long bugRecomNum = 0L;
            for (Long v2 : v1) {
                List<SalesHomeDTO> list = saleHomeDeptIdMap.get(v2);
                if (CollectionUtils.isNotEmpty(list)) {
                    SalesHomeDTO sales = list.get(0);
                    chineseSales = chineseSales.add(sales.getChineseSales());
                    westernSales = westernSales.add(sales.getWesternSales());
                    allSales = allSales.add(sales.getAllSales());
                    recomDoctorNum += sales.getRecomDoctorNum();
                    bugRecomNum += sales.getBugRecomNum();
                }
            }
            List<ChildDeptHasRespresent> respresentDeptList = deptIdRespresentMap.get(k1);
            Dept dept = deptIdMap.get(k1).get(0);
            String deptName = dept.getName();
            Long parentId = dept.getParentId();
            if (!employSalesHomeVO.isFilter()) {
                SalesHomeDTO salesHomeDTO = new SalesHomeDTO(k1, parentId, deptName, chineseSales, westernSales, allSales, recomDoctorNum, bugRecomNum, CollectionUtils.isNotEmpty(respresentDeptList));
                handleList.add(salesHomeDTO);
            } else if (handleFilter(employSalesHomeVO, chineseSales, westernSales, allSales, recomDoctorNum, bugRecomNum)) {
                SalesHomeDTO salesHomeDTO = new SalesHomeDTO(k1, parentId, deptName, chineseSales, westernSales, allSales, recomDoctorNum, bugRecomNum, CollectionUtils.isNotEmpty(respresentDeptList));
                handleList.add(salesHomeDTO);
            }
        });

        return handleList;
    }

    /**
     * 递归数据
     *
     * @param depts
     * @param sortList
     * @param listMap
     */
    public void recursion(List<? super BaseTree> depts, List<SalesHomeDTO> sortList, Map<Long, List<SalesHomeDTO>> listMap) {
        for (Object d : depts) {
            Dept dept = (Dept) d;
            List<SalesHomeDTO> salesHomeDTOList = listMap.get(dept.getId());
            if (CollectionUtils.isNotEmpty(salesHomeDTOList)) {
                sortList.add(salesHomeDTOList.get(0));
            }
            List<? super BaseTree> children = dept.getChildren();
            if (CollectionUtils.isNotEmpty(children)) {
                recursion(children, sortList, listMap);
            }
        }
    }

    /**
     * 判断是否满足筛选条件
     *
     * @param employSalesHomeVO
     * @param chineseSales
     * @param westernSales
     * @param allSales
     * @param recomDoctorNum
     * @param bugRecomNum
     * @return
     */
    private Boolean handleFilter(EmploySalesHomeVO employSalesHomeVO, BigDecimal chineseSales, BigDecimal westernSales, BigDecimal allSales, Long recomDoctorNum, Long bugRecomNum) {
        BigDecimal chineseSalesStart = employSalesHomeVO.getChineseSalesStart();
        BigDecimal chineseSalesEnd = employSalesHomeVO.getChineseSalesEnd();
        BigDecimal westernSalesStart = employSalesHomeVO.getWesternSalesStart();
        BigDecimal westernSalesEnd = employSalesHomeVO.getWesternSalesEnd();
        BigDecimal allSalesStart = employSalesHomeVO.getAllSalesStart();
        BigDecimal allSalesEnd = employSalesHomeVO.getAllSalesEnd();
        Long recomDoctorNumStart = employSalesHomeVO.getRecomDoctorNumStart();
        Long recomDoctorNumEnd = employSalesHomeVO.getRecomDoctorNumEnd();
        Long bugRecomNumStart = employSalesHomeVO.getBugRecomNumStart();
        Long bugRecomNumEnd = employSalesHomeVO.getBugRecomNumEnd();

        //判断是否有搜索
        if (chineseSalesStart != null && chineseSalesEnd != null) {
            if (chineseSales.compareTo(chineseSalesStart) == -1 || chineseSales.compareTo(chineseSalesEnd) == 1) {
                return false;
            }
        } else if (chineseSalesStart != null) {
            if (chineseSales.compareTo(chineseSalesStart) == -1) {
                return false;
            }
        } else if (chineseSalesEnd != null) {
            if (chineseSales.compareTo(chineseSalesEnd) == 1) {
                return false;
            }
        }

        if (westernSalesStart != null && westernSalesEnd != null) {
            if (westernSales.compareTo(westernSalesStart) == -1 || westernSales.compareTo(westernSalesEnd) == 1) {
                return false;
            }
        } else if (westernSalesStart != null) {
            if (westernSales.compareTo(westernSalesStart) == -1) {
                return false;
            }
        } else if (westernSalesEnd != null) {
            if (westernSales.compareTo(westernSalesEnd) == 1) {
                return false;
            }
        }

        if (allSalesStart != null && allSalesEnd != null) {
            if (allSales.compareTo(allSalesStart) == -1 || allSales.compareTo(allSalesEnd) == 1) {
                return false;
            }
        } else if (allSalesStart != null) {
            if (allSales.compareTo(allSalesStart) == -1) {
                return false;
            }
        } else if (allSalesEnd != null) {
            if (allSales.compareTo(allSalesEnd) == 1) {
                return false;
            }
        }

        if (recomDoctorNumStart != null && recomDoctorNumEnd != null) {
            if (recomDoctorNum < recomDoctorNumStart || recomDoctorNum > recomDoctorNumEnd) {
                return false;
            }
        } else if (recomDoctorNumStart != null) {
            if (recomDoctorNum < recomDoctorNumStart) {
                return false;
            }
        } else if (recomDoctorNumEnd != null) {
            if (recomDoctorNum > recomDoctorNumEnd) {
                return false;
            }
        }

        if (bugRecomNumStart != null && bugRecomNumEnd != null) {
            if (bugRecomNum < bugRecomNumStart || bugRecomNum > bugRecomNumEnd) {
                return false;
            }
        } else if (bugRecomNumStart != null) {
            if (bugRecomNum < bugRecomNumStart) {
                return false;
            }
        } else if (bugRecomNumEnd != null) {
            if (bugRecomNum > bugRecomNumEnd) {
                return false;
            }
        }
        return true;
    }



    @Override
    public void exportDoctorBankCard(HttpServletResponse response) throws BusinessException, IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String title = "医生银行卡-"+ DateUtil.getCurrentFormatDate();
        //可以防止中文乱码
        String fileName = URLEncoder.encode(title, "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<DoctorBankCardExcelExport> doctorBankCardExcelExports = employeeSalesMapper.selectDoctorBankCardExport();
        //没有数据不导出
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(doctorBankCardExcelExports)) {
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        EasyExcel.write(response.getOutputStream(), DoctorBankCardExcelExport.class).sheet(title).doWrite(doctorBankCardExcelExports);
    }
}

