package com.naiterui.ehp.bs.cms.modules.excel.service.impl.strategy;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.CombinationPrescriptionTypeEnum;
import com.drstrong.health.common.enums.PrescriptionEfficientStatusEnum;
import com.drstrong.health.common.enums.PrescriptionSourceTypeEnum;
import com.drstrong.health.common.enums.PrescriptionUseStateEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.combination.QueryCombinationPrescriptionRequest;
import com.drstrong.health.common.vo.combination.CombinationMedicationVO;
import com.drstrong.health.common.vo.combination.CombinationPrescriptionInfoVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bs.cms.common.enums.AgencyEnum;
import com.naiterui.ehp.bs.cms.modules.combination.service.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.cms.modules.excel.dto.ExportInfoDTO;
import com.naiterui.ehp.bs.cms.modules.excel.enums.ExcelBusinessEnum;
import com.naiterui.ehp.bs.cms.modules.excel.service.ExportStrategy;
import com.naiterui.ehp.bs.cms.modules.file.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2025/1/10 10:47
 * @ClassName: CombinationPrescriptionStrategy
 * @Description : 处方管理-推荐方库导出策略
 */
@Service
@Slf4j
public class CombinationPrescriptionStrategy implements ExportStrategy {

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private FileService fileService;

    @Value("${cms.export.max.limit:100000}")
    private Integer maxQueryLimit;

