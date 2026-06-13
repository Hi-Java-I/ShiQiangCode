package com.naiterui.ehp.bs.cms.modules.report.service.impl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.MailUtils;
import com.naiterui.ehp.bs.cms.common.utils.ProfileUtil;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.DoctorOperationSalesMapper;
import com.naiterui.ehp.bs.cms.modules.report.EmailEnum;
import com.naiterui.ehp.bs.cms.modules.report.mapper.ExportRecommendAndOrderDayReportMapper;
import com.naiterui.ehp.bs.cms.modules.report.po.DailySalesPO;
import com.naiterui.ehp.bs.cms.modules.report.po.PropagandaCentePO;
import com.naiterui.ehp.bs.cms.modules.report.service.RegularReportService;
import com.naiterui.ehp.bs.cms.modules.report.vo.RecordDayInfoVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.RecordDoctorInfoVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.collect.CollectVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.BussinessDoctorExcelVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.DoctorInfoExcelVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularDailyDayDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularDailyMonthDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularDaySalesVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularMonthSalesVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularSkuDayDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.regular.RegularSkuMonthDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.secretRegular.SecretRegularDailyDayDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.secretRegular.SecretRegularDailyMonthDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.secretRegular.SecretRegularDaySalesVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.secretRegular.SecretRegularMonthSalesVO;

import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.enmus.ExcelType;
import cn.afterturn.easypoi.excel.export.ExcelExportService;
import lombok.extern.slf4j.Slf4j;

/**
 * @Auther: lw
 * @Date: 2020/4/27
 * @Description:
 */
@Slf4j
@Service
public class RegularReportImpl implements RegularReportService {
    @Autowired
    private DoctorOperationSalesMapper doctorOperationSalesMapper;

    @Autowired
    private ExportRecommendAndOrderDayReportMapper exportRecommendAndOrderDayReportMapper;

    @Value("${file.base.prefix}")
    private String fileBasePrefix;

    /**
     * 邮件接收人
     */
    private static String[] TARGAETS = new String[] {
    		EmailEnum.TONG_JIAN_JIANG.getEmail(), EmailEnum.YAO_MIN1.getEmail(),
    		EmailEnum.HU_SHENG_TE.getEmail(), EmailEnum.XIE_LU.getEmail(), 
    		EmailEnum.LU_LI_SHAN.getEmail(),EmailEnum.JIANG_YI_RU.getEmail(),
            EmailEnum.ZHOU_YU_FAN.getEmail(),EmailEnum.WEI_CHEN_XI.getEmail()
    		};

    @Override
    public void exportDoctorOperationSalesData(String desDate) throws Exception {
        LocalDate localDate;
        if (desDate != null) {
            localDate = LocalDate.parse(desDate);
        } else {
            //凌晨时间，取前一天
            localDate = LocalDate.now().minusDays(1);
        }

        String localDateStr = localDate.toString();

        //月份
        YearMonth yearMonth = YearMonth.of(localDate.getYear(), localDate.getMonthValue());
        String yearMonthStr = yearMonth.toString();
        //拼装日期
        //上周
        LocalDate lastWeek = localDate.minusWeeks(1);
        DailySalesPO dailySalesPO = new DailySalesPO();
        dailySalesPO
                .setToday(localDateStr)
                .setYesterday(localDate.minusDays(1).toString())
                .setWeekToDate(localDate.with(DayOfWeek.MONDAY).toString())
                .setLastWeekStart(lastWeek.with(DayOfWeek.MONDAY).toString())
                .setLastWeekEnd(lastWeek.with(DayOfWeek.SUNDAY).toString())
                .setMonthToDate(yearMonth.toString())
                .setLastMonth(yearMonth.minusMonths(1).toString())
                .setYearToDate(String.valueOf(yearMonth.getYear()));

        //获取医生姓名，省份，医院名称
        Map<Long, DoctorInfoExcelVO> recordDoctorMap = getRecordDoctor();

        //医药代表和医生的关系
        Map<Long, BussinessDoctorExcelVO> bussinessDoctorMap = getBussinessDoctorReleation();

        //隐秘日销售数据
        List<SecretRegularDaySalesVO> secretDaySalesList = new ArrayList<>();
        //医生日销售Sheet
        List<RegularDaySalesVO> daySalesList = doctorDailySalesSheet(dailySalesPO, bussinessDoctorMap, recordDoctorMap, secretDaySalesList);

        //隐秘月销售数据
        List<SecretRegularMonthSalesVO> secretMonthSalesList = new ArrayList<>();
        //医生月销售Sheet
        List<RegularMonthSalesVO> monthSalesList = doctorMonthSalesSheet(yearMonthStr, bussinessDoctorMap, recordDoctorMap, secretMonthSalesList);

        //隐秘日运营数据
        List<SecretRegularDailyDayDataVO> secretDayOperationDataList = new ArrayList<>();
        //医生日运营Sheet
        List<RegularDailyDayDataVO> dayOperationDataList = doctorDailyOperationSheet(localDateStr, bussinessDoctorMap, recordDoctorMap, secretDayOperationDataList);

        //隐秘月运营数据
        List<SecretRegularDailyMonthDataVO> secretMonthOperationDataList = new ArrayList<>();
        //医生月运营Sheet
        List<RegularDailyMonthDataVO> monthOperationDataList = doctorMonthOperationSheet(yearMonthStr, bussinessDoctorMap, recordDoctorMap, secretMonthOperationDataList);

        //药品日数据
        List<RegularSkuDayDataVO> skuDayDataList = drugDailySheet(localDateStr);

        //药品月数据
        List<RegularSkuMonthDataVO> skuMonthDatalist = drugMonthSheet(yearMonthStr);

        //处理为完整的Excel
        SXSSFWorkbook completeExcel = handleToCompleteExcel(daySalesList, monthSalesList, dayOperationDataList, monthOperationDataList, skuDayDataList, skuMonthDatalist);

        //处理为隐秘的Excel
        SXSSFWorkbook secretExcel = handleToSecretExcel(secretDaySalesList, secretMonthSalesList, secretDayOperationDataList, secretMonthOperationDataList);

        //发送邮件
        sendEmail(completeExcel, secretExcel, localDateStr);
    }

