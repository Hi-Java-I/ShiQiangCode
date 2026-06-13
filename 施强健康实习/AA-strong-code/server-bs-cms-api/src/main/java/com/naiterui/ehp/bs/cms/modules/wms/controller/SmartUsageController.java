package com.naiterui.ehp.bs.cms.modules.wms.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.excel.EasyExcel;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.wms.service.ISmartUsageService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageExcelVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageLiteParamVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageLiteVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuUsageVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.UsageUnitVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.UsageVO;

import lombok.extern.slf4j.Slf4j;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * @author guoyongxiang
 * @date 2020/6/23 10:47
 * @since 1.0.0
 */
@Slf4j
@Api(tags = "智能推荐：用法用量相关接口")
@RequestMapping("wms/smart/usage")
@RestController
public class SmartUsageController {

    @Autowired
    private ISmartUsageService smartUsageService;

    @SysLog("用法用量药品列表")
    @GetMapping("/list")
    @ApiOperation(value = "药品列表")
    @PreAuthorize("hasPermission(authenticated,'wms:smart-usage:medicine:list')")
    public ResponseEntity<PageVO<SkuUsageLiteVO>> list(PageParamsVO pageParamsVO, SkuUsageLiteParamVO skuUsageLiteParamVO) {
        PageVO<SkuUsageLiteVO> pageVO = smartUsageService.getList(pageParamsVO, skuUsageLiteParamVO);
        return ResponseEntity.ok(pageVO);
    }

    @SysLog("用法用量药品详情")
    @GetMapping("/{skuId}")
    @ApiOperation(value = "药品详情")
    @PreAuthorize("hasPermission(authenticated,'wms:smart-usage:medicine:list')")
    public ResponseEntity<SkuUsageVO> detail(@PathVariable Long skuId) {
        return ResponseEntity.ok(this.smartUsageService.getDetail(skuId));
    }

    @SysLog("用法用量设置")
    @PostMapping("/{skuId}")
    @ApiOperation(value = "用法用量设置")
    @PreAuthorize("hasPermission(authenticated,'wms:smart-usage:medicine:save')")
    public ResponseEntity<Void> save(@PathVariable Long skuId, @RequestBody UsageVO usageVO) throws BusinessException {
        this.smartUsageService.save(skuId, usageVO);
        return ResponseEntity.ok();
    }

    @SysLog("用法用量批量设置")
    @PostMapping("/upload")
    @ApiOperation(value = "用法用量批量设置")
    @PreAuthorize("hasPermission(authenticated,'wms:smart-usage:medicine:save')")
    public ResponseEntity<Void> upload(@NotNull(message = "上传文件不能为null") MultipartFile file) throws IOException, BusinessException {
        this.smartUsageService.upload(file);
        return ResponseEntity.ok();
    }

    @SysLog("用法用量模板下载")
    @GetMapping("/template")
    @ApiOperation(value = "用法用量模板下载")
    @PreAuthorize("hasPermission(authenticated,'wms:smart-usage:medicine:list')")
    public void template(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("设置用法用量模板", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        List<SkuUsageExcelVO> list = this.smartUsageService.getList4Excel();
        log.info("模板下载 {}", list);
        ClassPathResource cpr = new ClassPathResource("excel/usage-template.xlsx");
        EasyExcel.write(response.getOutputStream(), SkuUsageExcelVO.class).withTemplate(cpr.getInputStream()).sheet().doFill(list);
        log.info("模板下载完成");
    }


    @GetMapping("/units")
    @ApiOperation(value = "用法用量单位列表")
    @PreAuthorize("hasPermission(authenticated,'wms:smart-usage:medicine:list')")
    public ResponseEntity<UsageUnitVO> units() {
        List<String> dosageCycleUnits = Lists.newArrayList("日", "周", "月", "小时", "隔日",
                //增设枚举值
                "晚", "需要时");
        List<String> eachDoseUnits = Lists.newArrayList("粒", "片", "支", "包", "块", "枚", "丸", "袋", "滴", "喷", "瓶", "揿", "贴", "毫升", "克", "毫克", "微克",
                //增设枚举值
                "杯", "泡", "升", "汤匙", "套", "吸", "张", "勺");
        List<String> usageTimes = Lists.newArrayList("饭前", "饭后", "空腹", "餐中", "睡前", "需要时", "早晚",
                //增设枚举值
                "晚上");
        List<String> usageMethods = Lists.newArrayList("口服", "外用", "咀嚼", "含服", "泡服", "皮下注射", "肌肉注射", "皮内注射", "静脉注射", "静脉滴注", "肌内注射", "肛门塞入",
                "阴道塞入", "喷雾吸入");

        return ResponseEntity.ok(UsageUnitVO.builder()
                                            .dosageCycleUnits(dosageCycleUnits)
                                            .eachDoseUnits(eachDoseUnits)
                                            .usageMethods(usageMethods)
                                            .usageTimes(usageTimes)
                                            .build());
    }
}