    @Value("${cms.export.one.limit:10000}")
    private Integer oneQueryLimit;

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    public ExportInfoDTO executeQueryAndConvert(Object request) {
        log.info("CombinationPrescriptionStrategy executeQueryAndConvert 入参:{}", JSONObject.toJSONString(request));
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("query");
        String businessName = ExcelBusinessEnum.PRESCRIPTION_COMBINATION_DETAIL.getBusinessName();
        Date date = DateUtil.date();
        businessName = businessName + "导出" + (DateUtil.month(date) + 1) + "月" + DateUtil.dayOfMonth(date) + "日";
        QueryCombinationPrescriptionRequest requestResult = JSON.parseObject((String) request, QueryCombinationPrescriptionRequest.class);
        requestResult.setPageSize(oneQueryLimit);
        PageResult<CombinationPrescriptionInfoVO> listResultVO = combinationPrescriptionService.queryCombinationPage(requestResult);
        ExportInfoDTO fail = verifyExportInfoDTO(listResultVO);
        if (fail != null) {
            return fail;
        }
        log.info("CombinationPrescriptionStrategy executeQueryAndConvert 查询总量:{}", listResultVO.getTotalCount());
        int totalPage = listResultVO.getTotalPage();
        List<CombinationPrescriptionInfoVO> allList = listResultVO.getList();
        for (int i = 2; i <= totalPage; i++) {
            requestResult.setPageNo(i);
            listResultVO = combinationPrescriptionService.queryCombinationPage(requestResult);
            fail = verifyExportInfoDTO(listResultVO);
            if (fail != null) {
                return fail;
            }
            allList.addAll(listResultVO.getList());
        }
        // 动态导出逻辑
        List<List<String>> headerRow1 = getHeaderRow1(allList);
        List<List<String>> content = getContent(allList);
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            EasyExcel.write(outputStream)
                    .head(headerRow1)
                    .sheet(businessName)
                    .doWrite(content);
            ByteArrayInputStream inputStream = new ByteArrayInputStream(outputStream.toByteArray());
            //上传excel
            ExportInfoDTO exportInfoDTO = fileService.uploadExcel(inputStream, businessName);
            stopWatch.stop();
            log.info("CombinationPrescriptionStrategy executeQueryAndConvert 整体耗时:{}",stopWatch.getLastTaskTimeMillis());
            if (exportInfoDTO.getCode() != 0) {
                return ExportInfoDTO.fail(exportInfoDTO.getErrorMsg());
            }
            return ExportInfoDTO.success(exportInfoDTO.getUrl());
        } catch (IOException e) {
            log.error("uploadExcel failed,caused by:", e);
            return ExportInfoDTO.fail("文件转化错误");
        }
    }

    private ExportInfoDTO verifyExportInfoDTO(PageResult<CombinationPrescriptionInfoVO> listResultVO) {
        if (Objects.isNull(listResultVO)){
            return ExportInfoDTO.fail("导出失败，查询列表接口异常");
        }
        if (CollectionUtil.isEmpty(listResultVO.getList())){
            return ExportInfoDTO.fail("导出失败，导出过程中查询列表为空");
        }
        if (listResultVO.getTotalCount() > maxQueryLimit) {
            return ExportInfoDTO.fail("导出数据量大于" + maxQueryLimit + "条，不可导出");
        }
        return null;
    }

    /**
     * 返回表头
     */
    public List<List<String>> getHeaderRow1(List<CombinationPrescriptionInfoVO> allList) {
        List<List<String>> headerRow1 = new ArrayList<>();
        headerRow1.add(Collections.singletonList("ID"));
        headerRow1.add(Collections.singletonList("排序值"));
        headerRow1.add(Collections.singletonList("西医诊断"));
        headerRow1.add(Collections.singletonList("中医证型"));
        headerRow1.add(Collections.singletonList("推荐方名称"));
        headerRow1.add(Collections.singletonList("协定方来源"));
        headerRow1.add(Collections.singletonList("推荐方类型"));
        headerRow1.add(Collections.singletonList("产品名称"));
        headerRow1.add(Collections.singletonList("是否包含协定方"));
        headerRow1.add(Collections.singletonList("单疗程天数"));
        headerRow1.add(Collections.singletonList("推荐疗程数"));
        // 计算最大药品数量
        int medicationCount = allList.stream()
                .filter(Objects::nonNull) // 过滤非空对象
                .mapToInt(vo -> vo.getCombinationMedicationList() == null ? 0 : vo.getCombinationMedicationList().size())
                .max()
                .orElse(0);
        for (int i = 0; i < medicationCount; i++) {
            headerRow1.add(Collections.singletonList("产品" + (i + 1) + "（sku编码）"));
            headerRow1.add(Collections.singletonList("产品" + (i + 1) + "（产品名称）"));
            headerRow1.add(Collections.singletonList("产品" + (i + 1) + "数量"));
        }
        headerRow1.add(Collections.singletonList("互联网医院"));
        headerRow1.add(Collections.singletonList("有效状态"));
        headerRow1.add(Collections.singletonList("使用状态"));
        headerRow1.add(Collections.singletonList("创建时间"));
        return headerRow1;
    }

    /**
     * 返回表记录数据
     */
    public List<List<String>> getContent(List<CombinationPrescriptionInfoVO> allList) {
        int medicationCount = allList.stream()
                .filter(Objects::nonNull) // 过滤非空对象
                .mapToInt(vo -> vo.getCombinationMedicationList() == null ? 0 : vo.getCombinationMedicationList().size())
                .max()
                .orElse(0);
        List<List<String>> content = new ArrayList<>();
        for (CombinationPrescriptionInfoVO combinationPrescriptionInfoVO : allList) {
            List<String> row = new ArrayList<>();
            row.add(String.valueOf(combinationPrescriptionInfoVO.getId()));
            row.add(String.valueOf(combinationPrescriptionInfoVO.getSort()));
            List<DiagnosisVO> diagnosisList = combinationPrescriptionInfoVO.getDiagnosisList();
            // 西医诊断
            String diagnosisStr = diagnosisList.stream().filter(d -> Objects.equals(d.getDiagnosisType(), DiagnosisVO.DIAGNOSIS)).map(DiagnosisVO::getName).filter(Objects::nonNull).collect(Collectors.joining(","));
            row.add(diagnosisStr);
            // 中医证型
            String chineseDiagnosisStr = diagnosisList.stream().filter(d -> Objects.equals(d.getDiagnosisType(), DiagnosisVO.CHINESE_DIAGNOSIS)).map(DiagnosisVO::getName).filter(Objects::nonNull).collect(Collectors.joining(","));
            row.add(chineseDiagnosisStr);
            row.add(combinationPrescriptionInfoVO.getCombinationPrescriptionName());
            row.add(PrescriptionSourceTypeEnum.getNameByCode(combinationPrescriptionInfoVO.getSourceType()).equals("未知") ? "" : PrescriptionSourceTypeEnum.getNameByCode(combinationPrescriptionInfoVO.getSourceType()));
            row.add(CombinationPrescriptionTypeEnum.getDescriptionByCode(combinationPrescriptionInfoVO.getCombinationType()));
            // 产品名称
            List<CombinationMedicationVO> combinationMedicationList = combinationPrescriptionInfoVO.getCombinationMedicationList();
            String medicationAllStr = combinationMedicationList.stream().map(CombinationMedicationVO::getMedicationName).filter(Objects::nonNull).collect(Collectors.joining(","));
            row.add(medicationAllStr);
            row.add(combinationPrescriptionInfoVO.getContainsPrescription() ? "是" : "否");
            row.add(combinationPrescriptionInfoVO.getSingleTreatmentDays().toString());
            if (Objects.nonNull(combinationPrescriptionInfoVO.getRecommendedMaxTreatments()) && ObjectUtil.notEqual(combinationPrescriptionInfoVO.getRecommendedMaxTreatments(), 0)) {
                // 有最大的
                row.add((combinationPrescriptionInfoVO.getRecommendedMinTreatments() + "~" + combinationPrescriptionInfoVO.getRecommendedMaxTreatments()));
            } else if (ObjectUtil.notEqual(combinationPrescriptionInfoVO.getRecommendedMinTreatments(), 0)) {
                row.add(String.valueOf(combinationPrescriptionInfoVO.getRecommendedMinTreatments()));
            } else {
                // 最大的没有，最小的等于0，也是没有
                row.add("");
            }
            // 产品明细
            int medicationCurrent = 0;
            for (CombinationMedicationVO combinationMedicationVO : combinationMedicationList) {
                row.add(combinationMedicationVO.getMedicationCode());
                row.add(combinationMedicationVO.getMedicationName());
                row.add(combinationMedicationVO.getMedicationNum().toString());
                medicationCurrent++;
            }
            if (medicationCurrent < medicationCount) { // 2 < 5
                for (int i = 0; i < (medicationCount - medicationCurrent); i++) {
                    row.add("");
                    row.add("");
                    row.add("");
                }
            }
            // 互联网医院
            row.add(AgencyEnum.getContentByCode(combinationPrescriptionInfoVO.getAgencyId()));
            if (combinationPrescriptionInfoVO.getEfficientStatus().equals(PrescriptionEfficientStatusEnum.INVALID.getValue())) {
                row.add("失效");
            } else {
                row.add(PrescriptionEfficientStatusEnum.getDescByValue(combinationPrescriptionInfoVO.getEfficientStatus()));
            }
            row.add(PrescriptionUseStateEnum.getByCode(PrescriptionUseStateEnum.getCodeByAutoCode(combinationPrescriptionInfoVO.getUseState())).getDescription());
            row.add(sdf.format(combinationPrescriptionInfoVO.getCreateAt()));
            content.add(row);
        }
        return content;
    }
}
