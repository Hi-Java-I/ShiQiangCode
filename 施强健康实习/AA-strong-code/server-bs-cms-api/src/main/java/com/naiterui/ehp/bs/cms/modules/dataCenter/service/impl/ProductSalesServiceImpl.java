package com.naiterui.ehp.bs.cms.modules.dataCenter.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.cms.common.constants.DictContants;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.constants.WarehousePharmacyConstants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.SortUtils;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.bigData.entity.SalesStatistics;
import com.naiterui.ehp.bs.cms.modules.bigData.mapper.ISalesStatisticsMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.ProductSaleHistoryDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.ProductSaleHistoryTimeDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.ProductSalesDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.ProductSalesExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.EmployeeSalesMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.ProductSalesMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.ProductSaleHistoryPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.RepreDoctorPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.CommonService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.ProductSalesService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.ProductSalesHistoryQueryVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.ProductSalesQueryVO;
import com.naiterui.ehp.bs.cms.modules.inventory.entity.Inventory;
import com.naiterui.ehp.bs.cms.modules.inventory.service.IInventoryService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.PharmacyGoods;
import com.naiterui.ehp.bs.cms.modules.pharmacy.service.IPharmacyGoodsService;
import com.naiterui.ehp.bs.cms.modules.represent.dto.MyAndManagementDepartmentDTO;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDictService;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/5/29
 * @Description:
 */
