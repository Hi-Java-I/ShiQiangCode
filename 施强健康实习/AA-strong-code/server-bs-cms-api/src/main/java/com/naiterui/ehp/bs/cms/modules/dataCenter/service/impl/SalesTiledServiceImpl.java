package com.naiterui.ehp.bs.cms.modules.dataCenter.service.impl;

import com.alibaba.excel.EasyExcel;
import com.naiterui.ehp.bs.cms.common.constants.OtherContants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.OperHomeDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.EmployOperMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.SalesTiledMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.CurrentPeriodOrderPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.query.SalesTiledQuery;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.SalesTiledService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.utils.CommonConditionScreeningUtil;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.SalesTiledVO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2021/1/20
 * @Description:
 */
@Service
public class SalesTiledServiceImpl implements SalesTiledService {
    @Autowired
    private SalesTiledMapper salesTiledMapper;
    
    @Autowired
    private CommonConditionScreeningUtil commonConditionScreeningUtil;

    @Autowired
    private EmployOperMapper employOperMapper;
    
    @Override
    public PageVO<SalesTiledVO> getList(SalesTiledQuery query) throws BusinessException {
        if(query.getPageNo() == null){
            query.setPageNo(1);
        }
        if(query.getPageSize() == null){
            query.setPageSize(10);
        }
        if(query.getDateGte() ==null || query.getDateGte().isEmpty() || DateUtils.getDateStringDiff(query.getDateGte(), query.handleDateLte(), NewPageParamsVO.MONTH_TYPE) > 32){
            throw new BusinessException("查询数据时间需要在一个月之内");
        }
        PageVO<SalesTiledVO> salesTiledVOPage = commonConditionScreeningUtil.handleFilter(query,true);

        if(CollectionUtils.isEmpty(salesTiledVOPage.getList())){
            return salesTiledVOPage;
        }
        List<SalesTiledVO> recordList = salesTiledVOPage.getList();
        String dateLte = query.getDateLte();
        String dateGte = query.getDateGte();
        //处理不需要筛选的数据
        handelNoFilterData(recordList, dateLte,dateGte);
        return salesTiledVOPage;
    }

