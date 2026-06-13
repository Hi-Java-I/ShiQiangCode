package com.naiterui.ehp.bs.cms.modules.template;

import cn.hutool.core.io.IoUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.modules.baseSales.vo.LeaderBaseSalesExcelVO;
import com.naiterui.ehp.bs.cms.modules.template.vo.LabelImportExcelVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.ArrayList;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/3/20 19:03
 */

@Slf4j
@Validated
@Api(tags = "导入模板相关")
@RestController
@RequestMapping(value = "/import")
public class ImportTemplateController {

    @Value("${template.label.url:https://filetest.drstrong.cn/zip/%E6%A8%A1%E5%BC%8F%E4%BA%8C%E6%A0%87%E7%AD%BE.xls}")
    private String labelTemplateUrl;

    @SysLog("导入模板下载")
    @GetMapping("/template")
    @ApiOperation("导入模板下载")
    public void getTemplate(HttpServletResponse response, HttpServletRequest req, @RequestParam("templateCode") String templateCode) {
        if ("label".equals(templateCode)) {
//            try {
//                response.setContentType("application/vnd.ms-excel");
//                response.setCharacterEncoding("utf-8");
//                //可以防止中文乱码
//                String fileName = URLEncoder.encode("导入模板", "UTF-8");
//                response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
//                InputStream inputStream = IoUtil.toStream(HttpUtil.downloadBytes(labelTemplateUrl));
//                EasyExcel.write(response.getOutputStream(), LabelImportExcelVO.class).withTemplate(inputStream).excelType(ExcelTypeEnum.XLS).sheet().doFill(new ArrayList<>());
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
            try {
                response.setContentType("application/vnd.ms-excel");
                response.setCharacterEncoding("utf-8");
                //可以防止中文乱码
                String fileName = URLEncoder.encode("导入模板", "UTF-8");
                response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
                ClassPathResource cpr = new ClassPathResource("excel/model-two-label.xlsx");
                EasyExcel.write(response.getOutputStream(), LeaderBaseSalesExcelVO.class).withTemplate(cpr.getInputStream()).excelType(ExcelTypeEnum.XLSX).sheet().doFill(new ArrayList<>());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

    }
}
