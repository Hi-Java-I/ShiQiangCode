package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.doctor.DoctorDiagnosisInfoVO;
import com.drstrong.health.common.vo.prescription.ChinesePrescriptionInfoVO;
import com.drstrong.health.common.vo.prescription.PresActivityInfoBO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.recom.*;
import com.drstrong.health.order.model.old.prescription.request.QueryRecommendDetailRequest;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UserInfoDTO;
import com.drstrong.health.user.vo.UserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomOffline;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionBusinessRelation;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.RecomActivityInfoVO;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDetailDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDiagnosisDao;
import com.naiterui.ehp.bs.recommend.dto.ChineseMedicationDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.RecomDetailDTO;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.DrMedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomDetailService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomOfflineService;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.util.DateTimeUtil;
import com.naiterui.ehp.bs.recommend.util.PrescriptionActivityFlagUtil;
import com.naiterui.ehp.bs.recommend.util.RecomBizUtil;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDrugCycleVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
public class DrMedicationRecomServiceImpl extends ServiceImpl<DrMedicationRecomMapper, MedicationRecom> implements IDrMedicationRecomService {
    
    @Autowired
    private IDrMedicationRecomDetailService detailService;

    @Autowired
    private DrMedicationRecomMapper drMedicationRecomMapper;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private IDrMedicationRecomDiagnosisService diagnosisService;

    @Autowired
    private IDrMedicationRecomOfflineService drMedicationRecomOfflineService;

    @Resource
    private PrescriptionRecommendMapper prescriptionRecommendMapper;

    @Resource
    private IMedicationRecomDetailDao medicationRecomDetailDao;

    @Resource
    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private IPrescriptionService prescriptionService;

    @Value("${aggreement.dispensing.granules.icon}")
    private String aggreementDispensingGranulesIcon;

    @Value("${aggreement.pills.icon}")
    private String aggreementPillsIcon;

    @Value("${aggreement.pulvis.icon}")
    private String aggreementPulvisIcon;


    @Override
    public MedicationRecom getOnlinePresInfoBySerialNumber(String serialNumber) {
        AssertUtils.notTrue(StringUtils.isEmpty(serialNumber), "处方笺编号不能为空");
        return this.getOne(Wrappers.<MedicationRecom>lambdaQuery().eq(MedicationRecom::getSerialNumber, serialNumber));
    }

    @Override
    public List<MedicationRecom> getOnlinePresInfoBySerialNumberList(Set<String> serialNumberList) {
        if (CollUtil.isEmpty(serialNumberList)) {
            return Lists.newArrayList();
        }
        return this.list(Wrappers.<MedicationRecom>lambdaQuery().in(MedicationRecom::getSerialNumber, serialNumberList));
    }

    @Override
    public MedicationRecom getMedicationRecomInfo(Long recomId) {
        AssertUtils.notTrue(StringUtils.isEmpty(recomId.toString()), "处方id不能为空");
        return this.getOne(Wrappers.<MedicationRecom>lambdaQuery().eq(MedicationRecom::getId, recomId));
    }

    @Override
    public List<MedicationRecom> getMedicationRecomInfos(List<Long> recomIds) {
        if (CollUtil.isEmpty(recomIds)) {
            return Lists.newArrayList();
        }
        return this.list(Wrappers.<MedicationRecom>lambdaQuery().in(MedicationRecom::getId, recomIds));
    }

    @Override
    public PresActivityInfoBO getOnlinePresInfo(Long presId) {
        PresActivityInfoBO bo = new PresActivityInfoBO();
        AssertUtils.notNull(presId, "处方id不能为空");
        MedicationRecom recom = this.getOne(Wrappers.<MedicationRecom>lambdaQuery().eq(MedicationRecom::getId, presId));
        AssertUtils.notNull(recom, "未查下到该记录");
        UserInfoDTO userIdDTO = UserInfoDTO.builder().doctorId(recom.getDoctorId()).patientId(recom.getPatientId()).build();
        Result<UserInfoVO> userResult = ucUserFacade.id2User(userIdDTO);
        bo.setSerialNumber(recom.getSerialNumber());
        bo.setPrescriptionId(recom.getId());
        bo.setPrescriptionType(recom.getRecomType());
        bo.setDoctorId(recom.getDoctorId());
        bo.setUcDoctorId(recom.getUcDoctorId());
        bo.setPatientId(recom.getPatientId());
        bo.setUcPatientId(recom.getUcPatientId());
        bo.setPatientName(userResult.getData().getPatientName());
        bo.setDoctorName(userResult.getData().getDoctorName());
        switch (recom.getRecomType()) {
            case MedicationRecom.RECOM_TYPE_WESTERN:
                // 处理西药
                handleWestern(presId, bo);
                break;
            case MedicationRecom.RECOM_TYPE_CHINESE:
                BigDecimal cycle = null;
                if (Objects.nonNull(recom.getUsageDosage())){
                    cycle = (BigDecimal) JSONObject.parseObject(recom.getUsageDosage()).get("cycle");
                }
                // 处理中药  直接取主表贴数
                bo.setMedicationCycle(
                        Objects.nonNull(cycle)?cycle.setScale(0, RoundingMode.HALF_UP).intValue():recom.getPostsNum()
                );
                break;
            default:
                break;
        }
        List<DrMedicationRecomDiagnosis> list = diagnosisService.list(Wrappers.<DrMedicationRecomDiagnosis>lambdaQuery().eq(DrMedicationRecomDiagnosis::getRecommendId, presId)
                .eq(DrMedicationRecomDiagnosis::getPrescriptionType, 0));
        if (CollectionUtils.isNotEmpty(list)) {
            bo.setDiagnosisName(list.get(0).getName());
        }
        return bo;
    }