    @Override
    public void export(SalesTiledQuery query, HttpServletResponse response) throws IOException, BusinessException {
        if(query.getDateGte() ==null || query.getDateGte().isEmpty() || DateUtils.getDateStringDiff(query.getDateGte(), query.handleDateLte(), NewPageParamsVO.MONTH_TYPE) > 32){
            throw new BusinessException("导出数据时间需要在一个月之内");
        }
        PageVO<SalesTiledVO> salesTiledVOPage = commonConditionScreeningUtil.handleFilter(query,false);
        if(CollectionUtils.isEmpty(salesTiledVOPage.getList())){
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }

        List<SalesTiledVO> recordList = salesTiledVOPage.getList();
        String dateGte = query.getDateGte();
        String dateLte = query.getDateLte();
        handelNoFilterData(recordList, dateLte,dateGte);
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("客户销售数据平铺展示", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), SalesTiledVO.class).sheet("客户销售数据平铺展示").doWrite(recordList);
    }

    /**
     * 处理不需要筛选的数据
     * @param recordList
     * @param dateGte
     * @param dateLte
     */
    private void handelNoFilterData(List<SalesTiledVO> recordList,String dateLte,String dateGte){
        Set<Long> doctorIdSet = recordList.stream().map(SalesTiledVO::getDoctorId).collect(Collectors.toSet());
        List<SalesTiledVO> thirdPartSalesTiledVOList = salesTiledMapper.selectThirdPartData(doctorIdSet, dateLte, dateGte);
        Map<Long, List<SalesTiledVO>> thirdPartMap = thirdPartSalesTiledVOList.stream().collect(Collectors.groupingBy(SalesTiledVO::getDoctorId));
        recordList.forEach(r->{
            List<SalesTiledVO> salesTiledVOList = thirdPartMap.get(r.getDoctorId());
            if(CollectionUtils.isNotEmpty(salesTiledVOList)){
                SalesTiledVO salesTiledVO = salesTiledVOList.get(0);
                r.setInterviewNum(salesTiledVO.getInterviewNum());
                r.setAllFollowUpNum(salesTiledVO.getAllFollowUpNum());
                r.setInterviewSales(salesTiledVO.getInterviewSales());
                r.setBuyRecomSales(salesTiledVO.getBuyRecomSales());
                r.setCurrentPeriodFollowUpNum(salesTiledVO.getCurrentPeriodFollowUpNum());
                if((new BigDecimal(r.getBuyRecomSales()).compareTo(new BigDecimal(0)) == 1) && r.getBuyRecomNum() > 0){
                    r.setBuyMedicationUnitPrice(new BigDecimal(r.getBuyRecomSales()).divide(new BigDecimal(String.valueOf(r.getBuyRecomNum())), 2, BigDecimal.ROUND_HALF_UP).toString());
                }
            }
        });
        List<SalesTiledVO> fourthPartSalesTiledVOList = salesTiledMapper.selectFourthPartData(doctorIdSet, dateLte, dateGte);
        Map<Long, List<SalesTiledVO>> fourthPartMap = fourthPartSalesTiledVOList.stream().collect(Collectors.groupingBy(SalesTiledVO::getDoctorId));
        recordList.forEach(r->{
            List<SalesTiledVO> salesTiledVOList = fourthPartMap.get(r.getDoctorId());
            if(CollectionUtils.isNotEmpty(salesTiledVOList)){
                SalesTiledVO salesTiledVO = salesTiledVOList.get(0);
                r.setAllRecomSales(salesTiledVO.getAllRecomSales());
                if(new BigDecimal(r.getAllRecomSales()).compareTo(new BigDecimal(0)) == 1 && r.getAllRecomNum() > 0) {
                    r.setRecomUnitPrice(new BigDecimal(r.getAllRecomSales()).divide(new BigDecimal(String.valueOf(r.getAllRecomNum())), 2, BigDecimal.ROUND_HALF_UP).toString());
                }
            }
        });
        List<SalesTiledVO> fifthPartSalesTiledVOList = salesTiledMapper.selectFifthPartData(doctorIdSet, dateLte, dateGte);
        Map<Long, List<SalesTiledVO>> fifthPartMap = fifthPartSalesTiledVOList.stream().collect(Collectors.groupingBy(SalesTiledVO::getDoctorId));
        recordList.forEach(r->{
            List<SalesTiledVO> salesTiledVOList = fifthPartMap.get(r.getDoctorId());
            if(CollectionUtils.isNotEmpty(salesTiledVOList)){
                SalesTiledVO salesTiledVO = salesTiledVOList.get(0);
                r.setNotBuyRecomSales(salesTiledVO.getNotBuyRecomSales());
                r.setNotBuyRecomNum(salesTiledVO.getNotBuyRecomNum());
                r.setNotBuyMedicationUnitPrice(salesTiledVO.getNotBuyMedicationUnitPrice());
                r.setFirstOrderTime(salesTiledVO.getFirstOrderTime());
            }
        });

        List<Long> doctorIdList = recordList.stream().map(r -> r.getDoctorId()).distinct().collect(Collectors.toList());
        //处理退单数据
        List<SalesTiledVO> currentPeriodChargeBackList = handleCurrentPeriodChargeBack(dateGte, dateLte, doctorIdList);
        if(CollectionUtils.isNotEmpty(currentPeriodChargeBackList)){
            Map<Long, List<SalesTiledVO>> currentPeriodChargeBackDoctorIdMap = currentPeriodChargeBackList.stream().collect(Collectors.groupingBy(SalesTiledVO::getDoctorId));
            recordList.forEach(r->{
                List<SalesTiledVO> salesTiledVOList = currentPeriodChargeBackDoctorIdMap.get(r.getDoctorId());
                if(CollectionUtils.isNotEmpty(salesTiledVOList)){
                    SalesTiledVO salesTiledVO = salesTiledVOList.get(0);
                    r.setCurrentPeriodAllChargebackNum(salesTiledVO.getCurrentPeriodAllChargebackNum());
                    r.setCurrentPeriodAllChargebackAmount(salesTiledVO.getCurrentPeriodAllChargebackAmount());
                    r.setCurrentPeriodPartChargebackNum(salesTiledVO.getCurrentPeriodPartChargebackNum());
                    r.setCurrentPeriodPartChargebackAmount(salesTiledVO.getCurrentPeriodPartChargebackAmount());
                    r.setCurrentPeriodPartNoChargebackAmount(salesTiledVO.getCurrentPeriodPartNoChargebackAmount());
                }
            });
        }
        
    }

    /**
     * 处理退单信息
     * @param dateGte
     * @param dateLte
     * @param doctorIdList
     * @return
     */
    private List<SalesTiledVO> handleCurrentPeriodChargeBack(String dateGte, String dateLte, List<Long> doctorIdList) {
        List<SalesTiledVO> currentPeriodChargeBackList = new ArrayList<>();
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
                SalesTiledVO salesTiledVO = new SalesTiledVO();
                salesTiledVO.setDoctorId(k);
                salesTiledVO.setCurrentPeriodAllChargebackNum(currentPeriodAllChargebackNum);
                salesTiledVO.setCurrentPeriodAllChargebackAmount(currentPeriodAllChargebackAmount.toString());
                salesTiledVO.setCurrentPeriodPartChargebackNum(currentPeriodPartChargebackNum);
                salesTiledVO.setCurrentPeriodPartChargebackAmount(currentPeriodPartChargebackAmount.toString());
                salesTiledVO.setCurrentPeriodPartNoChargebackAmount(currentPeriodPartNoChargebackAmount.toString());
                currentPeriodChargeBackList.add(salesTiledVO);
            });
        }
        return currentPeriodChargeBackList;
    }
}