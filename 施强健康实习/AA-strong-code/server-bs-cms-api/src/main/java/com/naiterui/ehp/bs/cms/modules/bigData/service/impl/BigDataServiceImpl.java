package com.naiterui.ehp.bs.cms.modules.bigData.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.modules.bigData.entity.AdsHuihuiRecomEffectDayStat;
import com.naiterui.ehp.bs.cms.modules.bigData.entity.AdsHuihuiRecomEffectDayStatExtra;
import com.naiterui.ehp.bs.cms.modules.bigData.mapper.*;
import com.naiterui.ehp.bs.cms.modules.bigData.request.DataAnalyseEffectivenessRequest;
import com.naiterui.ehp.bs.cms.modules.bigData.response.RecomDiagEffectDayStatResponse;
import com.naiterui.ehp.bs.cms.modules.bigData.response.RecomSkuEffectDayStatResponse;
import com.naiterui.ehp.bs.cms.modules.bigData.service.BigDataService;
import com.naiterui.ehp.bs.cms.modules.recommend.request.UpdateEffectiveRateRequest;
import com.naiterui.ehp.bs.cms.modules.wms.vo.DoctorAssistantServiceStatisticsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liping
 * @since 2022/7/4
 */
@Slf4j
@Service
public class BigDataServiceImpl implements BigDataService {

    @Autowired
    private AdsHuihuiServiceDoctorPatientBdDayStatMapper adsHuihuiServiceDoctorPatientBdDayStatMapper;


    @Resource
    private AdsHuihuiRecomDiagEffectDayStatMapper adsHuihuiRecomDiagEffectDayStatMapper;

    @Resource
    private AdsHuihuiRecomSkuEffectDayStatMapper adsHuihuiRecomSkuEffectDayStatMapper;

    @Resource
    private AdsHuihuiRecomEffectDayStatMapper adsHuihuiRecomEffectDayStatMapper;

    @Resource
    private AdsHuihuiRecomEffectDayStatExtraMapper adsHuihuiRecomEffectDayStatExtraMapper;

    @Value("#{'${effectiveness.show.enable.diagnosis.id.list:39551,31867,31870,49848,53846,49243,43769,43836,40000,31886,51708,49243,40019,40838,40844,40845,51159,40840,51709,31891,31894,51481,52276,52291,39544,52163,52342,40649,40650,40635,40638,40621,40622,40641,40642,40646,40647,40648,40651,40667,40695,40849,40642,40641,40622,40621,52326,52328,52332,52335,52336,52339,57050,31893,52337,52163,52274,52275,52276,52280,52290,52291,52315,63352,49209,49206,31725,31726,31731,31734,31735,31736,31739,31740,31936,39291,43621,2710,84,18,2540,1970,64,317,72,71,2299,70,71,2299,127,128,2302,2873,55,55,2306,45,910,911,914,1807,2133,2929,3468,3469,86,88,467,651,652,653,654,1025,1131,1177,1471,1472,1513,1865,2336,2693,2697,2698,2701,2713,2302,2873,487,2891,2296,2295,2621,485,2891,2894}'.split(',')}")
    private List<Long> diagnosisIdList;

    @Override
    public Integer getDoctorAssistantServiceCnt(Long ucDoctorId, String dateStr) {
        Map<String, String> dateMap = DateUtils.getMonthStardEndDate(dateStr);
        return adsHuihuiServiceDoctorPatientBdDayStatMapper.getDoctorAssistantServiceCnt(ucDoctorId, dateMap.get("startDate"), dateMap.get("endDate"));
    }

    @Override
    public Integer getDoctorYearDoctorAssistantServiceCnt(Long ucDoctorId, String year) {
        Map<String, String> dateMap = DateUtils.getYearStartEndDate(year);
        return adsHuihuiServiceDoctorPatientBdDayStatMapper.getDoctorAssistantServiceCnt(ucDoctorId, dateMap.get("startDate"), dateMap.get("endDate"));
    }

    @Override
    public Long getDoctorMonthSaleScore(Long doctorId, String dateStr) {
        Map<String, String> dateMap = DateUtils.getMonthStardEndDate(dateStr);
        return adsHuihuiServiceDoctorPatientBdDayStatMapper.getDoctorMonthSaleScore(doctorId, dateMap.get("startDate"), dateMap.get("endDate"));
    }