    /**
     * 西药取最大的用药周期   注意处理单位
     *
     * @param presId
     * @param bo
     */
    private void handleWestern(Long presId, PresActivityInfoBO bo) {
        List<MedicationRecomDetail> list = detailService.list(Wrappers.<MedicationRecomDetail>lambdaQuery()
                .eq(MedicationRecomDetail::getRecommendId, presId));
        if (CollectionUtils.isEmpty(list)) {
            log.error("数据异常，未查下到中药详情信息，presId=" + presId);
            return;
        }

        Integer medicineCycle = getMaxMedicineCycle(list);
        bo.setMedicationCycle(medicineCycle);
    }

    private Integer getMaxMedicineCycle(List<MedicationRecomDetail> list) {
        List<Integer> cycles = new ArrayList<>();
        for (MedicationRecomDetail detail : list) {
            Double drugCycle = detail.getDrugCycle();
            String drugCycleUnit = detail.getDrugCycleUnit();
            Double cycleDouble = RecomBizUtil.getDrugCycle(drugCycle, drugCycleUnit);
            int cycle = cycleDouble.intValue();
            cycles.add(cycle);
        }
        return Collections.max(cycles);
    }

    @Override
    public MedicationRecom getLastMedicationRecomByUcDoctorPatientId(Long ucDoctorId, Long ucPatientId) {
        LambdaQueryWrapper<MedicationRecom> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MedicationRecom::getUcDoctorId, ucDoctorId)
                .eq(MedicationRecom::getUcPatientId, ucPatientId)
                .eq(MedicationRecom::getInvalid, 0)
                .orderByDesc(MedicationRecom::getId)
                .last("limit 1");
        return getOne(queryWrapper);
    }

    @Override
    public MedicationRecom getLastMedicationRecomByDoctorPatientId(Long doctorId, Long patientId) {
        LambdaQueryWrapper<MedicationRecom> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MedicationRecom::getDoctorId, doctorId)
                .eq(MedicationRecom::getPatientId, patientId)
