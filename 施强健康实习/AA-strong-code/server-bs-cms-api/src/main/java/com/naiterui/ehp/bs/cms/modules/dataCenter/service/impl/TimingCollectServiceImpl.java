package com.naiterui.ehp.bs.cms.modules.dataCenter.service.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.cms.common.utils.ClassCompareUtil;
import com.naiterui.ehp.bs.cms.modules.dataCenter.mapper.TimingCollectMapper;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationAnalysisPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.OperationSummaryPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.po.SalesSummaryPO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.service.TimingCollectService;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.TimeDateVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/11/11
 * @Description:
 */
@Slf4j
@Service
public class TimingCollectServiceImpl implements TimingCollectService {

    /**
     * 运营定时汇总数据
     */
    private static final String PREFIX_OPERATION_SUMMARY = "timing_operation_summary";
    
    /**
     * 运营定时汇总数据
     */
    private static final String PREFIX_SALES_SUMMARY = "timing_sales_summary";

    /**
     * 格式化LocalDateTime
     */
    private static final DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // 默认读取数据每次插入条数
    public static final Integer NUM = 35000;

    //1天
    public static final Long ONE_DAY = 1L;

    @Autowired
    private TimingCollectMapper timingCollectMapper;

    @Override
    public void operationSummary(Date startDate, Date endDate) {
        //如果起止时间为空，则为定时任务走此
        if (startDate == null && endDate == null) {
            //处理时间（主要处理跨天）
            List<LocalDate> localDateList = timeHandle(PREFIX_OPERATION_SUMMARY);
            if (CollectionUtils.isNotEmpty(localDateList)) {
                localDateList.forEach(l -> saveOperationSummaryData(l));
            }
        } else { //补发任务走此
            ZoneId zoneId = ZoneId.systemDefault();
            Instant instantStart = startDate.toInstant();
            // atZone()方法返回在指定时区从此Instant生成的ZonedDateTime。
            LocalDate localStartDate = instantStart.atZone(zoneId).toLocalDate();
            //相差多少天
            int days = handleReissueDate(startDate, endDate);
            for (int i = 0; i < days; i++) {
                //保存每日运营汇总数据
                saveOperationSummaryData(localStartDate);
                localStartDate = localStartDate.plusDays(ONE_DAY);
            }
        }
    }

    @Override
    public void salesSummary(Date startDate, Date endDate) {
        //定时任务走此
        if (startDate == null && endDate == null) {
            //处理时间（主要处理跨天）
            List<LocalDate> localDateList = timeHandle(PREFIX_SALES_SUMMARY);
            if (CollectionUtils.isNotEmpty(localDateList)) {
                //保存每日销售汇总数据
                localDateList.forEach(l -> savesSalesSummaryData(l));
        }
        } else {  //补发任务走此
            ZoneId zoneId = ZoneId.systemDefault();
            Instant instantStart = startDate.toInstant();
            // atZone()方法返回在指定时区从此Instant生成的ZonedDateTime。
            LocalDate localStartDate = instantStart.atZone(zoneId).toLocalDate();
            //相差多少天
            int days = handleReissueDate(startDate, endDate);
            for (int i = 0; i < days; i++) {
                //保存每日销售汇总数据
                savesSalesSummaryData(localStartDate);
                localStartDate = localStartDate.plusDays(ONE_DAY);
            }
        }
    }

    /**
     * 执行每日运营分析数据批处理
     */
    @Override
    public void operatAnalysis() {
        //查询是否第一次执行批处理
       Integer num= timingCollectMapper.selectOperationAnalysis();
       if(num==0){
           selectOperatAnalysis(null);
       }else {
            selectOperatAnalysis(LocalDate.now().plusDays(-1));
        }
    }