    @Override
    public DoctorAssistantServiceStatisticsVO getDoctorAssistantServiceStatistics(Long ucDoctorId, String yearMonth) {
        Map<String, String> monthMap = DateUtils.getMonthStardEndDate(yearMonth);
        String monthStartDate = monthMap.get("startDate");
        String monthEndDate = monthMap.get("endDate");

        Map<String, String> yearMap = DateUtils.getYearStartEndDateWithYearAndMonth(yearMonth);
        String yearStartDate = yearMap.get("startDate");
        String yearEndDate = yearMap.get("endDate");

        Integer monthServiceCnt = adsHuihuiServiceDoctorPatientBdDayStatMapper.getDoctorAssistantServiceCnt(ucDoctorId, monthStartDate, monthEndDate);
        Integer yearServiceCnt = adsHuihuiServiceDoctorPatientBdDayStatMapper.getDoctorAssistantServiceCnt(ucDoctorId, yearStartDate, yearEndDate);
        Integer monthServicePeopleCnt = adsHuihuiServiceDoctorPatientBdDayStatMapper.getDoctorAssistantServicePeopleCnt(ucDoctorId, monthStartDate, monthEndDate);
        Integer yearServicePeopleCnt = adsHuihuiServiceDoctorPatientBdDayStatMapper.getDoctorAssistantServicePeopleCnt(ucDoctorId, yearStartDate, yearEndDate);

        DoctorAssistantServiceStatisticsVO resultVO = new DoctorAssistantServiceStatisticsVO();
        resultVO.setMonthServiceCnt(monthServiceCnt);
        resultVO.setYearServiceCnt(yearServiceCnt);
        resultVO.setMonthServicePeopleCnt(monthServicePeopleCnt);
        resultVO.setYearServicePeopleCnt(yearServicePeopleCnt);
        return resultVO;
    }