//                .eq(MedicationRecom::getInvalid, 0)
                .orderByDesc(MedicationRecom::getId)
                .last("limit 1");
        return getOne(queryWrapper);
    }

    @Override
    public MedicationRecom getLastPassedMedicationRecomByDoctorPatientId(Long doctorId, Long patientId) {
        return drMedicationRecomMapper.getLastPassedMedicationRecomByDoctorPatientId(doctorId, patientId);
    }

    @Override
    public List<MedicationRecom> batchGetPassedMedicationRecomByDoctorIdAndPatientIds(Long doctorId, Set<Long> patientIds) {
        return drMedicationRecomMapper.getPassedMedicationRecomByDoctorIdAndPatientIds(doctorId, patientIds);
    }

    @Override
    public Map<Long, String> getRecomActivityInfoMapByRecomIds(List<Long> recomIds) {
        if (CollectionUtils.isEmpty(recomIds)) {
            return Maps.newHashMap();
        }
        List<Long> distinctRecomIds = recomIds.stream().distinct().collect(Collectors.toList());
        List<RecomActivityInfoVO> resultList = drMedicationRecomMapper.getRecomActivityInfoByRecomIds(distinctRecomIds);
        if (CollectionUtils.isEmpty(resultList)) {
            return Maps.newHashMap();
        }
        return resultList.stream().map(this::settingActivityFlagDesc)
                .collect(Collectors.toMap(RecomActivityInfoVO::getRecomId, RecomActivityInfoVO::getActivityFlagDesc));
    }

    @Override
    public List<Long> getOnlinePatientIdArchiveListByDoctorId(Long doctorId) {
        return drMedicationRecomMapper.getOnlinePatientIdArchiveListByDoctorId(doctorId);
    }

    private RecomActivityInfoVO settingActivityFlagDesc(RecomActivityInfoVO vo) {
        String activityFlagDesc = PrescriptionActivityFlagUtil.getActivityFlagDescForOnlineRecom(vo.getActivityFlag(), vo.getPrescriptionSource(), vo.getModify(), vo.getCureStatus(), vo.getAccountStatus());
        vo.setActivityFlagDesc(activityFlagDesc);
        return vo;
    }

    @Override
    public PresActivityInfoBO getOfflinePresInfo(Long presId) {
        PresActivityInfoBO bo = new PresActivityInfoBO();
        AssertUtils.notNull(presId, "处方id不能为空");
        DrMedicationRecomOffline recom = drMedicationRecomOfflineService.getOne(Wrappers.<DrMedicationRecomOffline>lambdaQuery().eq(DrMedicationRecomOffline::getId, presId));
        AssertUtils.notNull(recom, "未查下到该记录");
        UserInfoDTO userIdDTO = UserInfoDTO.builder().doctorId(recom.getDoctorId()).patientId(recom.getPatientId()).build();
        Result<UserInfoVO> userResult = ucUserFacade.id2User(userIdDTO);
        bo.setSerialNumber(recom.getSerialNumber());
        bo.setPrescriptionId(recom.getId());
        bo.setDoctorId(recom.getDoctorId());
        bo.setUcDoctorId(recom.getUcDoctorId());
        bo.setPatientId(recom.getPatientId());
        bo.setUcPatientId(recom.getUcPatientId());
        bo.setMedicationCycle(recom.getMedicineCycle());
        bo.setPatientName(userResult.getData().getPatientName());
        bo.setDoctorName(userResult.getData().getDoctorName());
        List<DrMedicationRecomDiagnosis> list = diagnosisService.list(Wrappers.<DrMedicationRecomDiagnosis>lambdaQuery().eq(DrMedicationRecomDiagnosis::getRecommendId, presId)
                .eq(DrMedicationRecomDiagnosis::getPrescriptionType, 1));
        if (CollectionUtils.isNotEmpty(list)) {
            bo.setDiagnosisName(list.get(0).getName());
        }
        return bo;
    }

    @Override
    public List<MedicationRecom> getOnlinePresInfoByTypeAndIdList(Integer recomType, List<Long> recomIdList) {
        LambdaQueryWrapper<MedicationRecom> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MedicationRecom::getRecomType, recomType)
                .in(MedicationRecom::getId, recomIdList);
        return drMedicationRecomMapper.selectList(queryWrapper);
    }

    @Override
    public MedicationRecom getLastPassedMedicationRecomByUcDoctorPatientId(Long ucDoctorId, Long ucPatientId) {
        return drMedicationRecomMapper.getLastPassedMedicationRecomByUcDoctorPatientId(ucDoctorId, ucPatientId);
    }

    @Override
    public List<MedicationRecom> getByCureConsult(Long ucDoctorId, Long ucPatientId, Long cureConsultId) {
        if (Objects.isNull(cureConsultId)){
            return new ArrayList<>();
        }
        LambdaQueryWrapper<MedicationRecom> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MedicationRecom::getUcDoctorId, ucDoctorId)
                .eq(MedicationRecom::getUcPatientId, ucPatientId)
                .eq(MedicationRecom::getInvalid, YesNoEnum.NO.getValue())
                .eq(MedicationRecom::getSessionId,cureConsultId);
        return drMedicationRecomMapper.selectList(queryWrapper);
    }

    @Override
    public MedicationRecom getLastPassedMedicationRecomByUcDoctorPatientIdBusinessTime(Long ucDoctorId, Long ucPatientId, Date businessTime) {
        return drMedicationRecomMapper.getLastPassedMedicationRecomByUcDoctorPatientIdBusinessTime(ucDoctorId, ucPatientId, businessTime);
    }

    @Override
    public List<MedicationRecom> getBySerialNumbers(Set<String> serialNumbers) {
        if (CollUtil.isEmpty(serialNumbers)){
            return Lists.newArrayList();
        }
        return this.list(Wrappers.<MedicationRecom>lambdaQuery().in(MedicationRecom::getSerialNumber, serialNumbers));
    }

    @Override
    public ImportChinesePrescriptionInfoVO getHistoryPrescriptionInfo(String serialNumber) {
        ImportChinesePrescriptionInfoVO vo = new ImportChinesePrescriptionInfoVO();
        List<MedicineDetail> medicineDetailList = new ArrayList<>();
        MedicationRecom medicationRecom = prescriptionRecommendMapper.getHistoryRecomBySerialNumber(serialNumber);
        if (ObjectUtil.isNull(medicationRecom)) {
            return vo;
        }

        Long recommendId = medicationRecom.getId();
        List<DrMedicationRecomDiagnosis> recomDiagnoses = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomIdAsc(recommendId);
        List<DiagnosisVO> chineseDiagnoses = generateHistoryDiagnoses(recomDiagnoses, DiagnosisConstant.CHINESE_DIAGNOSIS, medicationRecom.getRecomType());
        List<DiagnosisVO> westernDiagnoses = generateHistoryDiagnoses(recomDiagnoses, DiagnosisConstant.DIAGNOSIS, medicationRecom.getRecomType());
        List<MedicationRecomDetail> details = medicationRecomDetailDao.findByRecommendId(recommendId);

        //中药房 转换商城药材信息
        // 药材名称、每克价格 调用商城 根据id及互联网医院id查询
        // 克数取处方详情
        getHistoryMallChineseMedication(details, medicationRecom.getAgencyId());
        for (MedicationRecomDetail recomDetail : details) {
            MedicineDetail detail = new MedicineDetail();
            Long skuId = recomDetail.getSkuId();
            detail.setId(skuId);
            detail.setName(recomDetail.getName());
            detail.setDecoctionGram(BigDecimalUtil.F2Y(Long.valueOf(recomDetail.getQuantity())));
            detail.setGramPrice(BigDecimalUtil.F2Y(Long.valueOf(recomDetail.getSalePrice())));
            detail.setPrice(detail.getDecoctionGram().multiply(detail.getGramPrice()).setScale(2, BigDecimal.ROUND_HALF_UP));
            medicineDetailList.add(detail);
        }

        //重新计算小计
        Summation summation = JSONObject.parseObject(medicationRecom.getSummation(), Summation.class);
        summation = getSummation(medicineDetailList, summation);

        //服用禁忌
        String taboo = medicationRecom.getTaboo();
        List<String> tabooList = new ArrayList<>();
        if (StrUtil.isNotEmpty(taboo)) {
            String[] tabooStrings = taboo.split(",");
            tabooList.addAll(Arrays.asList(tabooStrings));
        }

        //处方实例关联查询
        PrescriptionInstanceRelation relation = instanceRelationService.queryByInstanceId(medicationRecom.getId());
        ChineseUsageDosageVO chineseUsageDosageVO = JSONUtil.toBean(medicationRecom.getUsageDosage(), ChineseUsageDosageVO.class);

        //协定方不返回药品信息
        List<MedicineDetailVO> medicineDetailVOS = BeanUtil.copyToList(medicineDetailList, MedicineDetailVO.class);
        String prescriptionName = medicationRecom.getRecomName();
        BigDecimal prescriptionAmount = BigDecimalUtil.F2Y(NumberUtil.div(medicationRecom.getPrescriptionAmount(), medicationRecom.getPostsNum()));
        if (ObjectUtil.isNotNull(relation)
                && ObjectUtil.equals(relation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            medicineDetailVOS = Collections.emptyList();
            PrescriptionVO prescriptionVO = prescriptionService.queryPrescriptionDetailInfo(relation.getPrescriptionSn(), Boolean.FALSE);
            if (ObjectUtil.isNotNull(prescriptionVO)) {
                chineseUsageDosageVO.setMedicationFrequencyRemark(prescriptionVO.getUsageDosage().getMedicationFrequencyRemark());
                chineseUsageDosageVO.setUseQuantityUnitRemark(prescriptionVO.getUsageDosage().getUseQuantityUnitRemark());
                chineseUsageDosageVO.setUsageMethodRemark(prescriptionVO.getUsageDosage().getUsageMethodRemark());
                chineseUsageDosageVO.setUsageTimeRemark(prescriptionVO.getUsageDosage().getUsageTimeRemark());
                prescriptionName = prescriptionVO.getPrescriptionName();
                prescriptionAmount = Optional.ofNullable(prescriptionVO.getChinesePrescriptionInfo()).map(ChinesePrescriptionInfoVO::getPrice).orElse(BigDecimal.ZERO);
            }
        }

        vo = ImportChinesePrescriptionInfoVO.builder()
                .recommendId(medicationRecom.getId())
                .serialNumber(medicationRecom.getSerialNumber())
                .prescriptionSn(ObjectUtil.isNotNull(relation) ? relation.getPrescriptionSn() : CharSequenceUtil.EMPTY)
                .prescriptionName(prescriptionName)
                .dosageType(medicationRecom.getDosageType())
                .dosageTypeStr(DosageTypeEnum.getNameByType(medicationRecom.getDosageType()))
                .summation(BeanUtil.copyProperties(summation, SummationVO.class))
                //协定方不赋值药品信息
                .medicineDetails(medicineDetailVOS)
                .usageDosage(chineseUsageDosageVO)
                .prescriptionAmount(prescriptionAmount)
                .taboo(tabooList)
                .advice(medicationRecom.getAdvice())
                .originRecom(medicationRecom.getOriginRecom())
                .recommendParentId(null)
                .prescriptionType(ObjectUtil.isNotNull(relation) ? relation.getInstanceType() : null)
                .prescriptionBusinessType(ObjectUtil.isNotNull(relation) ? relation.getInstanceBusinessType() : null)
                .agencyId(medicationRecom.getAgencyId())
                .diagnoses(chineseDiagnoses)
                .westernDiagnoses(westernDiagnoses)
                .build();
        if (DosageTypeEnum.DISPENSING_GRANULES.getType().equals(vo.getDosageType())) {
            vo.setIconInfo(aggreementDispensingGranulesIcon);
        } else if (DosageTypeEnum.PILLS.getType().equals(vo.getDosageType())) {
            vo.setIconInfo(aggreementPillsIcon);
        } else if (DosageTypeEnum.PULVIS.getType().equals(vo.getDosageType())) {
            vo.setIconInfo(aggreementPulvisIcon);
        }
        return vo;
    }


    private List<DiagnosisVO> generateHistoryDiagnoses(List<DrMedicationRecomDiagnosis> recomDiagnoses, Integer diagnosisType, Integer recomType) {
        if (CollUtil.isEmpty(recomDiagnoses)) {
            return Collections.emptyList();
        }
        List<DiagnosisVO> diagnosisVOS = new ArrayList<>();

        for (DrMedicationRecomDiagnosis recomDiagnosis : recomDiagnoses) {

            boolean isSamePrescriptionType = ObjectUtil.equals(recomDiagnosis.getPrescriptionType(), 0);
            boolean isSameDiagnosisType = ObjectUtil.equals(recomDiagnosis.getDiagnosisType(), diagnosisType);
            boolean oldDiagnosisType = ObjectUtil.equals(recomDiagnosis.getDiagnosisType(), 0);
            boolean isSameRecomType = ObjectUtil.equals(diagnosisType, recomType);
            if ((isSamePrescriptionType && oldDiagnosisType && isSameRecomType) || isSameDiagnosisType) {
                DiagnosisVO vo = new DiagnosisVO();
                vo.setId(recomDiagnosis.getDiagnosisId());
                vo.setName(recomDiagnosis.getName());
                vo.setRemark(recomDiagnosis.getRemark());
                vo.setDiagnosisType(diagnosisType);
                diagnosisVOS.add(vo);
            }
        }

        return diagnosisVOS;
    }

    /**
     * 重新计算小计
     *
     * @param medicineDetailList
     * @param summation
     * @return
     */
    public Summation getSummation(List<MedicineDetail> medicineDetailList, Summation summation) {
        BigDecimal prices = BigDecimal.ZERO;
        for (com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail medicineDetail : medicineDetailList) {
            prices = prices.add(medicineDetail.getPrice());
        }
        summation.setPrices(prices);
        return summation;
    }

    /**
     * 历史处方转换商城药材
     *
     * @param details
     * @param agencyId
     */
    public void getHistoryMallChineseMedication(List<MedicationRecomDetail> details, Integer agencyId) {
        //对接商城获取药材信息
        List<Long> skuIds = details.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toList());
        List<ChineseMedicationDTO> medicationDTOList = mallServicePlus.getChineseMedicationByIds(skuIds, agencyId);
        Map<Long, ChineseMedicationDTO> medicationDTOMap = medicationDTOList.stream().collect(Collectors.toMap(ChineseMedicationDTO::getId, t -> t));
        details.forEach(medicationRecomDetail -> {
            ChineseMedicationDTO medicationDTO = medicationDTOMap.get(medicationRecomDetail.getSkuId());
            /*
             * 如果从mall_product服务获取到了最新的sku信息，则使用最新的名称和价格进行覆盖
             * 如果没有从mall_product服务获取到sku信息，可能是sku已经被删除，这里不修改直接返回，保障页面能正常显示，然后客户端会进行sku的上下架校验，在上下架校验接口中在报错提示给用户
             */
            if (Objects.nonNull(medicationDTO)) {
                medicationRecomDetail.setName(medicationDTO.getName());
                //价格转换
                medicationRecomDetail.setSalePrice(BigDecimalUtil.Y2F(medicationDTO.getGramPrice()).intValue());
            } else {
                log.warn("未从商城中查询到最新的中药材信息，可能已经被删除，药材id为：{}", medicationRecomDetail.getSkuId());
            }
        });
    }

    public static void main(String[] args) {
        List<MedicationRecomDetail> lists = new ArrayList<>();
        MedicationRecomDetail detail1 = new MedicationRecomDetail();
        detail1.setDrugCycle(new Double(2));
        detail1.setDrugCycleUnit("周");
        lists.add(detail1);

        MedicationRecomDetail detail2 = new MedicationRecomDetail();
        detail2.setDrugCycle(new Double(1));
        detail2.setDrugCycleUnit("月");
        lists.add(detail2);

        MedicationRecomDetail detail3 = new MedicationRecomDetail();
        detail3.setDrugCycle(new Double(29));
        detail3.setDrugCycleUnit("日");
        lists.add(detail3);

        List<Integer> cycles = new ArrayList<>();
        for (MedicationRecomDetail detail : lists) {
            Double drugCycle = detail.getDrugCycle();
            String drugCycleUnit = detail.getDrugCycleUnit();
            Double cycleDouble = RecomBizUtil.getDrugCycle(drugCycle, drugCycleUnit);
            int cycle = cycleDouble.intValue();
            System.out.println(cycle);
            cycles.add(cycle);
        }
        Integer max = Collections.max(cycles);
        System.out.println(max);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<MedicationRecom> queryOtherSonInstanceBySn(String instanceSn){
        List<PrescriptionInstanceRelation> relationList = instanceRelationService.queryOtherSonInstanceBySn(instanceSn);
        if (CollectionUtils.isEmpty(relationList)) return Collections.emptyList();
        LambdaQueryWrapper<MedicationRecom> queryWrapper =  new LambdaQueryWrapper<MedicationRecom>()
                .in(MedicationRecom::getSerialNumber, relationList.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet()));
        return this.list(queryWrapper);
    }

    @Override
    public Map<Long, Date> doctorLastPrescriptionTime(List<Long> doctorIds) {
        if (CollUtil.isEmpty(doctorIds)) {
            return MapUtil.empty();
        }
        List<MedicationRecom> list = this.baseMapper.doctorLastPrescriptionTime(doctorIds);
        if (CollUtil.isNotEmpty(list)) {
            return list.stream().collect(Collectors.toMap(MedicationRecom::getDoctorId, MedicationRecom::getCreatedAt, (t1, t2) -> t2));
        }
        return MapUtil.empty();
    }

    @Override
    public Map<Long, Integer> doctorProtocolPrescriptionNum(List<Long> doctorIds) {

        if(CollUtil.isEmpty(doctorIds)){
            return MapUtil.empty();
        }

        Map<Long, Integer> doctorIdMap = MapUtil.newHashMap(doctorIds.size());
        List<DoctorVO> doctorVOList = doctorFacadePlus.selectByDoctorIdList(doctorIds);
        Map<Long, Long> ucDoctorIdsMap = doctorVOList.stream().collect(Collectors.toMap(DoctorVO::getId, DoctorVO::getUcUserId));

        if(MapUtil.isEmpty(ucDoctorIdsMap)){
            return MapUtil.empty();
        }

        LambdaQueryWrapper<PrescriptionEntity> queryWrapper = Wrappers.<PrescriptionEntity>lambdaQuery()
                .eq(PrescriptionEntity::getSourceType, PrescriptionSourceTypeEnum.COOPERATION.getValue())
                .in(PrescriptionEntity::getSourceUcId, ucDoctorIdsMap.values())
                .eq(PrescriptionEntity::getUseState, PrescriptionUseStateEnum.USED.getCode())
                .eq(PrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .select(PrescriptionEntity::getSourceUcId, PrescriptionEntity::getId);
        List<PrescriptionEntity> list = prescriptionService.list(queryWrapper);
        Map<Long, Integer> finalResult = list.stream().collect(Collectors.groupingBy(PrescriptionEntity::getSourceUcId, Collectors.collectingAndThen(Collectors.toList(), List::size)));

        ucDoctorIdsMap.forEach((k, v) -> {
            doctorIdMap.put(k, finalResult.getOrDefault(v, 0));
        });
        return doctorIdMap;
    }

    @Override
    public Integer getRecomStatus(Long recomId) {
        MedicationRecom recom = this.getOne(Wrappers.<MedicationRecom>lambdaQuery().eq(MedicationRecom::getId, recomId));
        if (recom != null) {
            if (YesNoEnum.isYes(recom.getInvalid())) {
                return PrescriptionConstant.EVENT_RECOM_CANCEL;
            } else if (recom.getExpireAt().before(new Date())) {
                return PrescriptionConstant.EVENT_RECOM_INVALID;
            } else {
                return -1;
            }
        }
        return -1;
    }

    @Override
    public List<Long> filterInvalidRecommend(List<Long> recomIds) {
        if (CollectionUtil.isEmpty(recomIds)) {
            return Collections.emptyList();
        }
        // 状态为作废  或者  过期时间小于当前时间且状态为未购买或者已取消
        List<MedicationRecom> medicationRecoms = this.listByIds(recomIds);
        List<Long> invalidRecomIds = new ArrayList<>();
        Date now = new Date();
        if (CollectionUtil.isNotEmpty(medicationRecoms)) {
            medicationRecoms.forEach(recom -> {
                if (YesNoEnum.isYes(recom.getInvalid())) {
                    invalidRecomIds.add(recom.getId());
                }
                if (recom.getExpireAt().before(now) && (Objects.equals(recom.getStatus(), MedicationRecom.STATUS_NO_BUY)
                        || Objects.equals(recom.getStatus(), MedicationRecom.STATUS_CANCEL))) {
                    invalidRecomIds.add(recom.getId());
                }
            });
            return invalidRecomIds;
        }
        return Collections.emptyList();
    }

    @Override
    public List<MedicationRecom> getByDateListAndUcPatientId(Long ucPatientId, Long ucDoctorId, List<String> dateList) {
        return this.baseMapper.getByDateListAndUcPatientId(ucPatientId, ucDoctorId, dateList);
    }


    @Override
    public RecomDetailDTO getRecomDetailsByInstanceSn(Set<String> instanceSnList) {
        if (CollUtil.isEmpty(instanceSnList)) {
            return new RecomDetailDTO();
        }
        // 1.根据处方编号查询处方id
        List<MedicationRecom> medicationRecomList = list(Wrappers.<MedicationRecom>lambdaQuery().in(MedicationRecom::getSerialNumber, instanceSnList));
        if (CollUtil.isEmpty(medicationRecomList)) {
            log.info("根据处方编号未获取到处方主表信息,参数为:{}", JSONUtil.toJsonStr(instanceSnList));
            return new RecomDetailDTO();
        }
        // 2.查询详情表
        Map<Long, MedicationRecom> idMedicationRecomMap = medicationRecomList.stream().collect(Collectors.toMap(MedicationRecom::getId, dto -> dto, (v1, v2) -> v1));
        Map<Long, List<MedicationRecomDetail>> recommendIdRecomDetailListMap = medicationRecomDetailDao.getRecomDetails(idMedicationRecomMap.keySet());
        // 3.组装返回值
        Map<String, List<MedicationRecomDetail>> resultMap = Maps.newHashMapWithExpectedSize(recommendIdRecomDetailListMap.size());
        recommendIdRecomDetailListMap.forEach((recommendId, medicationRecomDetails) -> {
            if (!recommendIdRecomDetailListMap.containsKey(recommendId)) {
                return;
            }
            MedicationRecom medicationRecom = idMedicationRecomMap.get(recommendId);
            // 设置处方名称,目前仅有协定方是有处方名称的
            if (StrUtil.isNotBlank(medicationRecom.getRecomName()) && ObjectUtil.equals(medicationRecom.getRecomType(), MedicationRecom.RECOM_TYPE_CHINESE)) {
                medicationRecomDetails.forEach(medicationRecomDetail -> medicationRecomDetail.setRecomName(medicationRecom.getRecomName()));
            }
            resultMap.put(medicationRecom.getSerialNumber(), medicationRecomDetails);
        });
        Map<String, MedicationRecom> recommendSnMedicationRecomMap = medicationRecomList.stream().collect(Collectors.toMap(MedicationRecom::getSerialNumber, dto -> dto, (v1, v2) -> v1));
        return RecomDetailDTO.builder()
                .instanceSnRecomMap(recommendSnMedicationRecomMap)
                .instanceSnRecomDetailMap(resultMap)
                .build();
    }

    @Override
    public Map<String, String> activityInfoWithRecom(QueryRecommendDetailRequest queryRecommendDetailRequest) {
        List<RecomActivityInfoVO> recomActivityInfoByRecomIds = Lists.newArrayList();
        if (CollUtil.isNotEmpty(queryRecommendDetailRequest.getPrescriptionIds())) {
            recomActivityInfoByRecomIds.addAll(drMedicationRecomMapper.getRecomActivityInfoByRecomIds(Lists.newArrayList(queryRecommendDetailRequest.getPrescriptionIds())));
        }
        if (CollUtil.isNotEmpty(queryRecommendDetailRequest.getSerialNumbers())) {
            recomActivityInfoByRecomIds.addAll(drMedicationRecomMapper.queryRecomActivityInfoBySerialNumbers(queryRecommendDetailRequest.getSerialNumbers()));
        }
        return recomActivityInfoByRecomIds.stream().map(this::settingActivityFlagDesc)
                .collect(Collectors.toMap(RecomActivityInfoVO::getSerialNumber, RecomActivityInfoVO::getActivityFlagDesc, (v1, v2) -> v1));
    }

    @Override
    public List<MedicationRecommendDTO> selectConsultSetCancelCure(LocalDateTime createTime) {
        log.info("需求跟踪查询患者问诊后开具处方无复诊日期createTime:{}", createTime);
        if (Objects.isNull(createTime)){
            return new ArrayList<>();
        }
        Date startDate = DateTimeUtil.getLocalDateDayStartConvertToDate(createTime.toLocalDate());
        Date endDate = DateTimeUtil.getLocalDateDayEndConvertToDate(createTime.toLocalDate());
        List<MedicationRecom> medicationRecomList = drMedicationRecomMapper.selectConsultSetCancelCure(startDate,endDate);
        if (CollectionUtils.isEmpty(medicationRecomList)){
            return new ArrayList<>();
        }
        return medicationRecomList.stream().map(x -> BeanUtil.toBean(x, MedicationRecommendDTO.class)).collect(Collectors.toList());
    }

    @Override
    public MedicationRecommendDTO selectMedicationRecommendRecently(Long ucPatientId, Long ucDoctorId) {
        log.info("根据医患信息查询最后一次开方ucPatientId:{} ucDoctorId:{}", ucPatientId, ucDoctorId);
        MedicationRecom medicationRecom = getLastMedicationRecomByUcDoctorPatientId(ucDoctorId, ucPatientId);
        if (Objects.isNull(medicationRecom)){
            return null;
        }
        return BeanUtil.toBean(medicationRecom, MedicationRecommendDTO.class);
    }

    @Override
    public List<MedicationRecomDrugCycleVO> getMedicationDrugCycleBySerialNumbers(List<String> serialNumbers) {
        log.info("根据处方笺编号查询用药周期等信息serialNumbers:{}", serialNumbers);
        List<MedicationRecomDrugCycleVO> medicationDrugCycleBySerialNumbers = drMedicationRecomMapper.getMedicationDrugCycleBySerialNumbers(serialNumbers);
        if (CollectionUtils.isEmpty(medicationDrugCycleBySerialNumbers)) {
            return new ArrayList<>();
        }

        for (MedicationRecomDrugCycleVO vo : medicationDrugCycleBySerialNumbers) {
            if (Objects.equals(vo.getRecomType(),RecomTypeEnum.RECOM_TYPE_CHINESE.getValue())&&Objects.nonNull(vo.getUsageDosage())){
                PrescriptionBusinessRelation.UsageDosage request = JSON.parseObject(vo.getUsageDosage(), PrescriptionBusinessRelation.UsageDosage.class);
                if (Objects.nonNull(request)&&Objects.nonNull(request.getCycle())&&Objects.nonNull(request.getCycleUnit())){
                    Double drugCycle = RecomBizUtil.getDrugCycle(request.getCycle(), request.getCycleUnit());
                    if (Objects.nonNull(drugCycle)){
                        vo.setDrugCycleResult(drugCycle);
                    }
                }
            }
            if (Objects.equals(vo.getRecomType(),RecomTypeEnum.RECOM_TYPE_WESTERN.getValue())
                    &&Objects.nonNull(vo.getDrugCycle())
                    &&Objects.nonNull(vo.getDrugCycleUnit())){
                Double drugCycle = RecomBizUtil.getDrugCycle(vo.getDrugCycle(), vo.getDrugCycleUnit());
                if (Objects.nonNull(drugCycle)){
                    vo.setDrugCycleResult(drugCycle);
                }
            }
        }
        return medicationDrugCycleBySerialNumbers;
    }

    @Override
    public void updatePatientIdBySerialNumbers(List<String> serialNumbers, Long patientId, Long ucPatientId, Long consultId, Long patientProfileId) {
        log.info("修改处方实例患者id,serialNumbers:{}, patientId:{}, ucPatientId:{}, consultId:{}", serialNumbers, patientId, ucPatientId, consultId);
        this.update(Wrappers.<MedicationRecom>lambdaUpdate()
                .in(MedicationRecom::getSerialNumber, serialNumbers)
                .set(patientProfileId != null, MedicationRecom::getPatientProfileId, patientProfileId)
                .set(MedicationRecom::getPatientId, patientId)
                .set(MedicationRecom::getUcPatientId, ucPatientId)
                .set(ObjectUtil.isNotNull(consultId), MedicationRecom::getSessionId, consultId)
                .set(MedicationRecom::getChangedAt, DateUtil.getCurrentDate())
        );
    }


    @Override
    public MedicationRecom getBySerialNumber(String serialNumber) {
        if (StrUtil.isEmpty(serialNumber)) {
            return null;
        }
        return this.getOne(Wrappers.<MedicationRecom>lambdaQuery().eq(MedicationRecom::getSerialNumber, serialNumber));
    }

    @Override
    public List<DoctorDiagnosisInfoVO> getHistoryDiagnosisRecord(Long doctorId, Integer medicationType, String queryTime) {
        if (Objects.isNull(doctorId) || StrUtil.isBlank(queryTime)) {
            return Lists.newArrayList();
        }
        return this.baseMapper.getHistoryDiagnosisRecord(doctorId, medicationType, queryTime);
    }

    @Override
    public MedicationRecom getLastRecomIdByUcPatientId(Long ucPatientId) {
        return drMedicationRecomMapper.getLastRecomIdByUcPatientId(ucPatientId);
    }
}