package com.naiterui.ehp.bs.cms.modules.prescription.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.prescription.DeleteUnionUseDrugReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.request.prescription.UnionUseDrugReq;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.constants.OperationPrescriptionTypeEnum;
import com.naiterui.ehp.bs.cms.common.enums.AgencyEnum;
import com.naiterui.ehp.bs.cms.common.enums.OperateTypeEnum;
import com.naiterui.ehp.bs.cms.modules.bigData.entity.AdsHuihuiRecomEffectDayStatExtra;
import com.naiterui.ehp.bs.cms.modules.bigData.service.BigDataService;
import com.naiterui.ehp.bs.cms.modules.combination.feign.plus.RecommendFeignPlus;
import com.naiterui.ehp.bs.cms.modules.prescription.feign.IPrescriptionFeignClient;
import com.naiterui.ehp.bs.cms.modules.prescription.feign.plus.PrescriptionFeignPlus;
import com.naiterui.ehp.bs.cms.modules.prescription.service.IPrescriptionService;
import com.naiterui.ehp.bs.cms.modules.recommend.request.UpdateEffectiveRateRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionOperationLogService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomService;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import com.naiterui.ehp.bs.cms.modules.user.vo.DoctorInfoVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.SkuInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


/**
 * @author zhangzhenwu
 */
@Service
@Slf4j
public class PrescriptionServiceImpl implements IPrescriptionService {

    private final Long SAFE_SLEEP = 1000L;

    @Resource
    private IPrescriptionFeignClient prescriptionFeignClient;

    @Resource
    private IPrescriptionOperationLogService prescriptionOperationLogService;

    @Resource
    private BigDataService bigDataService;

    @Resource
    private IPrescriptionRecomService prescriptionRecomService;

    @Autowired
    private IDoctorService doctorService;

    @Resource
    private PrescriptionFeignPlus prescriptionFeignPlus;

    @Resource
    private RecommendFeignPlus recommendFeignPlus;