    @Override
    public Integer getCurrentDateTotalServiceTimesByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId) {
        log.info("获取该医生与患者的服务次数 ucDoctorId={},ucPatientId={}", ucDoctorId, ucPatientId);
        return adsHuihuiServiceDoctorPatientBdDayStatMapper.getCurrentDateTotalServiceTimesByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
    }


    @Override
    public PageResult<RecomDiagEffectDayStatResponse> recomDiagEffectDayStatPage(DataAnalyseEffectivenessRequest request) {
        if (!fillRequestDiagnosisIdList(request)) {
            return new PageResult<RecomDiagEffectDayStatResponse>();
        }
        Page<RecomDiagEffectDayStatResponse> recomDiagEffectDayStatResponsePage = adsHuihuiRecomDiagEffectDayStatMapper.pageRecomDiagEffectDayStatResponsetByDataAnalyseEffectivenessRequest(request.getPage(), request);
        return newPageResult(recomDiagEffectDayStatResponsePage);
    }

    @Override
    public void recomDiagEffectDayStatExport(DataAnalyseEffectivenessRequest request, HttpServletRequest httpServletRequest, HttpServletResponse response) {
        if (!fillRequestDiagnosisIdList(request)) {
            return;
        }
        List<RecomDiagEffectDayStatResponse> recomDiagEffectDayStatResponses = adsHuihuiRecomDiagEffectDayStatMapper.selectRecomDiagEffectDayStatResponsetByDataAnalyseEffectivenessRequest(request);
        export(response, "疗效统计报表", "疗效统计报表", RecomDiagEffectDayStatResponse.class, recomDiagEffectDayStatResponses);
    }

    @Override
    public PageResult<RecomSkuEffectDayStatResponse> RecomSkuEffectDayStatPage(DataAnalyseEffectivenessRequest request) {
        if (!fillRequestDiagnosisIdList(request)) {
            return new PageResult<RecomSkuEffectDayStatResponse>();
        }
        Page<RecomSkuEffectDayStatResponse> recomSkuEffectDayStatResponsePage = adsHuihuiRecomSkuEffectDayStatMapper.pageRecomSkuEffectDayStatResponsetByDataAnalyseEffectivenessRequest(request.getPage(), request);
        return newPageResult(recomSkuEffectDayStatResponsePage);
    }

    @Override
    public void RecomSkuEffectDayStatExport(DataAnalyseEffectivenessRequest request, HttpServletRequest httpServletRequest, HttpServletResponse response) {
        if (!fillRequestDiagnosisIdList(request)) {
            return;
        }
        List<RecomSkuEffectDayStatResponse> recomDiagEffectDayStatResponses = adsHuihuiRecomSkuEffectDayStatMapper.selectRecomSkuEffectDayStatResponsetByDataAnalyseEffectivenessRequest(request);
        export(response, "关联药品判定数", "关联药品判定数", RecomSkuEffectDayStatResponse.class, recomDiagEffectDayStatResponses);
    }


    private boolean fillRequestDiagnosisIdList(DataAnalyseEffectivenessRequest request) {
        if (CollectionUtil.isEmpty(diagnosisIdList)) {
            return false;
        }
        request.setDiagnosisIdList(new HashSet<>(diagnosisIdList));
        return true;
    }


    private String formatBigDecimal(BigDecimal bigDecimal) {
        return bigDecimal != null ? bigDecimal.multiply(new BigDecimal(100)).setScale(0, RoundingMode.HALF_UP).toPlainString() + "%" : "";
    }

    @Override
    public List<PrescriptionEffectivenessDTO> selectPrescriptionEffectivenessDTORateByPrescriptionRecomId(Set<Long> prescriptionRecomIds) {
        List<PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOList = new ArrayList<>();
        // 获取extra 表
        List<AdsHuihuiRecomEffectDayStatExtra> adsHuihuiRecomEffectDayStatExtras = getAdsHuihuiRecomEffectDayStatExtraByPresRecomIds(prescriptionRecomIds);
        Map<Long, AdsHuihuiRecomEffectDayStatExtra> adsHuihuiRecomEffectDayStatExtraMap = adsHuihuiRecomEffectDayStatExtras.stream()
                .collect(Collectors.toMap(AdsHuihuiRecomEffectDayStatExtra::getPrescriptionRecomId, i -> i));
        // 获取大数据真实表 表
        List<AdsHuihuiRecomEffectDayStat> adsHuihuiRecomEffectDayStats = getRecomEffectDayStatByPresRecomIds(prescriptionRecomIds);
        Map<Long, AdsHuihuiRecomEffectDayStat> adsHuihuiRecomEffectDayStatMap = adsHuihuiRecomEffectDayStats.stream().collect(Collectors.toMap(AdsHuihuiRecomEffectDayStat::getPrescriptionRecomId, i -> i));
        for (Long i : prescriptionRecomIds) {
            PrescriptionEffectivenessDTO prescriptionEffectivenessDTO = new PrescriptionEffectivenessDTO();
            prescriptionEffectivenessDTO.setPrescriptionRecomId(i);
            // cms 的假数据
            AdsHuihuiRecomEffectDayStatExtra cms = adsHuihuiRecomEffectDayStatExtraMap.get(i);
            // 大数据的真实数据
            AdsHuihuiRecomEffectDayStat bigData = adsHuihuiRecomEffectDayStatMap.get(i);

            // cms 没配置那就不展示 || CMS配置不展示
            if (Objects.isNull(cms) || Objects.equals(cms.getEffectiveDoctorShowSwitch(), AdsHuihuiRecomEffectDayStatExtra.SHOW_SWITCH_OFF)) {
                prescriptionEffectivenessDTO.setEffectiveRateFlag(false);
                prescriptionEffectivenessDTO.setEffectiveRate("");
                prescriptionEffectivenessDTOList.add(prescriptionEffectivenessDTO);
                continue;
            }
            // cms 配置了，设置取cms的
            prescriptionEffectivenessDTO.setEffectiveRateFlag(true);
            if (Objects.equals(cms.getEffectiveValueSwitch(), 1)) {
                prescriptionEffectivenessDTO.setEffectiveRate(formatBigDecimal(cms.getCustomEfficiency()));
                prescriptionEffectivenessDTOList.add(prescriptionEffectivenessDTO);
                continue;
            }
            // cms 配置了 ，设置取大数据的 大数据没查到
            if (Objects.isNull(bigData)) {
                log.error("大数据表里没查到，而且cms配置了展示大数据的！！！recommendId:{}", i);
                prescriptionEffectivenessDTO.setEffectiveRateFlag(false);
                prescriptionEffectivenessDTO.setEffectiveRate("");
                prescriptionEffectivenessDTOList.add(prescriptionEffectivenessDTO);
                continue;
            }
            // cms 配置了 ，设置取大数据的
            prescriptionEffectivenessDTO.setEffectiveRateFlag(true);
            prescriptionEffectivenessDTO.setEffectiveRate(formatBigDecimal(bigData.getValidRate()));
            prescriptionEffectivenessDTOList.add(prescriptionEffectivenessDTO);

        }

        return prescriptionEffectivenessDTOList;
    }

    @Override
    public List<PrescriptionEffectivenessDTO> getPrescriptionEffectivenessRateByPrescriptionSn(Set<String> prescriptionSnList) {
        // 获取extra 表
        List<AdsHuihuiRecomEffectDayStatExtra> adsHuihuiRecomEffectDayStatExtras = getAdsHuihuiRecomEffectDayStatExtraByPresSn(prescriptionSnList);
        Map<String, AdsHuihuiRecomEffectDayStatExtra> extraMap = adsHuihuiRecomEffectDayStatExtras.stream()
                .collect(Collectors.toMap(AdsHuihuiRecomEffectDayStatExtra::getPrescriptionSn, i -> i));
        // TODO[协定方合规化] 本期没有真实统计有效率，自由自定义有效率，下期联合大数据开发真实有效率统计
        List<PrescriptionEffectivenessDTO> effectivenessDTOList = new ArrayList<>();
        for (String prescriptionSn : prescriptionSnList) {
            PrescriptionEffectivenessDTO prescriptionEffectivenessDTO = new PrescriptionEffectivenessDTO();
            prescriptionEffectivenessDTO.setPrescriptionSn(prescriptionSn);
            // cms 的假数据
            AdsHuihuiRecomEffectDayStatExtra cms = extraMap.get(prescriptionSn);
            // cms 没配置那就不展示 || CMS配置不展示
            if (Objects.isNull(cms) || ObjectUtil.equals(cms.getEffectiveDoctorShowSwitch(), AdsHuihuiRecomEffectDayStatExtra.SHOW_SWITCH_OFF)) {
                prescriptionEffectivenessDTO.setEffectiveRateFlag(Boolean.FALSE);
                prescriptionEffectivenessDTO.setEffectiveRate("");
                effectivenessDTOList.add(prescriptionEffectivenessDTO);
                continue;
            }
            // cms 配置了，设置取cms的
            if (ObjectUtil.equals(cms.getEffectiveValueSwitch(), AdsHuihuiRecomEffectDayStatExtra.SHOW_SWITCH_ON)) {
                prescriptionEffectivenessDTO.setEffectiveRateFlag(Boolean.TRUE);
                prescriptionEffectivenessDTO.setEffectiveRate(formatBigDecimal(cms.getCustomEfficiency()));
                effectivenessDTOList.add(prescriptionEffectivenessDTO);
                continue;
            }
        }
        return effectivenessDTOList;
    }

    public List<AdsHuihuiRecomEffectDayStatExtra> getAdsHuihuiRecomEffectDayStatExtraByPresRecomIds(Set<Long> presRecomIds) {
        if (CollectionUtil.isEmpty(presRecomIds)) {
            return new ArrayList<>();
        }
        return adsHuihuiRecomEffectDayStatExtraMapper.selectList(Wrappers.<AdsHuihuiRecomEffectDayStatExtra>lambdaQuery()
                .in(AdsHuihuiRecomEffectDayStatExtra::getPrescriptionRecomId, presRecomIds));
    }

    public List<AdsHuihuiRecomEffectDayStatExtra> getAdsHuihuiRecomEffectDayStatExtraByPresSn(Set<String> presSnList) {
        if (CollectionUtil.isEmpty(presSnList)) {
            return new ArrayList<>();
        }
        return adsHuihuiRecomEffectDayStatExtraMapper.selectList(Wrappers.<AdsHuihuiRecomEffectDayStatExtra>lambdaQuery()
                .in(AdsHuihuiRecomEffectDayStatExtra::getPrescriptionSn, presSnList));
    }

    @Override
    public List<AdsHuihuiRecomEffectDayStat> getRecomEffectDayStatByPresRecomIds(Set<Long> presRecomIds) {
        if (CollectionUtil.isEmpty(presRecomIds)) {
            return new ArrayList<>();
        }
        return adsHuihuiRecomEffectDayStatMapper.selectList(Wrappers.<AdsHuihuiRecomEffectDayStat>lambdaQuery()
                .in(AdsHuihuiRecomEffectDayStat::getPrescriptionRecomId, presRecomIds));
    }

    @Override
    public AdsHuihuiRecomEffectDayStat getRecomEffectDayStatByPresRecomId(Long presRecomId) {
        if (presRecomId == null) {
            return null;
        }
        return adsHuihuiRecomEffectDayStatMapper.selectOne(Wrappers.<AdsHuihuiRecomEffectDayStat>lambdaQuery()
                .eq(AdsHuihuiRecomEffectDayStat::getPrescriptionRecomId, presRecomId)
                .orderByDesc(AdsHuihuiRecomEffectDayStat::getId).last("limit 1"));
    }

    @Override
    public AdsHuihuiRecomEffectDayStatExtra getRecomEffectDayStatExtraByPresRecomId(Long presRecomId) {
        if (presRecomId == null) {
            return null;
        }
        return adsHuihuiRecomEffectDayStatExtraMapper.selectOne(Wrappers.<AdsHuihuiRecomEffectDayStatExtra>lambdaQuery()
                .eq(AdsHuihuiRecomEffectDayStatExtra::getPrescriptionRecomId, presRecomId)
                .eq(AdsHuihuiRecomEffectDayStatExtra::getPrescriptionBusinessType, PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .orderByDesc(AdsHuihuiRecomEffectDayStatExtra::getId).last("limit 1"));

    }

    @Override
    public AdsHuihuiRecomEffectDayStatExtra getRecomEffectDayStatExtraByPrescriptionSnAndType(String prescriptionSn, Integer prescriptionBusinessType) {
        if (ObjectUtil.hasEmpty(prescriptionSn, prescriptionBusinessType)) {
            return null;
        }
        return adsHuihuiRecomEffectDayStatExtraMapper.selectOne(Wrappers.<AdsHuihuiRecomEffectDayStatExtra>lambdaQuery()
                .eq(AdsHuihuiRecomEffectDayStatExtra::getPrescriptionSn, prescriptionSn)
                .eq(AdsHuihuiRecomEffectDayStatExtra::getPrescriptionBusinessType, prescriptionBusinessType)
                .orderByDesc(AdsHuihuiRecomEffectDayStatExtra::getId).last("limit 1"));
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void updateEffectiveRate(UpdateEffectiveRateRequest request) {
        log.info("updateEffectiveRate request={}", request);
        if (request.getCustomEfficiency() == null
                || request.getEffectiveDoctorShowSwitch() == null || request.getEffectiveValueSwitch() == null) {
            log.error("updateEffectiveRate 参数必填项为空, updateEffectiveRate request={}", request);
            return;
        }
        try {
            DynamicDataSourceContextHolder.push(DsName.ANALYSE);
            AdsHuihuiRecomEffectDayStatExtra statExtra = null;
            if (ObjectUtil.isNotNull(request.getPrescriptionSn()) && ObjectUtil.equals(request.getPrescriptionBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                //协定方
                statExtra = getRecomEffectDayStatExtraByPrescriptionSnAndType(request.getPrescriptionSn(), request.getPrescriptionBusinessType());
            } else {
                statExtra = getRecomEffectDayStatExtraByPresRecomId(request.getPresRecomId());
            }
            if (statExtra != null) {
                // 更新
                statExtra.setEffectiveDoctorShowSwitch(request.getEffectiveDoctorShowSwitch())
                        .setEffectiveValueSwitch(request.getEffectiveValueSwitch())
                        .setCustomEfficiency(request.getCustomEfficiency());
                adsHuihuiRecomEffectDayStatExtraMapper.updateById(statExtra);
            } else {
                // 插入
                AdsHuihuiRecomEffectDayStatExtra extra = new AdsHuihuiRecomEffectDayStatExtra()
                        .setPrescriptionRecomId(request.getPresRecomId())
                        .setEffectiveValueSwitch(request.getEffectiveValueSwitch())
                        .setEffectiveDoctorShowSwitch(request.getEffectiveDoctorShowSwitch())
                        .setPrescriptionBusinessType(request.getPrescriptionBusinessType())
                        .setPrescriptionSn(request.getPrescriptionSn())
                        .setCustomEfficiency(request.getCustomEfficiency());
                adsHuihuiRecomEffectDayStatExtraMapper.insert(extra);
            }
        } finally {
            DynamicDataSourceContextHolder.clear();
        }
    }

    public void export(HttpServletResponse response, String fileNameStr, String sheetName, Class type, List list) {
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("utf-8");
            //可以防止中文乱码
            String fileName = URLEncoder.encode(fileNameStr, "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), type).sheet(sheetName).doWrite(list);
        } catch (IOException e) {
            e.printStackTrace();
            throw new BusinessException("表格导出失败");
        }
//
//        try {
//            response.setContentType("application/vnd.ms-excel");
//            response.setCharacterEncoding("utf-8");
//            //可以防止中文乱码
//            String fileName = URLEncoder.encode(fileNameStr, "UTF-8");
//            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
//            EasyExcel.write("/Users/devjys/Desktop/WorkSpaces/drstrong/server-bs-cms-api/src/main/java/com/naiterui/ehp/bs/cms/modules/bigData/service/impl/"+fileName+".xlsx",type).sheet(sheetName).doWrite(list);
//        } catch (IOException e) {
//            e.printStackTrace();
//            throw new BusinessException("表格导出失败");
//        }
    }

    public static <T> PageResult<T> newPageResult(IPage<T> page) {
        return new PageResult<T>(
                page.getRecords(),
                (int) page.getTotal(),
                (int) page.getSize(),
                (int) page.getCurrent()
        );
    }
}