    /**
     * 时间处理
     *
     * @param lastOperationTimeKey
     * @return
     */
    private List<LocalDate> timeHandle(String lastOperationTimeKey) {
        //开始时间
        LocalDate startDate;
        //结束时间
        LocalDate endDate;
        Object timeObject = RedisUtil.valueOps().getObject(lastOperationTimeKey);
        if (timeObject != null) {
            Date date = new Date(Long.valueOf(timeObject.toString()));
            ZoneId zoneId = ZoneId.systemDefault();
            Instant instantStart = date.toInstant();
            // atZone()方法返回在指定时区从此Instant生成的ZonedDateTime。
            startDate = instantStart.atZone(zoneId).toLocalDate();
        } else {
            RedisUtil.valueOps().set(lastOperationTimeKey, System.currentTimeMillis());
            return new ArrayList<>(0);
        }
        //记录查询的时间
        endDate = LocalDate.now();
        List<LocalDate> timeDateVOList = new ArrayList<>();
        RedisUtil.valueOps().set(lastOperationTimeKey, System.currentTimeMillis());
        log.info("startDate:{},endDate:{}",startDate,endDate);
        if (!startDate.equals(endDate)) {
            //相差多少天
            int days = Integer.valueOf(String.valueOf(endDate.toEpochDay() - startDate.toEpochDay() + 1));
            for (int i = 0; i < days; i++) {
                timeDateVOList.add(startDate);
                startDate.plusDays(1);
            }
        } else {
            timeDateVOList.add(startDate);
        }
        return timeDateVOList;
    }

    /**
     * 处理补发任务时间
     *
     * @param startDate
     * @param endDate
     * @return
     */
    public Integer handleReissueDate(Date startDate, Date endDate) {
        ZoneId zoneId = ZoneId.systemDefault();
        Instant instantStart = startDate.toInstant();
        // atZone()方法返回在指定时区从此Instant生成的ZonedDateTime。
        LocalDate localStartDate = instantStart.atZone(zoneId).toLocalDate();
        Instant instantEndDate = endDate.toInstant();
        // atZone()方法返回在指定时区从此Instant生成的ZonedDateTime。
        LocalDate localEndDate = instantEndDate.atZone(zoneId).toLocalDate();
        long betweenDays = localEndDate.toEpochDay() - localStartDate.toEpochDay() + 1;
        //相差多少天
        return Integer.valueOf(String.valueOf(betweenDays));
    }