    @Override
    public void exportDoctorCollectSalesData(String desDate, Integer type) throws Exception {
        String title = "12小时";
        if (type == null) {
            type = 1;
        }
        LocalDate localDate = LocalDate.now();
        if (desDate != null) {
            localDate = LocalDate.parse(desDate);
        } else {
            //前一天汇总数据
            if (type == 0) {
                localDate = LocalDate.now().minusDays(1);
                title = "24小时";
            }
        }
        //月份
        YearMonth yearMonth = YearMonth.of(localDate.getYear(), localDate.getMonthValue());
        String day = localDate.toString();
        String moth = yearMonth.toString();
        List<CollectVO> collectList = doctorOperationSalesMapper.selectCollectData(day, moth);
        ExportParams params = new ExportParams();
        params.setType(ExcelType.XSSF);
        //创建Excel结构 
        SXSSFWorkbook workbook = new SXSSFWorkbook(-1);
        //创建sheet方法类
        ExcelExportService excelExportService = new ExcelExportService();
        params.setSheetName("回回健康每日数据汇总");
        excelExportService.createSheet(workbook, params, CollectVO.class, collectList);
        //发送邮件
        sendCollectEmail(workbook, day, title);
    }

    @Override
    public void exportDoctorInfoData() throws Exception {
        List<RecordDoctorInfoVO> recordDoctorInfoList = doctorOperationSalesMapper.exportDoctorInfoData();
        ExportParams params = new ExportParams();
        params.setType(ExcelType.XSSF);
        //创建Excel结构 
        SXSSFWorkbook workbook = new SXSSFWorkbook(-1);
        //创建sheet方法类
        ExcelExportService excelExportService = new ExcelExportService();
        String titSheetName = "回回健康备案医生含测试";
        params.setSheetName(titSheetName);
        excelExportService.createSheet(workbook, params, RecordDoctorInfoVO.class, recordDoctorInfoList);
        //发送邮件
        sendDoctorInfoEmail(workbook, LocalDate.now().toString(), titSheetName);
    }

