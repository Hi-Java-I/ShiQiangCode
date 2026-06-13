package com.naiterui.ehp.bs.cms.modules.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DosageTypeEnum;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.mybatis.utils.DataDesensitizationUtils;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.vo.ContainHealthOrderVO;
import com.drstrong.health.order.remote.api.order.Order2CmsRemoteApi;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.b2c.RecommendSkuBO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bs.cms.common.constants.*;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.BigDecimalUtil;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.mall.service.impl.MallProductServicePlus;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.OrderMapper;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderMallVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderVO;
import com.naiterui.ehp.bs.cms.modules.recommend.bo.RecomSignStatusBO;
import com.naiterui.ehp.bs.cms.modules.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.cms.modules.recommend.constant.RecomSignConstant;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.*;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.IRecomFeignClient;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.pro.IRecommendFeignClientPro;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.*;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IMedicationRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.*;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.excel.MedicationRecomExcel;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineCode;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.user.entity.Pharmacist;
import com.naiterui.ehp.bs.cms.modules.user.mapper.PharmacistMapper;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Sku;
import com.naiterui.ehp.bs.cms.modules.wms.mapper.SkuMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MedicationRecomServiceImpl extends ServiceImpl<MedicationRecomMapper, MedicationRecom> implements IMedicationRecomService {

    private static final String IDENTITY_REDISKEY = CacheConstants.REDIS_PREFIX + "medicationrecom_identity_";
    @Value("${ehp.domain.img}")
    private String imgDomain;
    @Autowired
    private PharmacistMapper pharmacistMapper;
    @Autowired
    private RecomAuditLogMapper recomAuditLogMapper;
    @Autowired
    private RecommPrescriptionMapper recommPrescriptionMapper;
    @Autowired
    private MedicationRecomDetailMapper medicationRecomDetailMapper;
    @Autowired
    private HealthPrescriptionDetailMapper healthPrescriptionDetailMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private SkuMapper skuMapper;
    @Autowired
    private IRecomFeignClient recomFeignClient;
    @Autowired
    private Order2CmsRemoteApi order2CmsRemoteApi;
    @Autowired
    private MedicationRecomInfoMapper medicationRecomInfoMapper;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Value("${mybatis-plugin.encrypt.encryptKey}")
    private String encryptKey;

    @Autowired
    private MallProductServicePlus mallProductServicePlus;

    @Resource
    private IRecommendFeignClientPro recommendFeignClientPro;

    @Override
    public PageVO<MedicationRecomVO> queryPage(PageParamsVO pageParamsVO, MedicationRecomVO medicationRecom) throws BusinessException {
        //默认倒序
        if(pageParamsVO.getOrderByField() == null){
            pageParamsVO.setOrderByField("createdAt");
            pageParamsVO.setOrderBy("desc");
        }
        // TODO
        QueryWrapper<MedicationRecomVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, medicationRecom);
        if(entityWrapper.isEmptyOfWhere()){
           throw new BusinessException("请至少选择一个筛选项");
        }
        Page<MedicationRecomVO> page = this.recomAuditLogMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        buildRecomSignStatus(page.getRecords());
        return PageVO.toPageVo(page);
    }

    @Override
    public void export(PageParamsVO pageParamsVO, MedicationRecomVO recom, HttpServletResponse response) throws Exception {
        //默认倒序
        if(pageParamsVO.getOrderByField() == null){
            pageParamsVO.setOrderByField("createdAt");
            pageParamsVO.setOrderBy("desc");
        }
        // TODO
        QueryWrapper<MedicationRecomVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, recom);
        if(entityWrapper.isEmptyOfWhere()){
            throw new BusinessException("请至少选择一个筛选项");
        }
        List<MedicationRecomVO> medicationRecomVOS = this.recomAuditLogMapper.getNoPage(entityWrapper);
        buildRecomSignStatus(medicationRecomVOS);
        List<MedicationRecomExcel> result = medicationRecomVOS.stream().map(m -> {
            MedicationRecomExcel medicationRecomExcel = new MedicationRecomExcel();
            BeanUtils.copyProperties(m, medicationRecomExcel);
            medicationRecomExcel.setRecomTypeName(RecomTypeEnum.getNameByCode(m.getRecomType()));
            medicationRecomExcel.setStatusName(CheckStatusEnum.getNameByCode(m.getStatus()));
            medicationRecomExcel.setSignStatusName(SignStatusEnum.getNameByCode(m.getSignStatus()));
            medicationRecomExcel.setRecomStatusName(RecomStatusEnum.getNameByCode(m.getRecomStatus()));
            medicationRecomExcel.setInvalidName(InvalidEnum.getNameByCode(m.getInvalid()));
            medicationRecomExcel.setAgencyName(AgencyNewContant.getNameByCode(m.getAgencyId(),m.getCreatedAt()));
            return medicationRecomExcel;
        }).collect(Collectors.toList());
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("处方列表明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), MedicationRecomExcel.class).sheet("处方列表导出明细").doWrite(result);
    }
    
    @Override
    public PageVO<MedicationRecomVO> queryIncludedPage(PageParamsVO pageParamsVO, MedicationRecomVO medicationRecom) {
        //默认倒序
        if(pageParamsVO.getOrderByField() == null){
            pageParamsVO.setOrderByField("createdAt");
            pageParamsVO.setOrderBy("desc");
        }
        QueryWrapper<MedicationRecomVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, medicationRecom);
        entityWrapper.eq("a.status", 1);
        Page<MedicationRecomVO> page = this.recomAuditLogMapper.getIncludedPage(pageParamsVO.getPage(), entityWrapper);
        //处方优化版本处理诊断备注
        List<MedicationRecomVO> records = page.getRecords();
        if(CollectionUtils.isNotEmpty(records)){
            List<Long> recomList = records.stream().map(MedicationRecomVO::getRecomId).collect(Collectors.toList());
            //获取诊断及备注
            List<DiagnosisRecomVO>list=this.recomAuditLogMapper.getDiagnosisInfo(recomList);
            //设置相同处方的诊断及备注
            for (MedicationRecomVO record : records) {
                List<DiagnosisRecomVO> recomVOList = new ArrayList<>();
                for (DiagnosisRecomVO diagnosisRecomVO : list) {
                    if(record.getRecomId().equals(diagnosisRecomVO.getRecommendId())){
                        recomVOList.add(diagnosisRecomVO);
                    }
                }
                record.setDiagnosisInfoList(recomVOList);
            }
        }
        return PageVO.toPageVo(page);
    }
    /**
     * 健康辅助方列表
     * @param pageParamsVO
     * @param medicationRecom
     *
     * @return
     */
    @Override
    public PageVO<MedicationRecomVO> queryHealthPage(PageParamsVO pageParamsVO, MedicationRecomVO medicationRecom) {
        //默认倒序
        if(pageParamsVO.getOrderByField() == null){
            pageParamsVO.setOrderByField("createdAt");
            pageParamsVO.setOrderBy("desc");
        }
        medicationRecom.setQueryByHealth(Boolean.TRUE);
        QueryWrapper<MedicationRecomVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, medicationRecom);
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecom.getDoctorId()), "a.doctor_id", medicationRecom.getDoctorId());
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecom.getPatientId()), "a.patient_id", medicationRecom.getPatientId());
        entityWrapper.ne("a.patient_id",0);
        Page<MedicationRecomVO> page = this.recomAuditLogMapper.getHealthPage(pageParamsVO.getPage(), entityWrapper);
        if (Objects.nonNull(page) && CollectionUtils.isNotEmpty(page.getRecords())) {
            page.getRecords().forEach(i -> {
                if (Objects.nonNull(i.getAgencyId())) {
                    i.setAgencyName(AgencyNewContant.getNameByCode(i.getAgencyId(), i.getCreatedAt()));
                }
            });
            if (Objects.equals(Boolean.TRUE, medicationRecom.getQueryByHealth()) && Objects.nonNull(medicationRecom.getStatus())) {
                // 查全部为空;0-未支付;1-全部购买;2-已下单;3-部分购买;4-已取消;5-已删除;6-作废;7-过期
                if (ObjectUtil.equals(medicationRecom.getStatus(), 0)
                        || ObjectUtil.equals(medicationRecom.getStatus(), 2)
                        || ObjectUtil.equals(medicationRecom.getStatus(), 4)
                        || ObjectUtil.equals(medicationRecom.getStatus(), 5)) {
                    // 排除作废和失效(过期)状态
                    List<MedicationRecomVO> list = page.getRecords().stream()
                            .filter(m -> ObjectUtil.equals(m.getExpireStatus(), 0)).collect(Collectors.toList());
                    page.setRecords(list);
                    page.setTotal(list.size());
                }
            }
        }
        return PageVO.toPageVo(page);
    }

    @Override
    public MedicationRecomDetailVO queryDetail(Long recomId) {
        MedicationRecomDetailVO detailVO = this.recomAuditLogMapper.getDetail(recomId);
        //配置诊断相关消息
        List<Long> ids = new ArrayList<>(1);
        ids.add(recomId);
        List<DiagnosisRecomVO> diagnosisInfo = this.recomAuditLogMapper.getDiagnosisInfo(ids);
        detailVO.setDiagnosisInfoList(diagnosisInfo);
        if (detailVO.getRecomType()==1) {
            // 查询药品列表
            Map<String, Object> recomDetailParam = new HashMap<>();
            recomDetailParam.put("recommend_id", recomId);
            recomDetailParam.put("prescription_type", 0);
            List<MedicationRecomDetail> skuDetails = medicationRecomDetailMapper.selectByMap(recomDetailParam);
/*            List<Long> skuIds = skuDetails.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toList());
            List<Sku> skuList = skuMapper.selectBatchIds(skuIds);
            Map<Long, Sku> skuMap = skuList.stream().collect(Collectors.toMap(Sku::getId, s -> s));*/
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (MedicationRecomDetail sku : skuDetails) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder().skuId(sku.getSkuId()).quantity(1).build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .agencyId(AgencyContant.ALL_AGENCY.intValue())
                    .enableCompatibleOld(Boolean.TRUE)
                    .build();
            Map<Long, RecommendSkuBO> map = productBussinessRemoteApi.getRecommendSkuMap(recommendSkuRequest).getData();
            List<RecomSku> skus = Lists.newArrayList();
            for (MedicationRecomDetail skuDetail : skuDetails) {
                RecomSku recomSku = RecomSku.builder()
                        .skuId(skuDetail.getSkuId())
                        .skuNumber(map.get(skuDetail.getSkuId()) == null ? "" : map.get(skuDetail.getSkuId()).getSkuCode())
                        .name(map.get(skuDetail.getSkuId()) == null ? "" : map.get(skuDetail.getSkuId()).getName())
                        .quantity(skuDetail.getQuantity())
                        .quantityUnit(skuDetail.getQuantityUnit())
                        .remark(skuDetail.getBakup())
                        .build();
                if (skuDetail.getUsages().contains("隔日")) {
                    recomSku.setUsages(skuDetail.getUsages().replaceFirst("^\\d+", ""));
                } else {
                    recomSku.setUsages(skuDetail.getUsages());
                }
                skus.add(recomSku);
            }
            detailVO.setSkus(skus);
        } else {
            //查询中药材列表
            List<MedicineDetail> medicineDetails = getMedicineDetails(detailVO);
            detailVO.setMedicineDetails(medicineDetails);
            detailVO.setDosageTypeDesc(DosageTypeEnum.getNameByType(detailVO.getDosageType()));
            StringBuilder sb = getUsageStr(detailVO);
            detailVO.setUsage(sb.toString());
            if (ObjectUtil.equals(detailVO.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                detailVO.setMedicineDetail(StrUtil.EMPTY);
                detailVO.setMedicineDetails(Collections.emptyList());
                detailVO.setChineseDiagnosis(filterDiagnoses(diagnosisInfo, DiagnosisConstant.RECOM_TYPE_CN));
                detailVO.setWesternDiagnosis(filterDiagnoses(diagnosisInfo, DiagnosisConstant.RECOM_TYPE_DR));
            }
        }
        // 构建审核对象
        RecomAuditLog auditLog = this.recomAuditLogMapper.selectById(detailVO.getId());
        if(Objects.nonNull(auditLog)) {
            AuditInfoVO auditInfoVO = new AuditInfoVO();
            auditInfoVO.setStatus(auditLog.getStatus());
            if (!RecomAuditLog.AUDIT_STATUS_PENDING.equals(auditLog.getStatus())) {
                auditInfoVO.setAuditType(auditLog.getAuditType());
                auditInfoVO.setAuditUser(auditLog.getPharmacistName());
                auditInfoVO.setAuditTime(auditLog.getChangedAt());
                auditInfoVO.setRemark(auditLog.getRemark());
            }
            detailVO.setAudit(auditInfoVO);
        }

        // 文件列表
        Map<String, Object> recomFileParam = new HashMap<>();
        recomFileParam.put("recommend_id", recomId);
        List<RecommPrescription> files = this.recommPrescriptionMapper.selectByMap(recomFileParam);
        List<RecomFile> recomFiles = files.stream().map(f -> {
            switch (f.getType()) {
                case RecommPrescription.TYPE_UNSIGN:
                    return RecomFile.builder().name("(初始)处方单预览").url(imgDomain + f.getPrescriptionPhotoUrl()).createdTime(f.getCreatedAt()).build();

                case RecommPrescription.TYPE_DOCTOR_SIGN:
                    return RecomFile.builder().name("(医师已签名)处方单预览").url(imgDomain + f.getPrescriptionPhotoUrl()).createdTime(f.getCreatedAt()).build();

                case RecommPrescription.TYPE_PHARMACIST_SIGN:
                    return RecomFile.builder().name("(药师已签名)处方单预览").url(imgDomain + f.getPrescriptionPhotoUrl()).createdTime(f.getCreatedAt()).build();

                default:
                    return RecomFile.builder().name("处方单预览").url(imgDomain + f.getPrescriptionPhotoUrl()).createdTime(f.getCreatedAt()).build();
            }
        }).collect(Collectors.toList());
        detailVO.setFiles(recomFiles);

        Object pharmacistId = RedisUtil.valueOps().getObject(IDENTITY_REDISKEY + UserUtils.getUser().getId());
        if (pharmacistId != null) {
            Pharmacist pharmacist = pharmacistMapper.selectById((Long) pharmacistId);
            detailVO.setPharmacistName(pharmacist.getName());
        }
        detailVO.setAgencyName(AgencyNewContant.getNameByCode(detailVO.getAgencyId(),detailVO.getCreatedAt()));
        //签名记录
        buildSignRecord(detailVO);
        return detailVO;
    }

    private String filterDiagnoses(List<DiagnosisRecomVO> diagnosisInfo, Integer diagnosisType) {
        List<String> diagnoses = diagnosisInfo.stream()
                .filter(d -> ObjectUtil.equals(d.getDiagnosisType(), diagnosisType))
                .map(DiagnosisRecomVO::getDiagnosisName)
                .collect(Collectors.toList());
        return diagnoses.stream().collect(Collectors.joining(","));
    }

    @Override
    public MedicationRecomDetailVO queryincludedDetail(Long recomId, Integer instanceBusinessType) {
        if (0 == instanceBusinessType || null == instanceBusinessType) {
            MedicationRecomDetailVO detailVO = this.recomAuditLogMapper.getDetail(recomId);
            if (detailVO.getRecomType() == 1) {
                // 查询药品列表
                Map<String, Object> recomDetailParam = new HashMap<>();
                recomDetailParam.put("recommend_id", recomId);
                recomDetailParam.put("prescription_type", 0);
                List<MedicationRecomDetail> skuDetails = medicationRecomDetailMapper.selectByMap(recomDetailParam);
                Double saleAmount = skuDetails.stream().reduce(0.0, (x, y) -> x + (y.getQuantity() * y.getSalePrice()), Double::sum);
                detailVO.setAmount(BigDecimalUtil.F2Y(saleAmount.longValue()).setScale(0, RoundingMode.HALF_UP).doubleValue() * 100);
                List<Long> skuIds = skuDetails.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toList());
                List<Sku> skuList = skuMapper.selectBatchIds(skuIds);
                Map<Long, Sku> skuMap = skuList.stream().collect(Collectors.toMap(Sku::getId, s -> s));

                List<RecomSku> skus = skuDetails.stream()
                        .map(s -> RecomSku.builder()
                                .skuId(s.getSkuId())
                                .skuNumber(skuMap.get(s.getSkuId()) == null ? "" : skuMap.get(s.getSkuId()).getNumber())
                                .name(s.getRecomName())
                                .sale(s.getSalePrice())
                                .quantity(s.getQuantity())
                                .quantityUnit(s.getQuantityUnit())
                                .usages(s.getUsages())
                                .remark(s.getBakup())
                                .build())
                        .collect(Collectors.toList());
                detailVO.setSkus(skus);
            } else {
                //查询中药材列表
                List<MedicineDetail> medicineDetails = getMedicineDetails(detailVO);
                detailVO.setMedicineDetails(medicineDetails);
                detailVO.setDosageTypeDesc(DosageTypeEnum.getNameByType(detailVO.getDosageType()));
                StringBuilder sb = getUsageStr(detailVO);
                detailVO.setUsage(sb.toString());
                if (ObjectUtil.equals(detailVO.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                    detailVO.setMedicineDetail(StrUtil.EMPTY);
                    detailVO.setMedicineDetails(Collections.emptyList());
                }
                BigDecimal doctorSelfSetFee = recomFeignClient.getPrescriptionDoctorSelfSetFee(recomId).getData();
                detailVO.setAmount(detailVO.getAmount() + doctorSelfSetFee.doubleValue());
            }
            DrModifyPrescriptionRecomLogVO drModifyPrescriptionRecomLog = new DrModifyPrescriptionRecomLogVO();
            if (!StringUtils.isEmpty(detailVO.getPrescriptionSource()) && Integer.valueOf(1).equals(detailVO.getPrescriptionSource()) && Integer.valueOf(1).equals(detailVO.getIsModify())) {
                drModifyPrescriptionRecomLog = recomFeignClient.getDrModifyPrescriptionRecomLog(detailVO.getRecomId(), detailVO.getOriginRecom());
            }
            detailVO.setModifyRecomLog(drModifyPrescriptionRecomLog);
            return detailVO;
        } else {
            MedicationRecomDetailVO medicationRecomDetailVO = new MedicationRecomDetailVO();
            Map<Long, PrescriptionSimpleInstanceBO> instantIdMap = recommendFeignClientPro.getByInstantIds(Collections.singletonList(recomId));
            PrescriptionSimpleInstanceBO prescriptionSimpleInstanceBO = instantIdMap.get(recomId);
            if (null != prescriptionSimpleInstanceBO) {
                medicationRecomDetailVO.setPrescriptionName(prescriptionSimpleInstanceBO.getPrescriptionName());
                medicationRecomDetailVO.setNum(prescriptionSimpleInstanceBO.getPostNum());
                medicationRecomDetailVO.setAmount(new Double(String.valueOf(BigDecimalUtil.F2Y(prescriptionSimpleInstanceBO.getPrescriptionAmount()))));
                medicationRecomDetailVO.setDosageType(prescriptionSimpleInstanceBO.getDosageType());
                medicationRecomDetailVO.setDrugCycleDesc(prescriptionSimpleInstanceBO.getDosageCycle());
                medicationRecomDetailVO.setAdvice(prescriptionSimpleInstanceBO.getAdvice());
                medicationRecomDetailVO.setUsageDosage(prescriptionSimpleInstanceBO.getDosageDesc());
                medicationRecomDetailVO.setAdvice(prescriptionSimpleInstanceBO.getAdvice());
                medicationRecomDetailVO.setPharmacyRemark(prescriptionSimpleInstanceBO.getPharmacyRemark());
            }
            return medicationRecomDetailVO;
        }
    }

    /**
     * 健康辅助方明细
     * @param recomId
     * @return
     */
    @Override
    public HealthPrescriptionVO queryHealthDetail(Long recomId) {
        HealthPrescriptionVO detailVO = this.recomAuditLogMapper.getHealthDetail(recomId);
        // 查询药品列表
        Map<String, Object> recomDetailParam = new HashMap<>();
        recomDetailParam.put("prescription_id", recomId);
        List<HealthPrescriptionDetail> skuDetails = healthPrescriptionDetailMapper.selectByMap(recomDetailParam);
        List<RecomSku> skus = new ArrayList<>();
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (HealthPrescriptionDetail sku : skuDetails) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder().skuId(sku.getSkuId()).quantity(1).build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .agencyId(AgencyContant.ALL_AGENCY.intValue())
                    .enableCompatibleOld(Boolean.TRUE)
                    .build();
            Map<Long, RecommendSkuBO> map = productBussinessRemoteApi.getRecommendSkuMap(recommendSkuRequest).getData();
            skus = skuDetails.stream()
                    .map(s -> RecomSku.builder()
                            .skuId(s.getSkuId())
                            .skuNumber(map.get(s.getSkuId()) == null ? "" : map.get(s.getSkuId()).getSkuCode())
                            .name(s.getSkuName())
                            .quantity(s.getQuantity())
                            .build())
                    .collect(Collectors.toList());
        detailVO.setSkus(skus);
        // 文件列表
        Map<String, Object> recomFileParam = new HashMap<>();
        recomFileParam.put("recommend_id", recomId);
        List<RecommPrescription> files = this.recommPrescriptionMapper.selectByMap(recomFileParam);
        if (files != null) {
            List<RecomFile> recomFiles = files.stream().map(f -> {
                return RecomFile.builder().name("健康辅助方预览").url(imgDomain + f.getPrescriptionPhotoUrl()).build();
            }).collect(Collectors.toList());
            detailVO.setFiles(recomFiles);
        }
        //兼容三方商品订单
        if (detailVO.getProductType() == 0) {
            //自营辅助方订单
            List<Long> orders = orderMapper.getOrderByRecom(recomId);
            List<OrderVO> orderVOS = new ArrayList<>();
            for (Long orderId : orders) {
                OrderVO orderVO = orderMapper.getById(orderId);
                orderVOS.add(orderVO);
            }
            detailVO.setOrders(orderVOS);
        } else {
            //三方辅助方订单
            List<ContainHealthOrderVO> healthOrderVOS = order2CmsRemoteApi.getByHealthId(recomId).getData();
            List<OrderVO> orderVOS = new ArrayList<>();
            BigDecimal decimal = new BigDecimal(100);
            for (ContainHealthOrderVO healthOrderVO : healthOrderVOS) {
                OrderMallVO orderVO = new OrderMallVO();
                BeanUtil.copyProperties(healthOrderVO, orderVO);
                orderVO.setReceiver(healthOrderVO.getReceiverName());
                orderVO.setTotalAmount(healthOrderVO.getProductTotalAmount().multiply(decimal).intValue());
                orderVO.setRealPay(healthOrderVO.getPayTotalAmount().multiply(decimal).intValue());
                orderVO.setFreight(healthOrderVO.getDeliveryAmount().multiply(decimal).intValue());
                orderVO.setCreatedBy(healthOrderVO.getReceiverName());
                orderVO.setOrderStatus(null);
                orderVO.setOrderStatusDescribe(OrderStatusEnum.getNameByCode(healthOrderVO.getOrderSubStatus()));
                orderVOS.add(orderVO);
            }
            detailVO.setOrders(orderVOS);
        }
        detailVO.setAgencyName(AgencyNewContant.getNameByCode(detailVO.getAgencyId(),detailVO.getCreatedAt()));
        return detailVO;
    }

    @Override
    public StringBuilder getUsageStr(MedicationRecomDetailVO detailVO) {
        StringBuilder sb = new StringBuilder();
        UsageBO usage = JSONObject.parseObject(detailVO.getUsageDosage(), UsageBO.class);
        sb.append(usage.getMode() + usage.getUsageMethodRemark() + "；");
        sb.append(usage.getPostsNum() + "帖；");
        sb.append(usage.getTakeMode() + "；");
        sb.append(usage.getTakeTime() + usage.getUsageTimeRemark() + "。");
        return sb;
    }

    @Override
    public List<MedicineDetail> getMedicineDetails(MedicationRecomDetailVO detailVO) {
        List<MedicineDetail> medicineDetails = JSONObject.parseArray(detailVO.getMedicineDetail(), MedicineDetail.class);
        List<Long> ids = medicineDetails.stream().map(t -> t.getId()).collect(Collectors.toList());
//        List<MedicineCode> chineseMedicineCodes = recomAuditLogMapper.getChineseMedicineCodeByIds(ids);
//        Map<Long, String> codeMap = chineseMedicineCodes.stream().collect(Collectors.toMap(t -> t.getId(), t -> t.getCode()));

        //根据商城获取药材信息、计算价格
        mallProductServicePlus.convertChineseMedicineDetail(medicineDetails, detailVO.getDoctorId());

        for (MedicineDetail medicineDetail : medicineDetails) {
//            medicineDetail.setCode(codeMap.get(medicineDetail.getId()));
            medicineDetail.setGram(medicineDetail.getDecoctionGram());
            medicineDetail.setRealPay(medicineDetail.getPrice().multiply(new BigDecimal(detailVO.getPostsNum())));
        }
        return medicineDetails;
    }

    @Override
    public List<MedicineDetail> getMedicineDetailsOld(MedicationRecomDetailVO detailVO) {
        List<MedicineDetail> medicineDetails = JSONObject.parseArray(detailVO.getMedicineDetail(), MedicineDetail.class);
        List<Long> ids = medicineDetails.stream().map(t -> t.getId()).collect(Collectors.toList());
        List<MedicineCode> chineseMedicineCodes = recomAuditLogMapper.getChineseMedicineCodeByIds(ids);
        Map<Long, String> codeMap = chineseMedicineCodes.stream().collect(Collectors.toMap(t -> t.getId(), t -> t.getCode()));
        for (MedicineDetail medicineDetail : medicineDetails) {
            medicineDetail.setCode(codeMap.get(medicineDetail.getId()));
            medicineDetail.setGram(medicineDetail.getDecoctionGram());
            medicineDetail.setRealPay(medicineDetail.getPrice().multiply(new BigDecimal(detailVO.getPostsNum())));
        }
        return medicineDetails;
    }


    @Override
    public VerifyIdentityVO verifyIdentity(Long userId) {
        VerifyIdentityVO identityVO = new VerifyIdentityVO();
        Object object = RedisUtil.valueOps().getObject(IDENTITY_REDISKEY + userId);
        if (object == null) {
            identityVO.setStatus(VerifyIdentityVO.STATUS_NEED);
            identityVO.setList(pharmacistMapper.getAllSelect());
        } else {
            identityVO.setStatus(VerifyIdentityVO.STATUS_SUCCEED);
        }
        return identityVO;
    }

    @Override
    public void setIdentity(Long userId, Long pharmacistId, String idCard) throws BusinessException {
        Pharmacist pharmacist = pharmacistMapper.selectById(pharmacistId);
        if (!pharmacist.getCardNo().equalsIgnoreCase(idCard)) {
            throw new BusinessException("身份证号不正确，请检查后重新输入！");
        }
        this.recomFeignClient.signUserAdd(pharmacistId, pharmacist.getName(), pharmacist.getCardNo(), pharmacist.getPhone());
        RedisUtil.valueOps().setObject(IDENTITY_REDISKEY + userId, pharmacistId);

    }

    @Override
    public void audit(Long userId, Long recomId, Integer status, String remark, Integer force, String signPwd) throws BusinessException {
        if (status == 1 && (force != null && force == 0)) {
            Preconditions.checkArgument(!StringUtils.isEmpty(signPwd), "密码不能为空！");
        }
        Object pharmacistId = RedisUtil.valueOps().getObject(IDENTITY_REDISKEY + userId);
        if (pharmacistId == null) {
            throw new BusinessException("当前身份校验错误，请设置药师身份！");
        }
        this.recomFeignClient.audit(recomId, status, remark, (Long) pharmacistId, force, signPwd);
    }

    private QueryWrapper<MedicationRecomVO> buildEntityWrapper(PageParamsVO pageParamsVO, MedicationRecomVO medicationRecomVO) {
        QueryWrapper<MedicationRecomVO> entityWrapper = pageParamsVO.getEntityWrapper("a");
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getRecomId()), "a.recom_id", medicationRecomVO.getRecomId());
        entityWrapper.like(!StringUtils.isEmpty(medicationRecomVO.getDoctorName()), "a.doctor_name", medicationRecomVO.getDoctorName());
        entityWrapper.like(!StringUtils.isEmpty(medicationRecomVO.getPatientName()), "a.patient_name", medicationRecomVO.getPatientName());
        // cms 处方管理 - 健康辅助方,展示信息兼容
        if (Objects.equals(Boolean.TRUE, medicationRecomVO.getQueryByHealth()) && Objects.nonNull(medicationRecomVO.getStatus())) {
            // 查全部为空;0-未支付;1-全部购买;2-已下单;3-部分购买;4-已取消;5-已删除;6-作废;7-过期
            if (Objects.equals(medicationRecomVO.getStatus(), 6)) {
                entityWrapper.eq("a.invalid", 1);
            } else if (Objects.equals(medicationRecomVO.getStatus(), 7)) {
                entityWrapper.eq("a.status", 0).le("a.expire_at", new Date()).ne("a.invalid", 1);
            } else {
                entityWrapper.eq("a.status", medicationRecomVO.getStatus())
                        .ne("a.invalid", 1);
            }
        } else {
            entityWrapper.eq(medicationRecomVO.getStatus() != null, "a.status", medicationRecomVO.getStatus());
        }
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getSerialNumber()), "a.serial_number", medicationRecomVO.getSerialNumber());
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getDoctorPhone()), "d.encrypt_mobile", DataDesensitizationUtils.encrypt(medicationRecomVO.getDoctorPhone(),encryptKey));
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getPatientPhone()), "p.encrypt_mobile", DataDesensitizationUtils.encrypt(medicationRecomVO.getPatientPhone(),encryptKey));
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getRecomStatus()), "r.status", medicationRecomVO.getRecomStatus());
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getInvalid()), "r.invalid", medicationRecomVO.getInvalid());
        // 健康辅助方不走这个(默认是FALSE，健康辅助方是TRUE)
        if (!medicationRecomVO.getQueryByHealth()) {
            entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getDoctorId()), "r.doctor_id", medicationRecomVO.getDoctorId());
            entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getPatientId()), "r.patient_id", medicationRecomVO.getPatientId());
        }
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getRecomSource()), "r.recom_source", medicationRecomVO.getRecomSource());
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getPrescriptionSource()), "r.prescription_source", medicationRecomVO.getPrescriptionSource());
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getInvalid()), "r.invalid", medicationRecomVO.getInvalid());
        entityWrapper.eq(!StringUtils.isEmpty(medicationRecomVO.getIsModify()), "r.is_modify", medicationRecomVO.getIsModify());
        entityWrapper.like(!StringUtils.isEmpty(medicationRecomVO.getDiagnosis()), "r.diagnosis", medicationRecomVO.getDiagnosis());
        entityWrapper.eq(medicationRecomVO.getOriginRecom() != null, "r.origin_recom", medicationRecomVO.getOriginRecom());

        Integer signStatus =  medicationRecomVO.getSignStatus();
        if(signStatus != null){
            if(signStatus == RecomSignConstant.RECOM_SIGN_SUCCESS){
                entityWrapper.eq("r.force_recom", RecomSignConstant.RECOM_AUDIT_PASS);
            }else if(signStatus == RecomSignConstant.RECOM_SIGN_EXCEPTION){
                entityWrapper.eq("r.force_recom", RecomSignConstant.RECOM_FORCE_SEND);
                entityWrapper.eq("ri.doctor_sign_status", RecomSignConstant.RECOM_WAIT_AUDIT);
            } else {
                entityWrapper.eq("r.force_recom", RecomSignConstant.RECOM_FORCE_SEND);
                entityWrapper.eq("ri.doctor_sign_status", RecomSignConstant.RECOM_AUDIT_PASS);
            }
        }
        Integer recomType = medicationRecomVO.getRecomType();
        if (recomType!=null){
            if (recomType==2){
                entityWrapper.eq("r.recom_type", recomType);
            }else {
                entityWrapper.and(t->t.eq("r.recom_type", recomType).or().isNull("r.recom_type"));
            }
        }
        Integer agencyId = medicationRecomVO.getAgencyId();
        if(agencyId != null){
            //海南互联网医院
            if(AgencyContant.HAINAN_AGENCY.equals(agencyId)){
                entityWrapper.eq("cr.id",agencyId);
            }else if(AgencyContant.TONGLU_AGENCY.equals(agencyId)){
                entityWrapper.eq("cr.id",agencyId);
            }
        }

        // 是否判定：0-未判定  1-已判定
        Integer determineStatus = medicationRecomVO.getDetermineStatus();
        if (determineStatus != null) {
            if (determineStatus == 1) {
                entityWrapper.gt("pe.final_result", 0);
            }
            if (determineStatus == 0) {
                entityWrapper.and(t->t.eq("pe.final_result", 0).or().isNull("pe.final_result"));
            }
        }

        // 判定方式：0-系统判定 1-人工判定 -1为未判定
        Integer determineType = medicationRecomVO.getDetermineType();
        if (determineType != null) {
            if (determineType == 0) {
                // 为0时系统判定  pe.system_result > 0
                entityWrapper.gt("pe.system_result", 0);
            }
            if (determineType == 1) {
                // 为1时人工判定   pe.manual_result > 0
                entityWrapper.gt("pe.manual_result", 0);
            }
            if (determineType == -1) {
                // 为-1时未判定   pe.id is null
                entityWrapper.isNull("pe.id");
            }
        }

        // 判定状态：2-治愈 3-失访 4-无效 5-有效
        Integer effectivenessResult = medicationRecomVO.getEffectivenessResult();
        if (effectivenessResult != null) {
            entityWrapper.eq("pe.final_result", effectivenessResult);
        }
        //是否协定方查询
        Boolean isXdf = medicationRecomVO.getIsXdf();
        if (ObjectUtil.isNotNull(isXdf)) {
            Integer value = PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue();
            if (BooleanUtil.isTrue(isXdf)) {
                entityWrapper.eq("ir.instance_business_type", value);
            } else {
                entityWrapper.ne("ir.instance_business_type", value);
            }
        }
        return entityWrapper;
    }

    private void buildRecomSignStatus(List<MedicationRecomVO> medicationRecomVOS) {
        //处方签名状态
        if(CollectionUtils.isNotEmpty(medicationRecomVOS)){
            List<Long> recomIds = medicationRecomVOS.stream().map(MedicationRecomVO::getRecomId).collect(Collectors.toList());
            List<RecomSignStatusBO> recomSignStatusList = medicationRecomInfoMapper.getRecomSingStatusByIds(recomIds);
            Map<Long, RecomSignStatusBO> signStatusMap = recomSignStatusList.stream().collect(Collectors.toMap(RecomSignStatusBO::getRecomId, m -> m));
            medicationRecomVOS.forEach(m -> {
                m.setSignStatus(RecomSignConstant.RECOM_SIGN_SUCCESS);
                RecomSignStatusBO signStatus = signStatusMap.get(m.getRecomId());
                if (signStatus != null && signStatus.getForceRecom() == RecomSignConstant.RECOM_FORCE_SEND) {
                    if (signStatus.getDoctorSignStatus() == RecomSignConstant.RECOM_WAIT_AUDIT) {
                        m.setSignStatus(RecomSignConstant.RECOM_SIGN_EXCEPTION);
                    } else if (signStatus.getDoctorSignStatus() == RecomSignConstant.RECOM_AUDIT_PASS) {
                        m.setSignStatus(RecomSignConstant.RECOM_SIGN_RETRY);
                    }
                }
                if (Objects.nonNull(m.getAgencyId())){
                    m.setAgencyName(AgencyNewContant.getNameByCode(m.getAgencyId(),m.getCreatedAt()));
                }
            });
        }
    }
    private void buildSignRecord(MedicationRecomDetailVO detailVO) {
        List<MedicationRecomSignRecordVO> signRecordVOS = new ArrayList<>();
        MedicationRecomSignRecordVO signRecordVO = new MedicationRecomSignRecordVO();
        if(detailVO.getForceStatus() == RecomSignConstant.RECOM_FORCE_SEND){
            signRecordVO.setSignStatus(RecomSignConstant.RECOM_SIGN_EXCEPTION);
            signRecordVO.setSignRemedyStatus(RecomSignConstant.RECOM_WAIT_RETRY_SIGN);
            signRecordVOS.add(signRecordVO);
            if(detailVO.getFiles().size() > 1){
                //处方pdf文件大于1，已补签
                signRecordVO = new MedicationRecomSignRecordVO();
                signRecordVO.setSignStatus(RecomSignConstant.RECOM_SIGN_RETRY);
                signRecordVO.setSignRemedyStatus(RecomSignConstant.RECOM_ALREADY_RETRY_SIGN);
                signRecordVO.setSignTime(Optional.ofNullable(detailVO.getFiles().get(1).getCreatedTime()).orElse(DateUtil.getCurrentDate()));
                signRecordVOS.add(signRecordVO);
            }
        } else {
            signRecordVO.setSignStatus(RecomSignConstant.RECOM_SIGN_SUCCESS);
            signRecordVO.setSignTime(detailVO.getAudit().getAuditTime());
            signRecordVOS.add(signRecordVO);
        }
        detailVO.setSignRecordList(signRecordVOS);
    }
}