    /**
     * 保存每日运营汇总数据
     *
     * @param date
     */
    private void saveOperationSummaryData(LocalDate date) {
        //查询需要更新的数据
        List<OperationSummaryPO> operationSummaryList = timingCollectMapper.operationSummary(date);
        log.debug("operationSummaryList:{}", JSON.toJSONString(operationSummaryList));
//        if(LocalDate.now().equals(date)){
        Map<String, List<OperationSummaryPO>> nowUniqueMap = operationSummaryList.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getErpId() + "_" + e.getCollectDate()));
        Map<String, List<OperationSummaryPO>> nowDoctorIdMap = operationSummaryList.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getCollectDate()));
        //查询数据库已经存在的数据
        List<OperationSummaryPO> existOperationSummaryList = timingCollectMapper.selectOperationsDataByDate(date);
        log.debug("existOperationSummaryList:{}", JSON.toJSONString(existOperationSummaryList));
        Map<String, List<OperationSummaryPO>> existUniqueMap = existOperationSummaryList.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getErpId() + "_" + e.getCollectDate()));
        Map<String, List<OperationSummaryPO>> existDoctorIdMap = existOperationSummaryList.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getCollectDate()));
        //处理换代表后医生数据统计重复问题
        existDoctorIdMap.forEach((k,v)->{
            List<OperationSummaryPO> nowDoctorList = nowDoctorIdMap.get(k);
            //今日医生有数据
            if(CollectionUtils.isNotEmpty(nowDoctorList)){
                Map<String, List<OperationSummaryPO>> existNowDayErpAndDocMap = v.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getErpId() + "_" + e.getCollectDate()));
                Map<String, List<OperationSummaryPO>> nowDayErpAndDocMap = nowDoctorList.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getErpId() + "_" + e.getCollectDate()));
                nowDayErpAndDocMap.forEach((k1,v1)->{
                    OperationSummaryPO now = v1.get(0);
                    existNowDayErpAndDocMap.forEach((k2,v2)->{
                        if(!k1.equals(k2)){
                            OperationSummaryPO exist = v2.get(0);
                            now.setRecomNum(now.getRecomNum()-exist.getRecomNum());
                            now.setSaleNum(now.getSaleNum()-exist.getSaleNum());
                            now.setSales(now.getSales()-exist.getSales());
                            now.setSalePatientNum(now.getSalePatientNum()-exist.getSalePatientNum());
                            now.setNotSaleNum(now.getNotSaleNum()-exist.getNotSaleNum());
                            now.setNotSales(now.getNotSales()-exist.getNotSales());
                            now.setConsultNum(now.getConsultNum()-exist.getConsultNum());
                            now.setAllRecomSales(now.getAllRecomSales()-exist.getAllRecomSales());
                            now.setInterviewSales(now.getInterviewSales()-exist.getInterviewSales());
                        }
                    });
                    nowUniqueMap.put(k1,v1);
                });
            
            }
        });
        List<OperationSummaryPO> insertOperationSummaryList = new ArrayList<>();
        List<OperationSummaryPO> updateOperationSummaryList = new ArrayList<>();
        nowUniqueMap.forEach((k, v) -> {
            List<OperationSummaryPO> list = existUniqueMap.get(k);
            if (CollectionUtils.isNotEmpty(list)) {
                OperationSummaryPO n = v.get(0);
                OperationSummaryPO l = list.get(0);
                if (!ClassCompareUtil.compareObject(n, l)) {
                    n.setId(l.getId());
                    updateOperationSummaryList.add(n);
                }
            } else {
                insertOperationSummaryList.add(v.get(0));
            }
        });
        if (CollectionUtils.isNotEmpty(insertOperationSummaryList)) {
            //每次插入35000 完全插满总字节248 每次插入的大小为max_allowed_packet的一半，经计算约为35000条
            List<List<OperationSummaryPO>> partition = Lists.partition(insertOperationSummaryList, NUM);
            log.debug("insertOperationSummaryList:{}", JSON.toJSONString(partition));
            partition.forEach(p -> timingCollectMapper.insertOperationsCollect(p));
        }
        if (CollectionUtils.isNotEmpty(updateOperationSummaryList)) {
            //每次插入35000 完全插满总字节248 每次插入的大小为max_allowed_packet的一半，经计算约为35000条
            List<List<OperationSummaryPO>> partition = Lists.partition(updateOperationSummaryList, NUM);
            log.debug("updateOperationSummaryList:{}", JSON.toJSONString(partition));
            partition.forEach(p -> timingCollectMapper.updateOperationsCollect(p));
        }