    @Override
    public void exportRecomAndOrderDayReport(String desDate, Integer type) throws Exception {
        String title = "12小时";
        if (type == null) {
            type = 1;
        }
        LocalDate localDate = LocalDate.now();
        if (desDate != null) {
            localDate = LocalDate.parse(desDate);
        } else {
            //前一天汇总数据
            if (type == 0) {
                localDate = LocalDate.now().minusDays(1);
                title = "24小时";
            }
        }
        desDate = DateUtils.parseLocalDateToString(localDate);

        //生成excell
        String basePath = "/" + fileBasePrefix + "/report/";
//        String basePath = "E:/" + fileBasePrefix + "/report/";
        String startTime = DateUtils.getMinLocalDateTime(localDate);
        String endTime = DateUtils.getMaxLocalDateTime(localDate);
        //取当天12:00:00
        if (type.equals(1)) {
            endTime = DateUtils.get12HLocalDateTime(localDate);
        }
        String month = DateUtils.parseLocalDateToStringByFormat(localDate, DateUtils.YEAR_MONTH_FORMAT);

        Long chineseDoctorNum = exportRecommendAndOrderDayReportMapper.chineseDoctorNum(startTime, endTime);
        Long chineseAllRecomNum = exportRecommendAndOrderDayReportMapper.chineseAllRecomNum(startTime, endTime);
        Long chineseBuyRecommedNum = exportRecommendAndOrderDayReportMapper.chineseBuyRecommedNum(startTime, endTime);
        Long doctorNum = exportRecommendAndOrderDayReportMapper.doctorNum(startTime, endTime);
        Long allRecomNum = exportRecommendAndOrderDayReportMapper.allRecomNum(startTime, endTime);
        Long buyRecomNum = exportRecommendAndOrderDayReportMapper.buyRecomNum(startTime, endTime);
        Long chineseSalesFee = exportRecommendAndOrderDayReportMapper.chineseSalesFee(desDate);
        Long salesFee = exportRecommendAndOrderDayReportMapper.salesFee(desDate);
        Long monthSalesFee = exportRecommendAndOrderDayReportMapper.monthSalesFee(month);
        Long totalSalesFee = exportRecommendAndOrderDayReportMapper.totalSalesFee();
        RecordDayInfoVO specialFee = exportRecommendAndOrderDayReportMapper.selectSpecialFee(desDate, month);
        log.debug("specialFee" + JSON.toJSON(specialFee));
        RecordDayInfoVO recordDayInfoVO = RecordDayInfoVO.builder()
                .date(desDate + " " + title)
                .chineseDoctorNum(chineseDoctorNum == null ? "0" : chineseDoctorNum.toString())
                .chineseAllRecomNum(chineseAllRecomNum == null ? "0" : chineseAllRecomNum.toString())
                .chineseBuyRecommedNum(chineseBuyRecommedNum == null ? "0" : chineseBuyRecommedNum.toString())
                .doctorNum(doctorNum == null ? "0" : doctorNum.toString())
                .allRecomNum(allRecomNum == null ? "0" : allRecomNum.toString())
                .buyRecomNum(buyRecomNum == null ? "0" : buyRecomNum.toString())
                .chineseSalesFee(chineseSalesFee == null ? "0.00" : new BigDecimal(chineseSalesFee.toString()).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP).toString())
                .salesFee(salesFee == null ? "0.00" : new BigDecimal(salesFee.toString()).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP).toString())
                .monthSalesFee(monthSalesFee == null ? "0.00" : new BigDecimal(monthSalesFee.toString()).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP).toString())
                .totalSalesFee(totalSalesFee == null ? "0.00" : new BigDecimal(totalSalesFee.toString()).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP).toString())
                .build();
        recordDayInfoVO.setDaySpecialFee(specialFee.getDaySpecialFee() == null ? "0.00" : specialFee.getDaySpecialFee());
        recordDayInfoVO.setMonthSpecialFee(specialFee.getMonthSpecialFee() == null ? "0.00" : specialFee.getMonthSpecialFee());
        recordDayInfoVO.setMonthCommonFee(specialFee.getMonthCommonFee() == null ? "0.00" : specialFee.getMonthCommonFee());
        recordDayInfoVO.setMonthChineseSalesFee(specialFee.getMonthChineseSalesFee() == null ? "0.00" : specialFee.getMonthChineseSalesFee());
        recordDayInfoVO.setHistorySpecialSale(specialFee.getHistorySpecialSale() == null ? "0.00" : specialFee.getHistorySpecialSale());
        recordDayInfoVO.setMonthChineseDoctorNum(specialFee.getMonthChineseDoctorNum());
        recordDayInfoVO.setMonthDoctorNum(specialFee.getMonthDoctorNum());
        recordDayInfoVO.setMonthChineseSalesFee(specialFee.getMonthChineseSalesFee());
        //完整Excel
        String dayDataPath = basePath + localDate + "汇总数据.xlsx";
        File dayDataFile = new File(dayDataPath);
        if (dayDataFile.exists()) {
            dayDataFile.delete();
        }
        EasyExcel.write(dayDataPath, RecordDayInfoVO.class).sheet("回回健康每日数据汇总").doWrite(Lists.newArrayList(recordDayInfoVO));
        //发送邮件
        sendCollectEmail(desDate, title);
    }
    
    private static boolean isProductProfile() {
    	return "product".equals(ProfileUtil.getActiveProfile());
    }

    @Override
    public void exportPropagandaCenterData(String desDate) throws Exception {
        //防止文件名64位编码后超长
        System.setProperty("mail.mime.splitlongparameters", "false");
        LocalDate localDate;
        if(StringUtils.isNotBlank(desDate)){
            String[] split = desDate.split("-");
            localDate = LocalDate.of(Integer.valueOf(split[0]),Integer.valueOf(split[1]),Integer.valueOf(split[2]));
        }else {
            localDate = LocalDate.now();
        }
        LocalDate lastWeekTuesday = localDate.with(TemporalAdjusters.previous(DayOfWeek.WEDNESDAY));
        String lastWeekTuesdayStr = lastWeekTuesday.toString();
        String weekTuesdayStr = lastWeekTuesday.with(TemporalAdjusters.next(DayOfWeek.TUESDAY)).toString();
        String weekWednesdayStr = localDate.with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY)).toString();
        List<PropagandaCentePO> propagandaCenterSummaryList = doctorOperationSalesMapper.exportPropagandaCenterSummaryData(lastWeekTuesdayStr, weekWednesdayStr);
        List<PropagandaCentePO> propagandaCenterList = doctorOperationSalesMapper.exportPropagandaCenterData(lastWeekTuesdayStr, weekWednesdayStr);
        propagandaCenterSummaryList.addAll(propagandaCenterList);
        String title = lastWeekTuesdayStr +"到" + weekTuesdayStr +"每周宣广中心数据";
        String basePath = "/" + fileBasePrefix + "/report/";
        //完整Excel
        String dayDataPath = basePath + title + ".xlsx";
        File dayDataFile = new File(dayDataPath);
        if (dayDataFile.exists()) {
            dayDataFile.delete();
        }
        EasyExcel.write(dayDataPath, PropagandaCentePO.class).sheet("每周宣广中心数据").doWrite(Lists.newArrayList(propagandaCenterSummaryList));
        StringBuilder content = new StringBuilder("数据见附件，请查收！说明如下：<br>" + title + "<br>");
        String[] mailFile = new String[]{dayDataPath};
        MailUtils.sqSendMail(new String[] {EmailEnum.HU_SHENG_TE.getEmail(), EmailEnum.ZHANG_KUN_PENG.getEmail()}, content.toString(), title, mailFile, null);
        if (isProductProfile()) {
        	MailUtils.sqSendMail(new String[] {EmailEnum.JIANG_YI_RU.getEmail()}, content.toString(), title, mailFile);
        }
        try {
            dayDataFile.delete();
        }catch (Exception e){
            
        }
    }


    /**
     * 处理为完整的Excel
     *
     * @param daySalesList       日销售数据
     * @param monthSalesList     月销售数据
     * @param dailyDayDataList   日运营数据
     * @param dailyMonthDataList 月运营数据
     * @param skuDayDataList     日数据
     * @param skuMonthDataList   月数据
     * @return
     */
    private SXSSFWorkbook handleToCompleteExcel(List<RegularDaySalesVO> daySalesList, List<RegularMonthSalesVO> monthSalesList,
                                                List<RegularDailyDayDataVO> dailyDayDataList, List<RegularDailyMonthDataVO> dailyMonthDataList,
                                                List<RegularSkuDayDataVO> skuDayDataList, List<RegularSkuMonthDataVO> skuMonthDataList) {
        ExportParams params = new ExportParams();
        params.setType(ExcelType.XSSF);
        //创建Excel结构 
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        //创建sheet方法类
        ExcelExportService excelExportService = new ExcelExportService();

        params.setSheetName("医生日销售数据");
        excelExportService.createSheet(workbook, params, RegularDaySalesVO.class, daySalesList);

        params.setSheetName("医生月销售数据");
        excelExportService.createSheet(workbook, params, RegularMonthSalesVO.class, monthSalesList);

        params.setSheetName("医生日运营数据");
        params.setTitle("title");
        excelExportService.createSheet(workbook, params, RegularDailyDayDataVO.class, dailyDayDataList);

        params.setSheetName("医生月运营数据");
        params.setTitle("title");
        excelExportService.createSheet(workbook, params, RegularDailyMonthDataVO.class, dailyMonthDataList);

        params.setSheetName("药品日数据");
        params.setTitle(null);
        excelExportService.createSheet(workbook, params, RegularSkuDayDataVO.class, skuDayDataList);

        params.setSheetName("药品月数据");
        excelExportService.createSheet(workbook, params, RegularSkuMonthDataVO.class, skuMonthDataList);
        return workbook;
    }

    /**
     * 处理为隐秘的Excel
     *
     * @param daySalesList              医生日销售Sheet
     * @param monthSalesList            医生月销售Sheet
     * @param dailyDayDataList          医生日运营Sheet
     * @param regularDailyMonthDataList 医生月运营Sheet
     */
    private SXSSFWorkbook handleToSecretExcel(List<SecretRegularDaySalesVO> daySalesList, List<SecretRegularMonthSalesVO> monthSalesList, List<SecretRegularDailyDayDataVO> dailyDayDataList, List<SecretRegularDailyMonthDataVO> regularDailyMonthDataList) {
        //创建Excel结构 
        SXSSFWorkbook workbook = new SXSSFWorkbook();
        ExportParams params = new ExportParams();
        params.setType(ExcelType.XSSF);

        //创建sheet方法类
        ExcelExportService excelExportService = new ExcelExportService();

        //创建日销售Sheet
        params.setSheetName("DTS");
        excelExportService.createSheet(workbook, params, SecretRegularDaySalesVO.class, daySalesList);

        //创建月销售Sheet
        params.setSheetName("DMS");
        excelExportService.createSheet(workbook, params, SecretRegularMonthSalesVO.class, monthSalesList);

        //创建日运营sheet
        params.setSheetName("DDOD");
        params.setTitle("title");
        excelExportService.createSheet(workbook, params, SecretRegularDailyDayDataVO.class, dailyDayDataList);

        //创建月运营sheet
        params.setSheetName("DMOD");
        params.setTitle("title");
        excelExportService.createSheet(workbook, params, SecretRegularDailyMonthDataVO.class, regularDailyMonthDataList);
        return workbook;
    }

    /**
     * 获取医生姓名，省份，医院名称
     *
     * @return
     */
    private Map<Long, DoctorInfoExcelVO> getRecordDoctor() {
        //获取所有备案过的医生
        List<DoctorInfoExcelVO> recordDoctorList = doctorOperationSalesMapper.getRecordDoctorList();
        Map<Long, DoctorInfoExcelVO> recordDoctorMap = new HashMap<>();
        recordDoctorList.stream().collect(Collectors.groupingBy(DoctorInfoExcelVO::getDoctorId)).forEach((k, v) -> {
            DoctorInfoExcelVO DoctorInfoExcelVO = new DoctorInfoExcelVO();
            DoctorInfoExcelVO oneIndexValue = v.get(0);
            DoctorInfoExcelVO.setCityName(oneIndexValue.getCityName());
            DoctorInfoExcelVO.setDoctorName(oneIndexValue.getDoctorName());
            DoctorInfoExcelVO.setHospitalName(oneIndexValue.getHospitalName());
            recordDoctorMap.put(k, DoctorInfoExcelVO);
        });
        return recordDoctorMap;
    }

    /**
     * 医生和医药代表关系
     */
    private Map<Long, BussinessDoctorExcelVO> getBussinessDoctorReleation() {
        List<BussinessDoctorExcelVO> busDocRelationList = doctorOperationSalesMapper.getBussinessDoctorRelation();
        //处理医生多个代表负责后的map <doctorId,BussinessDoctorExcelVO>
        Map<Long, BussinessDoctorExcelVO> busDocRelationMap = new HashMap<>();
        busDocRelationList.stream().collect(Collectors.groupingBy(BussinessDoctorExcelVO::getDoctorId)).forEach((k, v) -> {
            BussinessDoctorExcelVO BussinessDoctorExcelVO = new BussinessDoctorExcelVO();
            if (!CollectionUtils.isEmpty(v)) {
                if (v.size() > 1) {
                    //数据合并
                    Set<String> busNamesSet = new LinkedHashSet<>();
                    Set<String> depNamesSet = new LinkedHashSet<>();
                    v.forEach(bus -> {
                    	if (bus.getEgion() != null) {
                    		busNamesSet.add(bus.getEgion());
                    	}
                        if (bus.getBusinessName() != null) {
                        	depNamesSet.add(bus.getBusinessName());
                        }
                    });
                    BussinessDoctorExcelVO.setEgion(Joiner.on(",").join(busNamesSet));
                    BussinessDoctorExcelVO.setBusinessName(Joiner.on(",").join(depNamesSet));
                } else {
                    BussinessDoctorExcelVO.setEgion(v.get(0).getEgion());
                    BussinessDoctorExcelVO.setBusinessName(v.get(0).getBusinessName());
                }
                BussinessDoctorExcelVO.setDepartmentId(v.get(0).getDepartmentId());
                busDocRelationMap.put(k, BussinessDoctorExcelVO);
            }
        });
        return busDocRelationMap;
    }

    /**
     * 医生日销售Sheet
     *
     * @param workbook
     * @param dailySalesPO       查库时间参数
     * @param bussinessDoctorMap 医药代表和医生关系
     * @param recordDoctorMap    已经备案的医生
     * @param params             Excel 参数
     */
    private List<RegularDaySalesVO> doctorDailySalesSheet(DailySalesPO dailySalesPO, Map<Long, BussinessDoctorExcelVO> bussinessDoctorMap, Map<Long, DoctorInfoExcelVO> recordDoctorMap, List<SecretRegularDaySalesVO> secretDaySalesList) {
        //查询日销售数据
        List<RegularDaySalesVO> regularDaySalesVOList = doctorOperationSalesMapper.getRegularDaySalesVO(dailySalesPO);
        //处理日销售和月销售大区，代表和备案医生关联
        handleRegBusData(regularDaySalesVOList, bussinessDoctorMap, recordDoctorMap);
        //隐秘日销售数据
        regularDaySalesVOList.forEach(ds -> {
            SecretRegularDaySalesVO sRds = new SecretRegularDaySalesVO();
            BeanUtils.copyProperties(ds, sRds);
            secretDaySalesList.add(sRds);
        });

        return regularDaySalesVOList;
    }

    /**
     * 医生月销售Sheet
     *
     * @param workbook
     * @param month              查库时间参数，月份
     * @param bussinessDoctorMap 医药代表和医生关系
     * @param recordDoctorMap    已经备案的医生
     * @param params             Excel 参数
     */
    private List<RegularMonthSalesVO> doctorMonthSalesSheet(String month, Map<Long, BussinessDoctorExcelVO> bussinessDoctorMap, Map<Long, DoctorInfoExcelVO> recordDoctorMap, List<SecretRegularMonthSalesVO> secretMonthSalesList) {
        //查询医生月销售数据
        List<RegularMonthSalesVO> regularMonthSalesVOList = doctorOperationSalesMapper.getRegularMonthSalesVO(month);
        //处理日销售和月销售大区，代表和备案医生关联
        handleRegBusData(regularMonthSalesVOList, bussinessDoctorMap, recordDoctorMap);
        regularMonthSalesVOList.forEach(ds -> {
            SecretRegularMonthSalesVO srms = new SecretRegularMonthSalesVO();
            BeanUtils.copyProperties(ds, srms);
            secretMonthSalesList.add(srms);
        });

        return regularMonthSalesVOList;
    }

    /**
     * 医生日运营Sheet
     *
     * @param workbook
     * @param localDateStr       查库时间参数，天
     * @param bussinessDoctorMap 医药代表和医生关系
     * @param recordDoctorMap    已经备案的医生
     * @param params
     */
    private List<RegularDailyDayDataVO> doctorDailyOperationSheet(String localDateStr, Map<Long, BussinessDoctorExcelVO> bussinessDoctorMap, Map<Long, DoctorInfoExcelVO> recordDoctorMap, List<SecretRegularDailyDayDataVO> secretDailyDayList) {
        String zero = "0";
        String zeroToZero = "0.0";
        String zeroToZeroToZero = "0.00";
        //日常数据
        List<RegularDailyDayDataVO> dailyDayDataList = doctorOperationSalesMapper.getRegularDailyDayDataVO(localDateStr);
        //运营数据
        List<RegularDailyDayDataVO> operationDataList = doctorOperationSalesMapper.getRegularDayOperationDataVO(localDateStr);
        //医生转化率
        List<RegularDailyDayDataVO> doctorDayConverList = doctorOperationSalesMapper.getDoctorDayConver(localDateStr);
        //未购买处方单价
        List<RegularDailyDayDataVO> doctorDaynotBuyList = doctorOperationSalesMapper.getDoctorDayNotBuy(localDateStr);

        Map<Long, List<RegularDailyDayDataVO>> operationDataMap = operationDataList.stream().collect(Collectors.groupingBy(RegularDailyDayDataVO::getDoctorId));
        Map<Long, List<RegularDailyDayDataVO>> doctorDayConverMap = doctorDayConverList.stream().collect(Collectors.groupingBy(RegularDailyDayDataVO::getDoctorId));
        Map<Long, List<RegularDailyDayDataVO>> doctorDaynotBuyMap = doctorDaynotBuyList.stream().collect(Collectors.groupingBy(RegularDailyDayDataVO::getDoctorId));
        for (int i = 0; i < dailyDayDataList.size(); i++) {
            RegularDailyDayDataVO d = dailyDayDataList.get(i);
            Long doctorId = d.getDoctorId();
            //医生姓名，省份，医院名称
            DoctorInfoExcelVO DoctorInfoExcelVO = recordDoctorMap.get(doctorId);
            if (DoctorInfoExcelVO != null) {
                d.setDoctorName(DoctorInfoExcelVO.getDoctorName());
                d.setCityName(DoctorInfoExcelVO.getCityName());
                d.setHospitalName(DoctorInfoExcelVO.getHospitalName());
                d.setMedicationNum(d.getRecomNum());
                d.setBuyMedicationNum(d.getBuyRecomNum());

                //大区，代表
                BussinessDoctorExcelVO BussinessDoctorExcelVO = bussinessDoctorMap.get(doctorId);

                if (BussinessDoctorExcelVO != null) {
                    d.setEgion(BussinessDoctorExcelVO.getEgion());
                    d.setBusinessName(BussinessDoctorExcelVO.getBusinessName());
                    d.setDepartmentId(BussinessDoctorExcelVO.getDepartmentId());
                }

                //问诊费
                String interviewSales = zero;
                String certStatus = "否";
                //医生运营数据
                List<RegularDailyDayDataVO> oDataList = operationDataMap.get(doctorId);
                //医生运营数据
                if (!CollectionUtils.isEmpty(oDataList)) {
                    RegularDailyDayDataVO oData = oDataList.get(0);
                    d.setInterviewNum(oData.getInterviewNum());
                    d.setTodaySales(oData.getTodaySales());
                    interviewSales = oData.getInterviewSales();
                    if (interviewSales.equals(zeroToZero) || interviewSales.equals(zeroToZeroToZero)) {
                        interviewSales = zero;
                    }
                    d.setInterviewSales(interviewSales);
                    certStatus = oData.getCertStatus() != null && oData.getCertStatus() == 1 ? "是" : "否";
                }

                //医生转化率
                List<RegularDailyDayDataVO> cDataList = doctorDayConverMap.get(doctorId);
                //医生转化率
                RegularDailyDayDataVO cData = cDataList.get(0);
                //是否审核通过
                String isRecorded = cData.getRecordedTime() != null ? "是" : "否";
                d.setRecordStatus(isRecorded);
                d.setRecorded(isRecorded);
                d.setCertStatusStr(certStatus);
                d.setTotalBuyMedicationNum(d.getBuyRecomNum());
                d.setTotalMedicationNum(d.getRecomNum());
                d.setTotalMedicationSales(cData.getTotalMedicationSales());
                d.setBuyUnitPrice(cData.getBuyUnitPrice());
                d.setNotBuyMedicationNum(d.getRecomNum() - d.getBuyRecomNum());
                d.setTodaySales(cData.getTotalMedicationSales());
                //未购买处方单价
                List<RegularDailyDayDataVO> bDataList = doctorDaynotBuyMap.get(doctorId);
                if (!CollectionUtils.isEmpty(bDataList)) {
                    RegularDailyDayDataVO bData = bDataList.get(0);
                    if (bData.getNotBuyMedicationSales() != null) {
                        d.setNotBuyMedicationSales(bData.getNotBuyMedicationSales());
                    }
                    if (bData.getNotBuyUnitPrice() != null) {
                        d.setNotBuyUnitPrice(bData.getNotBuyUnitPrice());
                    }
                }
                if (zeroToZeroToZero.equals(d.getNotBuyMedicationSales())) {
                    d.setNotBuyMedicationSales(zero);
                }
                d.setTotalMedicationUnitPrice(cData.getTotalMedicationUnitPrice());
                d.setMedicationUnitPrice(cData.getMedicationUnitPrice());
                d.setTransInterviewSales(interviewSales);
                d.setRecordedTime(cData.getRecordedTime());
                d.setFirstOrderTime(cData.getFirstOrderTime());
            } else {
                //移除有备案无时间的测试人员
                dailyDayDataList.remove(i);
                i--;
            }
        }
        //根据大区升序排
        dailyDayDataList.sort(Comparator.comparing(BussinessDoctorExcelVO::getDepartmentId, Comparator.nullsLast(Long::compareTo)));

        //隐秘日运营Excel数据
        dailyDayDataList.forEach(ds -> {
            SecretRegularDailyDayDataVO srdd = new SecretRegularDailyDayDataVO();
            BeanUtils.copyProperties(ds, srdd);
            secretDailyDayList.add(srdd);
        });
        return dailyDayDataList;
    }

    /**
     * 医生月运营Sheet
     *
     * @param workbook
     * @param monthStr           查库时间参数，月 2020-04
     * @param bussinessDoctorMap 医药代表和医生关系
     * @param recordDoctorMap    已经备案的医生
     * @param params             Excel参数
     */
    private List<RegularDailyMonthDataVO> doctorMonthOperationSheet(String monthStr, Map<Long, BussinessDoctorExcelVO> bussinessDoctorMap, Map<Long, DoctorInfoExcelVO> recordDoctorMap, List<SecretRegularDailyMonthDataVO> secretDailyMonthList) {
        //日常数据
        List<RegularDailyMonthDataVO> dailyMonthDataList = doctorOperationSalesMapper.getRegularDailyMonthDataVO(monthStr);
        //运营数据
        List<RegularDailyMonthDataVO> operationDataList = doctorOperationSalesMapper.getRegularMonthOperationDataVO(monthStr);
        Map<Long, List<RegularDailyMonthDataVO>> operationDataMap = operationDataList.stream().collect(Collectors.groupingBy(RegularDailyMonthDataVO::getDoctorId));
        for (int i = 0; i < dailyMonthDataList.size(); i++) {
            RegularDailyMonthDataVO d = dailyMonthDataList.get(i);
            Long doctorId = d.getDoctorId();

            //医生姓名，省份，医院名称
            DoctorInfoExcelVO DoctorInfoExcelVO = recordDoctorMap.get(doctorId);
            if (DoctorInfoExcelVO != null) {
                d.setDoctorName(DoctorInfoExcelVO.getDoctorName());
                d.setCityName(DoctorInfoExcelVO.getCityName());
                d.setHospitalName(DoctorInfoExcelVO.getHospitalName());
                //大区，代表
                BussinessDoctorExcelVO BussinessDoctorExcelVO = bussinessDoctorMap.get(doctorId);
                if (BussinessDoctorExcelVO != null) {
                    d.setEgion(BussinessDoctorExcelVO.getEgion());
                    d.setBusinessName(BussinessDoctorExcelVO.getBusinessName());
                    d.setDepartmentId(BussinessDoctorExcelVO.getDepartmentId());
                }
                //医生运营数据
                List<RegularDailyMonthDataVO> oDataList = operationDataMap.get(doctorId);
                d.setMedicationNum(d.getRecomNum());
                d.setBuyMedicationNum(d.getBuyRecomNum());
                if (!CollectionUtils.isEmpty(oDataList)) {
                    //医生运营数据
                    RegularDailyMonthDataVO oData = oDataList.get(0);
                    d.setInterviewNum(oData.getInterviewNum());
                    d.setInterviewSales(oData.getInterviewSales());
                    d.setMonthSales(oData.getMonthSales());
                } else {
                    d.setInterviewNum(0);
                    d.setInterviewSales(0);
                    d.setMonthSales("0");
                }
            } else {
                dailyMonthDataList.remove(i);
                i--;
            }
        }
        //根据大区升序排
        dailyMonthDataList.sort(Comparator.comparing(BussinessDoctorExcelVO::getDepartmentId, Comparator.nullsLast(Long::compareTo)));

        //隐秘月运营Excel数据
        dailyMonthDataList.forEach(ds -> {
            SecretRegularDailyMonthDataVO srmd = new SecretRegularDailyMonthDataVO();
            BeanUtils.copyProperties(ds, srmd);
            secretDailyMonthList.add(srmd);
        });

        return dailyMonthDataList;
    }

    /**
     * 药品日Sheet
     *
     * @param workbook
     * @param localDateStr 查库时间参数，天 2020-04-01
     * @param params       Excel 参数
     */
    private List<RegularSkuDayDataVO> drugDailySheet(String localDateStr) {
        return doctorOperationSalesMapper.getRegularSkuDayDataVO(localDateStr);
    }

    /**
     * 药品月Sheet
     *
     * @param workbook
     * @param month    查库时间参数，月 2020-04
     * @param params   Excel 参数
     * @throws Exception
     */
    private List<RegularSkuMonthDataVO> drugMonthSheet(String month) throws Exception {
        return doctorOperationSalesMapper.getRegularSkuMonthDataVO(month);
    }

    /**
     * 发送邮件
     *
     * @param workbook
     * @param localDate
     * @throws Exception
     */
    private void sendEmail(SXSSFWorkbook workbook, SXSSFWorkbook secretExcel, String localDate) throws Exception {
        //防止文件名64位编码后超长
        System.setProperty("mail.mime.splitlongparameters", "false");
        String basePath = "/" + fileBasePrefix + "/report/";
        StringBuilder content = new StringBuilder("数据见附件，请查收！说明如下：<br>");

        //完整Excel
        String dayDataPath = basePath + localDate + "完整版运营数据.xlsx";
        File dayDataFile = new File(dayDataPath);
        if (!dayDataFile.exists()) {
            dayDataFile.createNewFile();
        }
        workbook.createSheet("new sheet");
        OutputStream dayDataOutputStream = new FileOutputStream(dayDataFile);
        workbook.write(dayDataOutputStream);
        dayDataOutputStream.close();

        //隐秘Excel
        String secretDayDataPath = basePath + localDate + "运营数据.xlsx";
        File secretDayDataPathFile = new File(secretDayDataPath);
        if (!secretDayDataPathFile.exists()) {
            secretDayDataPathFile.createNewFile();
        }
        secretExcel.createSheet("new sheet");
        OutputStream secretdayDataOutputStream = new FileOutputStream(secretDayDataPathFile);
        secretExcel.write(secretdayDataOutputStream);
        secretdayDataOutputStream.close();

        content.append(localDate + "运营数据" + "<br>");
        String[] mailFile = new String[]{dayDataPath, secretDayDataPath};
        //发送邮件通知 
        String subject = localDate + "运营数据";
        MailUtils.sqSendMail(new String[]{EmailEnum.HU_SHENG_TE.getEmail(),EmailEnum.SUN_YU.getEmail()}, content.toString(), subject, mailFile);
        if (isProductProfile()) {
        	MailUtils.sqSendMail(TARGAETS, content.toString(), subject, mailFile);
        }

        log.info("执行每日统计运营邮件结束！！");
    }

    /**
     * 发送邮件
     *
     * @param workbook
     * @param localDate
     * @throws Exception
     */
    private void sendCollectEmail(SXSSFWorkbook workbook, String localDate, String title) throws Exception {
        //防止文件名64位编码后超长
        System.setProperty("mail.mime.splitlongparameters", "false");
        String basePath = "/" + fileBasePrefix + "/report/";
        StringBuilder content = new StringBuilder("数据见附件，请查收！说明如下：<br>");

        //完整Excel
        String dayDataPath = basePath + localDate + "汇总数据.xlsx";
        File dayDataFile = new File(dayDataPath);
        if (!dayDataFile.exists()) {
            dayDataFile.createNewFile();
        }
        workbook.createSheet("new sheet");
        OutputStream dayDataOutputStream = new FileOutputStream(dayDataFile);
        workbook.write(dayDataOutputStream);
        dayDataOutputStream.close();

        content.append(localDate + "，" + title + "汇总数据" + "<br>");
        String[] mailFile = new String[]{dayDataPath};
        //发送邮件通知 
        String subject = localDate + "，" + title + "汇总数据";
        
        MailUtils.sqSendMail(new String[] {EmailEnum.HU_SHENG_TE.getEmail(), EmailEnum.ZHANG_KUN_PENG.getEmail()}, 
        		content.toString(), subject, mailFile, null);
        if (isProductProfile()) {
        	MailUtils.sqSendMail(TARGAETS, content.toString(), subject, mailFile);
        }

        log.info("执行每日汇总数据邮件结束！！");
    }

    /**
     * 发送邮件
     *
     * @param localDate
     * @param title
     * @throws Exception
     */
    private void sendCollectEmail(String localDate, String title) throws Exception {
        //防止文件名64位编码后超长
        System.setProperty("mail.mime.splitlongparameters", "false");
        String basePath = "/" + fileBasePrefix + "/report/";
        StringBuilder content = new StringBuilder("数据见附件，请查收！说明如下：<br>");
        //完整Excel
        String dayDataPath = basePath + localDate + "汇总数据.xlsx";

        content.append(localDate + "，" + title + "<br>");
        String[] mailFile = new String[]{dayDataPath};
        //发送邮件通知
        String subject = localDate + "，" + title + "汇总数据";
        MailUtils.sqSendMail(new String[]{EmailEnum.HU_SHENG_TE.getEmail(), EmailEnum.SUN_YU.getEmail()}, content.toString(), subject, mailFile, null);
        if (isProductProfile()) {
        	MailUtils.sqSendMail(TARGAETS, content.toString(), subject, mailFile);
        }
        log.info("每日处方和销售汇总数据邮件结束！！");
    }

    /**
     * 处理日销售和月销售大区，代表和备案医生关联
     *
     * @param dataList           除大区，代表之外数据
     * @param bussinessDoctorMap 大区，代表数据
     * @param recordDoctorMap    备案医生数据
     */
    private void handleRegBusData(List<? extends BussinessDoctorExcelVO> dataList, Map<Long, BussinessDoctorExcelVO> bussinessDoctorMap, Map<Long, DoctorInfoExcelVO> recordDoctorMap) {
        if (!CollectionUtils.isEmpty(dataList)) {
            for (int i = 0; i < dataList.size(); i++) {
                BussinessDoctorExcelVO reg = dataList.get(i);
                Long doctorId = reg.getDoctorId();
                //医生姓名，省份，医院名称
                DoctorInfoExcelVO DoctorInfoExcelVO = recordDoctorMap.get(doctorId);
                if (DoctorInfoExcelVO != null) {
                    reg.setDoctorName(DoctorInfoExcelVO.getDoctorName());
                    reg.setCityName(DoctorInfoExcelVO.getCityName());
                    reg.setHospitalName(DoctorInfoExcelVO.getHospitalName());
                    //大区，代表
                    BussinessDoctorExcelVO BussinessDoctorExcelVO = bussinessDoctorMap.get(doctorId);
                    if (BussinessDoctorExcelVO != null) {
                        reg.setEgion(BussinessDoctorExcelVO.getEgion());
                        reg.setBusinessName(BussinessDoctorExcelVO.getBusinessName());
                        reg.setDepartmentId(BussinessDoctorExcelVO.getDepartmentId());
                    }
                } else {
                    dataList.remove(i);
                    i--;
                }
            }
            //根据大区升序排
            dataList.sort(Comparator.comparing(BussinessDoctorExcelVO::getDepartmentId, Comparator.nullsLast(Long::compareTo)));
        }
    }

    /**
     * 发送医生备案邮件
     *
     * @param workbook
     * @param localDate
     * @throws Exception
     */
    private void sendDoctorInfoEmail(SXSSFWorkbook workbook, String localDate, String title) throws Exception {
        //防止文件名64位编码后超长
        System.setProperty("mail.mime.splitlongparameters", "false");
        String basePath = "/" + fileBasePrefix + "/report/";
        StringBuilder content = new StringBuilder("数据见附件，请查收！说明如下：<br>");

        //完整Excel
        String dayDataPath = basePath + localDate + title + ".xlsx";
        File dayDataFile = new File(dayDataPath);
        if (!dayDataFile.exists()) {
            dayDataFile.createNewFile();
        }
        workbook.createSheet("new sheet");
        OutputStream dayDataOutputStream = new FileOutputStream(dayDataFile);
        workbook.write(dayDataOutputStream);
        dayDataOutputStream.close();

        content.append(localDate + "，" + title + "<br>");
        String[] mailFile = new String[]{dayDataPath};
        //发送邮件通知 
        String subject = localDate + "，" + title;
        MailUtils.sqSendMail(new String[]{EmailEnum.HU_SHENG_TE.getEmail(), EmailEnum.ZHANG_KUN_PENG.getEmail()}, content.toString(), subject, mailFile, null);
        if (isProductProfile()) {
        	MailUtils.sqSendMail(new String[] {
        			EmailEnum.JIANG_YI_RU.getEmail(),EmailEnum.XIE_LU.getEmail(),
        			EmailEnum.LU_LI_SHAN.getEmail(),EmailEnum.ZHAO_XI_WANG.getEmail(),EmailEnum.XIA_JIA_LE.getEmail()
        		}, 
        		content.toString(), subject, mailFile);
        }

        log.info("发送医生备案邮件结束！！");
    }
}