    @Override
    public void protocolPrescriptionExport(QueryPrescriptionRequest request, HttpServletResponse response) throws IOException {
        // 联合用药动态表单修改
        List<List<String>> content = new ArrayList<>();
        List<List<String>> headerRow1 = new ArrayList<>();
        //全部数据
        request.setPageSize(-1);
        request.setPrescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
        request.setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        PageResult<PrescriptionVO> result = prescriptionFeignClient.queryPage(request);
        headerRow1.add(Collections.singletonList("协定方编码"));
        headerRow1.add(Collections.singletonList("方号"));
        headerRow1.add(Collections.singletonList("来源"));
        headerRow1.add(Collections.singletonList("关联医生"));
        headerRow1.add(Collections.singletonList("诊断"));
        headerRow1.add(Collections.singletonList("协定方名称"));
        // 找出联合用药数量最多的
        /*int unionDrugCount;
        if (Objects.nonNull(result) && CollectionUtil.isNotEmpty(result.getList())) {
            unionDrugCount = result.getList().stream().map(PrescriptionVO::getRelationUnionDrugCount).max(Comparator.naturalOrder()).orElse(0);
        } else {
            unionDrugCount = 0;
        }
        for (int i = 0; i < unionDrugCount; i++) {
            headerRow1.add(Collections.singletonList("联合用药" + (i + 1)));
            headerRow1.add(Collections.singletonList("联合用药" + (i + 1) + "详情"));
        }*/
        headerRow1.add(Collections.singletonList("总味数"));
        headerRow1.add(Collections.singletonList("总克数"));
        headerRow1.add(Collections.singletonList("用药周期"));
        headerRow1.add(Collections.singletonList("用法用量"));
        headerRow1.add(Collections.singletonList("互联网医院"));
        headerRow1.add(Collections.singletonList("有效状态"));
        headerRow1.add(Collections.singletonList("使用状态"));
        headerRow1.add(Collections.singletonList("绑定BD"));
        headerRow1.add(Collections.singletonList("所属部门"));
        headerRow1.add(Collections.singletonList("所属大区"));
        headerRow1.add(Collections.singletonList("累计开具次数"));
        headerRow1.add(Collections.singletonList("协定方有效率"));
        headerRow1.add(Collections.singletonList("协定方治愈率"));
        headerRow1.add(Collections.singletonList("中宝成品编码"));

        if (CollUtil.isNotEmpty(result.getList())) {
            List<PrescriptionVO> prescriptionVOS = result.getList();
            String usageFormatStr = "%s;%s,每次%s%s;%s。";
            List<String> list = prescriptionVOS.stream().map(PrescriptionVO::getPrescriptionSn).collect(Collectors.toList());
            Map<String, List<UnionUseDrugVO>> map = prescriptionFeignPlus.unionUseDrugMap(list);
            if (CollUtil.isNotEmpty(prescriptionVOS)) {
                content = prescriptionVOS.stream()
                        .parallel()
                        .map(p -> {
                            List<String> row = new ArrayList<>();
                            row.add(p.getPrescriptionSn());
                            row.add(p.getPrescriptionNumber());
                            row.add(String.valueOf(p.getSourceType()));
                            row.add(p.getDoctorName());
                            List<String> diagnosisNameList = p.getPrescriptionDiagnosisList().stream().map(PrescriptionDiagnosisVO::getDiagnosisName).collect(Collectors.toList());
                            row.add(StrUtil.join(",", diagnosisNameList));
                            row.add(p.getPrescriptionName());
                            // 联合用药
                            /*List<UnionUseDrugVO> unionUseDrugVOList = map.get(p.getPrescriptionSn());
                            if (CollectionUtil.isNotEmpty(unionUseDrugVOList)) {
                                if (unionUseDrugVOList.size() == unionDrugCount) {
                                    for (UnionUseDrugVO unionUseDrugVO : unionUseDrugVOList) {
                                        row.add(unionUseDrugVO.getUnionUseDrugName());
                                        String skuDetails = unionUseDrugVO.getSkuInfoVOList().stream()
                                                .map(skuInfoVO -> String.format("%s * %d", skuInfoVO.getSkuName(), skuInfoVO.getQuantity()))
                                                .collect(Collectors.joining(","));
                                        row.add(skuDetails);
                                    }
                                } else {
                                    for (UnionUseDrugVO unionUseDrugVO : unionUseDrugVOList) {
                                        row.add(unionUseDrugVO.getUnionUseDrugName());
                                        String skuDetails = unionUseDrugVO.getSkuInfoVOList().stream()
                                                .map(skuInfoVO -> String.format("%s * %d", skuInfoVO.getSkuName(), skuInfoVO.getQuantity()))
                                                .collect(Collectors.joining(","));
                                        row.add(skuDetails);
                                    }
                                    for (int i = 0; i < unionDrugCount - unionUseDrugVOList.size(); i++) {
                                        row.add("");
                                        row.add("");
                                    }
                                }
                            } else {
                                for (int i = 0; i < unionDrugCount; i++) {
                                    row.add("");
                                    row.add("");
                                }
                            }*/
                            List<PrescriptionSkuVO> prescriptionSkuList = p.getPrescriptionSkuList();
                            if(CollUtil.isNotEmpty(prescriptionSkuList)) {
                                row.add(String.valueOf(prescriptionSkuList.size()));
                                BigDecimal totalCount = prescriptionSkuList.stream().filter(s -> StrUtil.isNotBlank(s.getSkuCode())).map(PrescriptionSkuVO::getSkuNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                                row.add(String.valueOf(totalCount));
                            } else {
                                row.add(String.valueOf(0));
                                row.add(String.valueOf(0));
                            }
                            row.add(String.format("%s%s", p.getUsageDosage().getCycle(), p.getUsageDosage().getCycleUnit()));
                            UsageDosageVO usageDosage = p.getUsageDosage();
                            String usageFormat = String.format(usageFormatStr, usageDosage.getUsageMethod(),
                                    usageDosage.getMedicationFrequency(), usageDosage.getUseQuantity(),
                                    usageDosage.getUseQuantityUnit(), usageDosage.getUsageTime());
                            row.add(usageFormat);
                            row.add(String.valueOf(p.getAgencyId()));
                            row.add(String.valueOf(p.getEfficientStatus()));
                            row.add(String.valueOf(p.getUseState()));
                            row.add(p.getBdName());
                            row.add(p.getDptName());
                            row.add(p.getMajorAreaName());
                            row.add(String.valueOf(p.getFrequency()));
                            row.add("");
                            row.add("");
                            row.add(p.getZbProductCode());
                            return row;
                        }).collect(Collectors.toList());
            }
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        try {
            String fileName = URLEncoder.encode("协定方导出明细", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream())
                    .head(headerRow1)
                    .sheet("协定方导出明细")
                    .doWrite(content);
        } catch (IOException e) {
            log.error("协定方导出明细数据excel导出异常", e);
        }
    }

    @Override
    public void saveOrUpdateProtocolPrescription(ProtocolPrescriptionDTO dto) throws BusinessException, com.naiterui.ehp.bs.cms.common.exception.BusinessException {
        dto.setOperatorUcId(UserUtil.getUserId());
        dto.setOperatorUcName(UserUtils.getUser().getUsername());
        // 校验自荐医生
        prescriptionRecomService.checkSelfRecommendDoctor(dto.getSelfRecommendDoctorInfoIds());
        prescriptionFeignClient.saveOrUpdateProtocolPrescription(dto);
    }

    @Override
    public void updateEffectiveRate(String prescriptionSn, Boolean insertFlag) {
        PrescriptionVO prescriptionVO = prescriptionFeignClient.queryPrescriptionDetailInfo(prescriptionSn, Boolean.TRUE);
        //协定方自定义有效率维护，和推荐处方维护在一起
        UpdateEffectiveRateRequest request = new UpdateEffectiveRateRequest()
                .setPresRecomId(prescriptionVO.getId())
                .setPrescriptionSn(prescriptionSn)
                .setCustomEfficiency(prescriptionVO.getCustomEfficiency())
                .setEffectiveValueSwitch(prescriptionVO.getEffectiveValueSwitch())
                .setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                .setEffectiveDoctorShowSwitch(prescriptionVO.getEffectiveDoctorShowSwitch());
        bigDataService.updateEffectiveRate(request);
    }

    @Override
    public PrescriptionVO queryPrescriptionDetailInfo(String prescriptionSn, Boolean querySnapshotFlag) {
        PrescriptionVO prescriptionVO = prescriptionFeignClient.queryPrescriptionDetailInfo(prescriptionSn, querySnapshotFlag);

        // 处理查询医生自荐信息详情
        try {
            log.info("开始处理查询医生自荐信息，selfRecommendDoctorInfoId={}", prescriptionVO.getSelfRecommendDoctorInfo());
            if (StrUtil.isNotEmpty(prescriptionVO.getSelfRecommendDoctorInfo())) {
                List<Long> ucDoctorIds = JSONUtil.toList(prescriptionVO.getSelfRecommendDoctorInfo(), Long.class);
                if (CollectionUtil.isNotEmpty(ucDoctorIds)) {
                    List<DoctorInfoVO> doctorInfoVOS = doctorService.queryDoctorInfoByUcIds(ucDoctorIds);
                    List<com.drstrong.health.common.vo.prescription.DoctorInfoVO> infoVOS = BeanMapper.mapList(doctorInfoVOS, DoctorInfoVO.class, com.drstrong.health.common.vo.prescription.DoctorInfoVO.class);
                    prescriptionVO.setSelfRecommendDoctorInfos(infoVOS);
                }
            }
        } catch (Exception e) {
            log.error("处理查询医生自荐信息失败");
        }

        try {
            DynamicDataSourceContextHolder.push(DsName.ANALYSE);
            // 有效率判定  @Since 2023-9-18
            handleDetailEffectiveRate(prescriptionSn, prescriptionVO);
        } finally {
            DynamicDataSourceContextHolder.clear();
        }
        return prescriptionVO;
    }

    @Override
    public UnionDrugOperationResultVO saveOrUpdateUnionUseDrug(UnionUseDrugReq req) throws BusinessException {
        log.info("更新协定方联合用药,param:{}", JSONUtil.toJsonStr(req));
        req.setOperatorId(UserUtils.getUser().getId());
        if (StrUtil.isNotEmpty(req.getPrescriptionSn())) {
            prescriptionOperationLogService.addOperationLogAsync(req.getPrescriptionSn(), OperationPrescriptionTypeEnum.PRESCRIPTION.getCode(), UserUtils.getUser().getUsername(), SAFE_SLEEP, OperateTypeEnum.UPDATE.getCode());
        } else {
            List<String> prescriptionSns = req.getPrescriptionSns();
            if (CollUtil.isNotEmpty(prescriptionSns)) {
                for (String prescriptionSn : prescriptionSns) {
                    prescriptionOperationLogService.addOperationLogAsync(prescriptionSn, OperationPrescriptionTypeEnum.PRESCRIPTION.getCode(), UserUtils.getUser().getUsername(), SAFE_SLEEP, OperateTypeEnum.UPDATE.getCode());
                }
            }
        }
        return prescriptionFeignClient.saveOrUpdateUnionUseDrug(req);
    }

    @Override
    public List<PrescriptionUnionDrugVO> unionUseDrugDetail(Long unionUseDrugId) {
        return prescriptionFeignClient.unionUseDrugDetailV2(unionUseDrugId).getData();
    }

    @Override
    public void batchDelUnionUseDrug(List<String> prescriptionSns) {
        prescriptionFeignClient.batchDelUnionUseDrug(prescriptionSns);
    }

    private void handleDetailEffectiveRate(String prescriptionSn, PrescriptionVO vo) {
        // 查询协定方自定义有效率，本期只有自定义
        AdsHuihuiRecomEffectDayStatExtra statExtra = bigDataService.getRecomEffectDayStatExtraByPrescriptionSnAndType(prescriptionSn, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        log.info("查询有效率相关数据：statExtra={}", statExtra);
        vo.setEffectiveValueSwitch(AdsHuihuiRecomEffectDayStatExtra.SHOW_SWITCH_OFF);
        vo.setCustomEfficiency(AdsHuihuiRecomEffectDayStatExtra.DEFAULT_CUSTOM_RATE);
        vo.setEffectiveDoctorShowSwitch(AdsHuihuiRecomEffectDayStatExtra.SHOW_SWITCH_OFF);
        if (statExtra != null) {
            vo.setEffectiveDoctorShowSwitch(statExtra.getEffectiveDoctorShowSwitch());
            vo.setCustomEfficiency(statExtra.getCustomEfficiency());
            vo.setEffectiveValueSwitch(statExtra.getEffectiveValueSwitch());
        }
    }

    @Override
    public PrescriptionUnionUseDrugVO unionUseDrugList(String prescriptionSn) {
        return prescriptionFeignClient.unionUseDrugList(prescriptionSn).getData();
    }

    @Override
    public void deleteUnionUseDrug(DeleteUnionUseDrugReq req) {
        prescriptionFeignClient.deleteUnionUseDrug(req);
    }

    @Override
    public void protocolPrescriptionUnionUseDrugExport(QueryPrescriptionRequest request, HttpServletResponse response) {
        List<List<String>> content = new ArrayList<>();
        List<List<String>> headerRow1 = new ArrayList<>();
        //全部数据
        request.setPageSize(-1);
        request.setPrescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
        request.setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        PageResult<PrescriptionVO> result = prescriptionFeignClient.queryPage(request);
        headerRow1.add(Collections.singletonList("ID"));
        headerRow1.add(Collections.singletonList("排序值"));
        headerRow1.add(Collections.singletonList("西医诊断"));
        headerRow1.add(Collections.singletonList("中医证型"));
        headerRow1.add(Collections.singletonList("推荐方名称"));
        headerRow1.add(Collections.singletonList("单疗程天数"));
        headerRow1.add(Collections.singletonList("推荐疗程数"));
        headerRow1.add(Collections.singletonList("互联网医院"));
        // 产品1到产品6，每个产品3列
        for (int i = 1; i <= 6; i++) {
            headerRow1.add(Collections.singletonList("产品" + i + "（sku编码）"));
            headerRow1.add(Collections.singletonList("产品" + i + "（产品名称）"));
            headerRow1.add(Collections.singletonList("产品" + i + "数量"));
        }

        if (CollUtil.isNotEmpty(result.getList())) {
            List<PrescriptionVO> prescriptionVOS = result.getList();
            List<String> prescriptionSns = prescriptionVOS.stream()
                    .map(PrescriptionVO::getPrescriptionSn)
                    .collect(Collectors.toList());
            Map<String, List<UnionUseDrugVO>> unionUseDrugMap = prescriptionFeignPlus.unionUseDrugMap(prescriptionSns);
            List<String> nameList = prescriptionVOS.stream()
                    .flatMap(p ->
                            IntStream.range(0, unionUseDrugMap.getOrDefault(p.getPrescriptionSn(), Collections.emptyList()).size())
                                    .mapToObj(i ->
                                            p.getPrescriptionName() + "联合用药" + Convert.numberToChinese(i + 1, false)
                                    )
                    )
                    .collect(Collectors.toList());
            Map<String, CombinationPrescriptionDetailVO> detailNameMap = recommendFeignPlus.getCombinationDetailByName(nameList);

            for (PrescriptionVO p : prescriptionVOS) {
                // 联合用药（产品2-6）
                List<UnionUseDrugVO> unionDrugs = unionUseDrugMap.getOrDefault(p.getPrescriptionSn(), Lists.newArrayList());
                if (CollectionUtil.isEmpty(unionDrugs)) {
                    continue;
                }
                int i = 1;
                for (UnionUseDrugVO drug : unionDrugs) {
                    List<String> row = new ArrayList<>();
                    // 基础信息
                    String name = p.getPrescriptionName() + "联合用药" + Convert.numberToChinese(i++, false);
                    CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = detailNameMap.get(name);
                    if (ObjectUtil.isNotEmpty(combinationPrescriptionDetailVO)) {
                        row.add(combinationPrescriptionDetailVO.getCombinationId().toString());
                    } else {
                        row.add(""); // ID
                    }
                    row.add(String.valueOf(p.getSuggestWeight())); // 排序值
                    // 处理诊断信息
                    List<PrescriptionDiagnosisVO> diagnosisList = p.getPrescriptionDiagnosisList();
                    String westernDiagnosis = diagnosisList.stream()
                            .filter(d -> d.getDiagnosisType().equals(1))
                            .map(PrescriptionDiagnosisVO::getDiagnosisName)
                            .collect(Collectors.joining("//"));
                    String chineseDiagnosis = diagnosisList.stream()
                            .filter(d -> d.getDiagnosisType().equals(2))
                            .map(PrescriptionDiagnosisVO::getDiagnosisName)
                            .collect(Collectors.joining("//"));
                    row.add(westernDiagnosis);
                    row.add(chineseDiagnosis);
                    row.add(name); // 推荐方名称
                    row.add(p.getUsageDosage() != null && p.getUsageDosage().getCycle() != null
                            ? String.valueOf(p.getUsageDosage().getCycle().intValue()) : ""); // 单疗程天数
                    row.add(""); // 推荐疗程数（占位符）
                    row.add(AgencyEnum.getContentByCode(p.getAgencyId())); // 互联网医院

                    // 产品1（自身信息）
                    row.add(p.getPrescriptionSn());
                    row.add(p.getPrescriptionName());
                    row.add("1");

                    List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOList = drug.getSkuInfoVOList();
                    for (UnionDrugDetailVO.SkuInfoVO sku : skuInfoVOList) {
                        row.add(sku.getSkuCode());
                        row.add(sku.getSkuName());
                        row.add(String.valueOf(sku.getQuantity()));
                    }
                    content.add(row);
                }
            }
        }
        // 导出Excel
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        try {
            String fileName = URLEncoder.encode("协定方导出转换推荐方导入模板", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream())
                    .head(headerRow1)
                    .sheet("协定方导出转换推荐方导入模板")
                    .doWrite(content);
        } catch (IOException e) {
            log.error("协定方导出明细数据异常", e);
        }
    }
}