//        }else{
//            List<List<OperationSummaryPO>> partition = Lists.partition(operationSummaryList, NUM);
//            partition.forEach(p->timingCollectMapper.insertOrUpdateOperationsCollect(p));
//        }
    }

    /**
     * 新增运营分析数据
     * @param date 汇总日期
     */
    private void selectOperatAnalysis(LocalDate date){
        List<OperationAnalysisPO> operationAnalysisPOS = new ArrayList<>();
        if (date !=null){
            //删除旧汇总日期数据
             timingCollectMapper.deleteOperatAnalysis(date);
             operationAnalysisPOS = timingCollectMapper.operationAnalysisDaliy(date);
        }else {
            //初始化存量数据查询插入
            operationAnalysisPOS = timingCollectMapper.operationAnalysis();
        }
        timingCollectMapper.insertOperatAnalysisCollect(operationAnalysisPOS);
}


    /**
     * 保存每日销售汇总数据
     *
     * @param date
     */
    private void savesSalesSummaryData(LocalDate date) {
        //需要或者更新的数据
        List<SalesSummaryPO> salesSummaryList = timingCollectMapper.salesSummary(date);
        log.debug("salesSummaryList:{}", JSON.toJSONString(salesSummaryList));
//        if(LocalDate.now().equals(date)){
        Map<String, List<SalesSummaryPO>> nowUniqueMap = salesSummaryList.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getErpId() + "_" + e.getCollectDate()));
        Map<String, List<SalesSummaryPO>> nowDoctorIdMap = salesSummaryList.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getCollectDate()));

        //查询数据库已经存在的数据
        List<SalesSummaryPO> existOperationSummaryList = timingCollectMapper.selectSalesDataByDate(date);
        log.debug("existOperationSummaryList:{}", JSON.toJSONString(existOperationSummaryList));
        Map<String, List<SalesSummaryPO>> existUniqueMap = existOperationSummaryList.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getErpId() + "_" + e.getCollectDate()));
        Map<String, List<SalesSummaryPO>> existDoctorIdMap = existOperationSummaryList.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getCollectDate()));
        //处理换代表后医生数据统计重复问题
        existDoctorIdMap.forEach((k,v)->{
            List<SalesSummaryPO> nowDoctorList = nowDoctorIdMap.get(k);
            //今日医生有数据
            if(CollectionUtils.isNotEmpty(nowDoctorList)){
                Map<String, List<SalesSummaryPO>> existNowDayErpAndDocMap = v.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getErpId() + "_" + e.getCollectDate()));
                Map<String, List<SalesSummaryPO>> nowDayErpAndDocMap = nowDoctorList.stream().collect(Collectors.groupingBy(e -> e.getDoctorId() + "_" + e.getErpId() + "_" + e.getCollectDate()));
                nowDayErpAndDocMap.forEach((k1,v1)->{
                    SalesSummaryPO now = v1.get(0);
                    existNowDayErpAndDocMap.forEach((k2,v2)->{
                        if(!k1.equals(k2)){
                            SalesSummaryPO exist = v2.get(0);
                            now.setChineseSales(now.getChineseSales()-exist.getChineseSales());
                            now.setWesternSales(now.getWesternSales()-exist.getWesternSales());
                            now.setAllSales(now.getAllSales()-exist.getAllSales());
                            now.setBugRecomNum(now.getBugRecomNum()-exist.getBugRecomNum());
                        }
                    });
                    nowUniqueMap.put(k1,v1);
                });

            }
        });
        
        List<SalesSummaryPO> insertOperationSummaryList = new ArrayList<>();
        List<SalesSummaryPO> updateOperationSummaryList = new ArrayList<>();
        nowUniqueMap.forEach((k, v) -> {
            List<SalesSummaryPO> list = existUniqueMap.get(k);
            if (CollectionUtils.isNotEmpty(list)) {
                SalesSummaryPO n = v.get(0);
                SalesSummaryPO l = list.get(0);
                if (!ClassCompareUtil.compareObject(n, l)) {
                    n.setId(l.getId());
                    updateOperationSummaryList.add(n);
                }
            } else {
                insertOperationSummaryList.add(v.get(0));
            }
        });
        if (CollectionUtils.isNotEmpty(insertOperationSummaryList)) {
            //每次插入35000 完全插满总字节248 每次插入的大小为max_allowed_packet的一半，经计算约为35000条
            List<List<SalesSummaryPO>> partition = Lists.partition(insertOperationSummaryList, NUM);
            log.debug("existOperationSummaryList:{}", JSON.toJSONString(insertOperationSummaryList));
            partition.forEach(p -> timingCollectMapper.insertSalesCollect(p));
        }
        if (CollectionUtils.isNotEmpty(updateOperationSummaryList)) {
            //每次插入35000 完全插满总字节248 每次插入的大小为max_allowed_packet的一半，经计算约为35000条
            List<List<SalesSummaryPO>> partition = Lists.partition(updateOperationSummaryList, NUM);
            log.debug("existOperationSummaryList:{}", JSON.toJSONString(updateOperationSummaryList));
            partition.forEach(p -> timingCollectMapper.updateSalesCollect(p));
        }
//        }else {
//            //每次插入70000 完全插满总字节248 每次插入的大小为max_allowed_packet的一半，经计算约为70000条
//            List<List<SalesSummaryPO>> partition = Lists.partition(salesSummaryList, NUM);
//            partition.forEach(p -> timingCollectMapper.insertOrUpdateSalesSummary(p));
//        }
    }
}