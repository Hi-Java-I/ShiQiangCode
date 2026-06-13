package com.naiterui.ehp.bs.cms.modules.report.service.impl;

import cn.afterturn.easypoi.excel.ExcelExportUtil;
import cn.afterturn.easypoi.excel.entity.ExportParams;
import cn.afterturn.easypoi.excel.entity.enmus.ExcelType;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bs.cms.common.utils.MailUtils;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.OrderMapper;
import com.naiterui.ehp.bs.cms.modules.report.service.IReportService;
import com.naiterui.ehp.bs.cms.modules.report.vo.DailyDayDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.DailyMonthDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.SkuDayDataVO;
import com.naiterui.ehp.bs.cms.modules.report.vo.SkuMonthDataVO;

import lombok.extern.slf4j.Slf4j;

/**
 * <pre>
 * 回回健康统计相关
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/4/21 下午7:11
 * @since 1.0.0
 */
@Slf4j
@Service
public class ReportServiceImpl implements IReportService {

    @Autowired
    private OrderMapper orderMapper;

    @Value("${file.base.prefix}")
    private String fileBasePrefix;

    @Override
    public void exportDailyDayData() throws IOException {

        // 防止文件名64位编码后超长
        System.setProperty("mail.mime.splitlongparameters", "false");
        String basePath = "/" + fileBasePrefix + "/report/";
        StringBuilder content = new StringBuilder("数据见附件，请查收！说明如下：<br>");

        /**================日常数据(日)================*/
        LocalDate localDate = LocalDate.now();
        boolean isMonthFirstDay = localDate.getDayOfMonth() == 1;
        // 当前日期往前推两天
        localDate = localDate.minusDays(2);
        log.info("执行日报表数据统计，统计日期 {}", localDate);
        List<DailyDayDataVO> dayData = orderMapper.getDailyDayDataVO(localDate.toString());
        ExportParams params = new ExportParams();
        params.setType(ExcelType.XSSF);
        String dayDataPath = this.exportDailyDayData(dayData, params, basePath, localDate, content);

        /**================药品数据(日)================*/
        List<SkuDayDataVO> skuDayData = orderMapper.getSkuDayDataVO(localDate.toString());
        String skuDayDataPath = this.exportSkuDayData(skuDayData, params, basePath, localDate, content);


        String[] mailFile = new String[]{ dayDataPath, skuDayDataPath };

        // 每月1号统计上个月数据
        if (isMonthFirstDay) {
            /**================日常数据(月)================*/
            YearMonth yearMonth = YearMonth.now();
            // 获取上个月
            yearMonth = yearMonth.minusMonths(1);
            log.info("执行月报表数据统计，统计月份 {}", yearMonth);
            List<DailyMonthDataVO> monthData = orderMapper.getDailyMonthDataVO(yearMonth.toString());
            String monthDataPath = this.exportDailyMonthData(monthData, params, basePath, yearMonth, content);

            /**================药品数据(月)================*/
            List<SkuMonthDataVO> skuMonthData = orderMapper.getSkuMonthDataVO(yearMonth.toString());
            String skuMonthDataPath = this.exportSkuMonthData(skuMonthData, params, basePath, yearMonth, content);

            mailFile = new String[]{ dayDataPath, skuDayDataPath, monthDataPath, skuMonthDataPath };
        }

        //发送邮件通知
        String[] targets = new String[]{ "fangguanhong@netrain.com", "gaoliangliang@netrain.com" };
        String subject = localDate + "日常/药品 数据";
        MailUtils.sendMail(targets, content.toString(), subject, mailFile);
        log.info("执行日报表数据统计结束！！");
    }

    /**
     * 导出 日常数据(日)
     * @param dayData
     * @param params
     * @param basePath
     * @param localDate
     * @return
     * @throws IOException
     */
    private String exportDailyDayData(List<DailyDayDataVO> dayData, ExportParams params, String basePath, LocalDate localDate, StringBuilder content) throws IOException {
        Workbook dayDataWorkbook = ExcelExportUtil.exportExcel(params, DailyDayDataVO.class, dayData);
        String dayDataFileName = "日常数据(日)" + localDate + ".xlsx";
        String dayDataPath = basePath + dayDataFileName;
        File dayDataFile = new File(dayDataPath);
        if (!dayDataFile.exists()) {
            dayDataFile.createNewFile();
        }
        // 新创建的xls需要新创建新的工作簿，offine默认创建的时候会默认生成三个sheet，否则打开文件提示文件损坏
        Sheet sheet1 = dayDataWorkbook.createSheet("new sheet");
        OutputStream dayDataOutputStream = new FileOutputStream(dayDataFile);
        dayDataWorkbook.write(dayDataOutputStream);
        dayDataOutputStream.close();
        content.append("日常数据(日)" + localDate + ".xlsx 统计日期：" + localDate + "<br>");
        return dayDataPath;
    }