@Service
public class ProductSalesServiceImpl implements ProductSalesService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ProductSalesServiceImpl.class);
    
    @Autowired
    private ProductSalesMapper productSalesMapper;
    @Autowired
    private CommonService commonService;
    @Autowired
    private RepresentCommonService representCommonService;
    @Autowired
    private SortUtils sortUtils;
    @Autowired
    private IDictService iDictService;
    @Autowired
    private EmployeeSalesMapper employeeSalesMapper;

    @Autowired
    private ISalesStatisticsMapper salesStatisticsMapper;

    @Autowired
    private IPharmacyGoodsService pharmacyGoodsService;

    @Autowired
    private IInventoryService inventoryService;
    private static String comma = ",";
    
    @Override
    public ProductSalesDTO queryPage(ProductSalesQueryVO query) throws BusinessException {
        Long deptId = query.getDeptId();
        String dateGte = query.getDateGte();
        String dateLte = query.getDateLte();
        String dateType = query.getDateType();
        Long wpId = query.getWpId();
        Integer wpType = query.getWpType();
        Integer agencyId = query.getAgencyId();

        //处理日期
        if (StringUtils.isNotBlank(dateLte)) {
            //按日查询
            if (ProductSalesQueryVO.DAY_TYPE.equals(dateType)) {
                dateLte = DateUtils.parseDateToString(DateUtils.plus(DateUtils.parseStrToDate(dateLte), 1, ChronoUnit.DAYS),DateUtils.DATE_FORMAT);
            } else if(ProductSalesQueryVO.MONTH_TYPE.equals(dateType)){
                // mysql 升级为 8.0，对于日期要求较高，原有的 yyyy-MM 格式执行sql会报错，本期将格式替换为 yyyy-MM-dd
                dateLte = DateUtils.parseDateToString(DateUtils.plus(DateUtils.parseStrToMonthDate(dateLte), 1, ChronoUnit.MONTHS), DateUtils.DATE_FORMAT);
                dateGte = DateUtils.parseDateToString(DateUtils.parseStrToMonthDate(dateGte), DateUtils.DATE_FORMAT);
            }
        }
        if(query.getDateGte() ==null || query.getDateGte().isEmpty() || DateUtils.getDateStringDiff(query.getDateGte(), dateLte, NewPageParamsVO.MONTH_TYPE) > 32){
            throw new BusinessException("查询数据时间需要在一个月之内");
        }
        Integer pageNo = query.getPageNo();
        Integer pageSize = query.getPageSize();
        List<RepreDoctorPO> bussinessDoctorReleationList = new ArrayList<>();
        if(RedisUtil.keyOps().existsKey("data_center_old")){
            bussinessDoctorReleationList = commonService.getBussinessDoctorReleation(deptId);
        }else{
            String erpId = UserUtils.getUser().getErpId();
            MyAndManagementDepartmentDTO managementDept = representCommonService.getManagementDept(erpId, OtherContants.ORGANIZATION_ONLY_MANAGEMENT_DEPT);
            Set<Long> deptIdSet = managementDept.getManagementDepartmentList().stream().map(Dept::getId).collect(Collectors.toSet());
            if(!CollectionUtils.isEmpty(deptIdSet)){
                erpId = null;
            }
            bussinessDoctorReleationList = employeeSalesMapper.selectRepreDoctorRelationNewDeptIdList(deptIdSet,erpId);
        }

        ProductSalesDTO productSalesDTO = new ProductSalesDTO();
        if(CollectionUtils.isEmpty(bussinessDoctorReleationList)){
            productSalesDTO.setPageData(PageVO.toPageVo(new Page<>(query.getPageNo(), query.getPageSize())));
            return productSalesDTO;
        }
        List<Long> doctorIdList = bussinessDoctorReleationList.stream().map(RepreDoctorPO::getDoctorId).distinct().collect(Collectors.toList());
        QueryWrapper<ProductSalesExcelDTO> ew = buildEntityWrapper(query);
        
        Long warehouseId = null;
        Long pharmacyId = null;
        if(wpType == WarehousePharmacyConstants.WAREHOUSE_TYPE){
            warehouseId = wpId;
        }else if(wpType == WarehousePharmacyConstants.PHARMACY_TYPE){
            pharmacyId = wpId;
        }
        
        //获取医生销售数据
        List<ProductSalesExcelDTO> emplList = productSalesMapper.queryProductSalesAll(dateGte, dateLte, doctorIdList,wpId,warehouseId,pharmacyId,agencyId,ew);
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_MEDICINE_ATTRIBUTES);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        //设置药品属性
        emplList.forEach(e-> {
            try {
                String wpName = e.getWpName();
                if (StringUtils.isNotBlank(wpName)) {
                    StringBuilder newWpName = new StringBuilder();
                    String[] split = wpName.split(comma);
                    int length = split.length;
                    for(int i =0;i<split.length;i++){
                        String s = split[i].trim();
                        if(!comma.equals(s) && StringUtils.isNotBlank(s)){
                            if(i == length-1){
                                newWpName.append(s);
                            } else{
                                newWpName.append(s + comma);
                            }
                        }
                    }
                    e.setWpName(newWpName.toString());
                }
            } catch (Exception ex) {
                LOGGER.debug("queryPage replaceAll wpName ERROR,ex:{}", ex);
            }
            e.setMedicineAttributeStr(medicineAttributesMap.get(String.valueOf(e.getMedicineAttributeId())).get(0).getValue());
        });
        List<ProductSalesExcelDTO> productSalesExcelList = sortUtils.sortEmployList(emplList, query.getOrderByField(), query.getOrderBy());
        if(!CollectionUtils.isEmpty(productSalesExcelList)){
            this.statistics(productSalesExcelList,wpId,wpType);
        }
        List<ProductSalesExcelDTO> pageList=productSalesExcelList.stream().skip(((pageNo-1))*pageSize).limit (pageSize).collect(Collectors.toList());
        //总数据量
        Integer size = productSalesExcelList.size();
        PageVO<ProductSalesExcelDTO> productSalesExcelDTOPageVO = PageVO.toPageVo(pageList, size.longValue(), pageSize, pageNo);
        productSalesDTO.setPageData(productSalesExcelDTOPageVO);
        long sum = emplList.stream().mapToLong(e -> e.getAmount().multiply(new BigDecimal("100")).longValue()).sum();
        productSalesDTO.setTotalSales(new BigDecimal(String.valueOf(sum)).divide(new BigDecimal("100")).setScale(2, BigDecimal.ROUND_HALF_UP).toString());
        return productSalesDTO;
    }

    private void statistics(List<ProductSalesExcelDTO> productSalesExcelList, Long wpId, Integer wpType) {
        Map<Long,Integer> skuStockMap = new HashMap<>();
        Map<Long,Integer> salesCountMap = new HashMap<>();
        Map<Long,Integer> salesMaxMap = new HashMap<>();
        Set<Long> skuIds = productSalesExcelList.stream().map(ProductSalesExcelDTO::getSkuId).collect(Collectors.toSet());
        if(WarehousePharmacyConstants.WAREHOUSE_TYPE.equals(wpType)){
            List<Inventory> inventories = inventoryService.queryBySkuIdsAndWarehouseId(skuIds, wpId);
            inventories.forEach(i -> skuStockMap.put(i.getSkuId(),(int)(i.getPhysicalQuantity() - i.getTakeUpQuantity() - i.getWillQuantity())));
        }
        if(WarehousePharmacyConstants.PHARMACY_TYPE.equals(wpType)){
            List<PharmacyGoods> pharmacyGoods = pharmacyGoodsService.queryBySkuIdsAndPharmacyId(skuIds, wpId);
            pharmacyGoods.forEach(p -> skuStockMap.put(p.getSkuId(),p.getStockNum()));
        }
        QueryWrapper<SalesStatistics> queryWrapper = buildStatisticsWrapper(skuIds,wpId);
        List<SalesStatistics> beforeMonthSum = salesStatisticsMapper.findBeforeMonthSum(queryWrapper);
        beforeMonthSum.forEach(s -> salesCountMap.put(s.getSkuId(),s.getSaleCnt()));
        List<SalesStatistics> beforeMonth = salesStatisticsMapper.findBeforeMonth(queryWrapper);
        Map<Long, List<SalesStatistics>> collect = beforeMonth.stream().collect(Collectors.groupingBy(SalesStatistics::getSkuId));
        collect.forEach((k,v) -> {
            Integer saleCnt = v.stream().max(Comparator.comparing(SalesStatistics::getSaleCnt)).get().getSaleCnt();
            salesMaxMap.put(k,saleCnt);
        });
        productSalesExcelList.forEach(ps -> {
            ps.setStockNum(skuStockMap.getOrDefault(ps.getSkuId(),0));
            ps.setMonthlySales(salesCountMap.getOrDefault(ps.getSkuId(),0));
            ps.setDateMaxSale(salesMaxMap.getOrDefault(ps.getSkuId(),0));
            ps.setNeedNum(ps.getMonthlySales() - ps.getStockNum());
        });
    }

    private QueryWrapper<SalesStatistics> buildStatisticsWrapper(Set<Long> skuIds, Long wpId) {
        QueryWrapper<SalesStatistics> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("sku_id",skuIds);
        queryWrapper.eq("pharmacy_id",wpId);
        return queryWrapper;
    }

    @Override
    public void export(ProductSalesQueryVO query, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        Long deptId = query.getDeptId();
        String dateGte = query.getDateGte();
        String dateLte = query.getDateLte();
        String dateType = query.getDateType();
        Long wpId = query.getWpId();
        Integer wpType = query.getWpType();
        Integer agencyId = query.getAgencyId();
        //处理日期
        if (StringUtils.isNotBlank(dateLte)) {
            //按日查询
            if (ProductSalesQueryVO.DAY_TYPE.equals(dateType)) {
                dateLte = DateUtils.parseDateToString(DateUtils.plus(DateUtils.parseStrToDate(dateLte), 1, ChronoUnit.DAYS),DateUtils.DATE_FORMAT);
            } else if(ProductSalesQueryVO.MONTH_TYPE.equals(dateType)){
                dateLte = DateUtils.parseDateToString(DateUtils.plus(DateUtils.parseStrToMonthDate(dateLte), 1, ChronoUnit.MONTHS),DateUtils.YEAR_MONTH_FORMAT);
            }
        }
        if(query.getDateGte() ==null || query.getDateGte().isEmpty() || DateUtils.getDateStringDiff(query.getDateGte(), dateLte, NewPageParamsVO.MONTH_TYPE) > 32){
            throw new BusinessException("导出数据时间需要在一个月之内");
        }
        String erpId = UserUtils.getUser().getErpId();
        MyAndManagementDepartmentDTO managementDept = representCommonService.getManagementDept(erpId, OtherContants.ORGANIZATION_ONLY_MANAGEMENT_DEPT);
        Set<Long> deptIdSet = managementDept.getManagementDepartmentList().stream().map(Dept::getId).collect(Collectors.toSet());
        if(!CollectionUtils.isEmpty(deptIdSet)){
            erpId = null;
        }
        List<RepreDoctorPO> bussinessDoctorReleationList = employeeSalesMapper.selectRepreDoctorRelationNewDeptIdList(deptIdSet,erpId);
        if(CollectionUtils.isEmpty(bussinessDoctorReleationList)){
            return;
        }
        QueryWrapper<ProductSalesExcelDTO> ew = buildEntityWrapper(query);
        List<Long> doctorIdList = bussinessDoctorReleationList.stream().map(RepreDoctorPO::getDoctorId).distinct().collect(Collectors.toList());

        Long warehouseId = null;
        Long pharmacyId = null;
        if(wpType == WarehousePharmacyConstants.WAREHOUSE_TYPE){
            warehouseId = wpId;
        }else if(wpType == WarehousePharmacyConstants.PHARMACY_TYPE){
            pharmacyId = wpId;
        }
        
        List<DictVO> medicineAttributesList = iDictService.queryVueList(DictContants.DICT_MEDICINE_ATTRIBUTES);
        Map<String, List<DictVO>> medicineAttributesMap = medicineAttributesList.stream().collect(Collectors.groupingBy(DictVO::getCode));
        
        List<ProductSalesExcelDTO> emplList = productSalesMapper.queryProductSalesAll(dateGte, dateLte, doctorIdList,wpId,warehouseId,pharmacyId,agencyId, ew);
        //药品属性
        emplList.forEach(e->{
            try {
                String wpName = e.getWpName();
                if (StringUtils.isNotBlank(wpName)) {
                    StringBuilder newWpName = new StringBuilder();
                    String[] split = wpName.split(",");
                    int length = split.length;
                    for(int i =0;i<split.length;i++){
                        String s = split[i].trim();
                        if(!comma.equals(s) && StringUtils.isNotBlank(s)){
                            if(i == length-1){
                                newWpName.append(s);
                            } else{
                                newWpName.append(s + comma);
                            }
                        }
                    }
                    e.setWpName(newWpName.toString());
                }
            }catch (Exception ex){
                LOGGER.debug("export replaceAll wpName ERROR,ex:{}",ex);
            }
            e.setMedicineAttributeStr(medicineAttributesMap.get(String.valueOf(e.getMedicineAttributeId())).get(0).getValue());
        });
        List<ProductSalesExcelDTO> productSalesExcelList = sortUtils.sortEmployList(emplList, query.getOrderByField(), query.getOrderBy());
        if(!CollectionUtils.isEmpty(productSalesExcelList)){
            this.statistics(productSalesExcelList,wpId,wpType);
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("产品销售数据", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ProductSalesExcelDTO.class).sheet("产品销售数据").doWrite(productSalesExcelList);
    }

    @Override
    public ProductSaleHistoryDTO historyPrice(NewPageParamsVO pageParamsVO, ProductSalesHistoryQueryVO query) throws IOException {
        pageParamsVO.handleDateLte();
        if(pageParamsVO.getOrderBy() == null || pageParamsVO.getOrderByField() == null){
            //写死按照创建时间倒序
            pageParamsVO.setOrderBy(ProductSalesHistoryQueryVO.ORDER_DESC);
            pageParamsVO.setOrderByField("createdAt");
        }
       
        if(pageParamsVO.getPageNo() == null){
            pageParamsVO.setPageNo(1);
        }
        if(pageParamsVO.getPageSize() == null){
            pageParamsVO.setPageSize(10);
        }
        QueryWrapper<ProductSalesHistoryQueryVO> wapper = buildSelesHistoryWrapper(pageParamsVO,query);
        Page<ProductSaleHistoryPO> skuHistoryPage = productSalesMapper.getSkuHistory(pageParamsVO.getPage(), wapper);
        List<ProductSaleHistoryPO> records = skuHistoryPage.getRecords();
        ProductSaleHistoryDTO productSaleHistoryDTO = new ProductSaleHistoryDTO();
        if(!CollectionUtils.isEmpty(records)){
            productSaleHistoryDTO.setSkuProductName(records.get(0).getSkuProductName());
            List<ProductSaleHistoryTimeDTO> productSaleHistoryTimeList = new ArrayList<>();
            records.forEach(s->productSaleHistoryTimeList.add(new ProductSaleHistoryTimeDTO(s.getCreatedAt(),s.getSalePrice())));
            PageVO<ProductSaleHistoryTimeDTO> pageDto = PageVO.toPageVo(productSaleHistoryTimeList, skuHistoryPage.getTotal(), (int) skuHistoryPage.getSize(), (int) skuHistoryPage.getCurrent());
            productSaleHistoryDTO.setSaleHistoryPage(pageDto);
        }
      
        return productSaleHistoryDTO;
    }

    /**
     * 构建查询条件
     * @param query
     * @return
     */
    private QueryWrapper<ProductSalesExcelDTO> buildEntityWrapper(ProductSalesQueryVO query) {
        QueryWrapper<ProductSalesExcelDTO> entityWrapper = new QueryWrapper<>();
        entityWrapper.eq("1", "1");
        entityWrapper.like(StringUtils.isNotBlank(query.getSkuNameFilter()), "skuName", query.getSkuNameFilter());
        //销量
        entityWrapper.ge(StringUtils.isNotBlank(query.getSalesFilterStart()), "sales", query.getSalesFilterStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getSalesFilterEnd()), "sales", query.getSalesFilterEnd());
        //销售额
        entityWrapper.ge(StringUtils.isNotBlank(query.getAmountFilterStart()), "amount", query.getAmountFilterStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getAmountFilterEnd()), "amount", query.getAmountFilterEnd());
        //医生处方数
        entityWrapper.ge(StringUtils.isNotBlank(query.getRecomFilterStart()), "recomNum", query.getRecomFilterStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getRecomFilterEnd()), "recomNum", query.getRecomFilterEnd());
        //购买处方数
        entityWrapper.ge(StringUtils.isNotBlank(query.getBuyRecomStart()), "buyRecomNum", query.getBuyRecomStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getBuyRecomEnd()), "buyRecomNum", query.getBuyRecomEnd());
        
        //销售价格
        entityWrapper.ge(StringUtils.isNotBlank(query.getSalePriceStart()), "salePrice", query.getSalePriceStart());
        entityWrapper.le(StringUtils.isNotBlank(query.getSalePriceEnd()), "salePrice", query.getSalePriceEnd());
        Integer medicineAttributeId = query.getMedicineAttributeId();
        
        //药品属性
        entityWrapper.eq(medicineAttributeId != null, "a.medicine_attribute_id",medicineAttributeId);
        entityWrapper.eq(medicineAttributeId != null, "a.medicine_attribute_id",medicineAttributeId);
        //排序
        if (StringUtils.isNotBlank(query.getOrderByField()) && StringUtils.isNotBlank(query.getOrderBy())) {
            if (ProductSalesQueryVO.ORDER_ASC.equalsIgnoreCase(query.getOrderBy())) {
                entityWrapper.orderByAsc(query.getOrderByField());
            } else {
                entityWrapper.orderByDesc(query.getOrderByField());
            }
        }else {
            entityWrapper.orderByDesc("skuId").orderByDesc("sales");
        }
        return entityWrapper;
    }

    /**
     * 历史价格wrapper
     * @param query
     */
    private QueryWrapper<ProductSalesHistoryQueryVO> buildSelesHistoryWrapper(NewPageParamsVO pageParamsVO,ProductSalesHistoryQueryVO query){
        QueryWrapper<ProductSalesHistoryQueryVO> entityWrapper = new QueryWrapper<>();
        Long skuId = query.getSkuId();
        entityWrapper.eq(skuId !=null, "p.sku_id", skuId);
        entityWrapper.ge(StringUtils.isNotBlank(pageParamsVO.getDateGte()), "p.created_at", pageParamsVO.getDateGte());
        entityWrapper.lt(StringUtils.isNotBlank(pageParamsVO.getDateLte()), "p.created_at", pageParamsVO.getDateLte());
        return entityWrapper;
    }

}