    /**
     * 导出 日常数据(月)
     * @param monthData
     * @param params
     * @param basePath
     * @param yearMonth
     * @return
     * @throws IOException
     */
    private String exportDailyMonthData(List<DailyMonthDataVO> monthData, ExportParams params, String basePath, YearMonth yearMonth, StringBuilder content) throws IOException {
        Workbook monthDataWorkbook = ExcelExportUtil.exportExcel(params, DailyMonthDataVO.class, monthData);
        String monthDataFileName = "日常数据(月)" + yearMonth + ".xlsx";
        String monthDataPath = basePath + monthDataFileName;
        File monthDataFile = new File(monthDataPath);
        if (!monthDataFile.exists()) {
            monthDataFile.createNewFile();
        }
        Sheet sheet2 = monthDataWorkbook.createSheet("new sheet");
        OutputStream monthDataOutputStream = new FileOutputStream(monthDataFile);
        monthDataWorkbook.write(monthDataOutputStream);
        monthDataOutputStream.close();
        content.append("日常数据(月)" + yearMonth + ".xlsx 统计月份：" + yearMonth + "<br>");
        return monthDataPath;
    }

    /**
     * 导出 药品数据(日)
     * @param skuDayData
     * @param params
     * @param basePath
     * @param localDate
     * @return
     * @throws IOException
     */
    private String exportSkuDayData(List<SkuDayDataVO> skuDayData, ExportParams params, String basePath, LocalDate localDate, StringBuilder content) throws IOException {
        skuDayData.removeIf(s -> null == s.getAmount() && null == s.getBuyRecomNum() && null == s.getRecomNum() && null == s.getSales());
        Workbook dayDataWorkbook = ExcelExportUtil.exportExcel(params, SkuDayDataVO.class, skuDayData);
        String dayDataFileName = "药品数据(日)" + localDate + ".xlsx";
        String dayDataPath = basePath + dayDataFileName;
        File dayDataFile = new File(dayDataPath);
        if (!dayDataFile.exists()) {
            dayDataFile.createNewFile();
        }
        // 新创建的xls需要新创建新的工作簿，offine默认创建的时候会默认生成三个sheet，否则打开文件提示文件损坏
        Sheet sheet1 = dayDataWorkbook.createSheet("new sheet");
        OutputStream dayDataOutputStream = new FileOutputStream(dayDataFile);
        dayDataWorkbook.write(dayDataOutputStream);
        dayDataOutputStream.close();
        content.append("药品数据(日)" + localDate + ".xlsx 统计日期：" + localDate + "<br>");
        return dayDataPath;
    }

    /**
     * 导出 药品数据(月)
     * @param skuMonthData
     * @param params
     * @param basePath
     * @param yearMonth
     * @return
     * @throws IOException
     */
    private String exportSkuMonthData(List<SkuMonthDataVO> skuMonthData, ExportParams params, String basePath, YearMonth yearMonth, StringBuilder content) throws IOException {
        skuMonthData.removeIf(s -> null == s.getAmount() && null == s.getBuyRecomNum() && null == s.getRecomNum() && null == s.getSales());
        Workbook monthDataWorkbook = ExcelExportUtil.exportExcel(params, SkuMonthDataVO.class, skuMonthData);
        String monthDataFileName = "药品数据(月)" + yearMonth + ".xlsx";
        String monthDataPath = basePath + monthDataFileName;
        File monthDataFile = new File(monthDataPath);
        if (!monthDataFile.exists()) {
            monthDataFile.createNewFile();
        }
        Sheet sheet2 = monthDataWorkbook.createSheet("new sheet");
        OutputStream monthDataOutputStream = new FileOutputStream(monthDataFile);
        monthDataWorkbook.write(monthDataOutputStream);
        monthDataOutputStream.close();
        content.append("药品数据(月)" + yearMonth + ".xlsx 统计月份：" + yearMonth + "<br>");
        return monthDataPath;
    }
}
