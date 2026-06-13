package com.naiterui.ehp.bs.cms.modules.recommend.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.model.request.PrescriptionDeniedEventRequest;
import com.drstrong.health.common.constant.PrescriptionRecommendConstant;
import com.drstrong.health.common.dto.prescription.PrescriptionRecomAuditDTO;
import com.drstrong.health.common.dto.prescription.PrescriptionRecomUsageBO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.workOrder.business.PrescriptionRecomDeniedCompleteMqMsg;
import com.drstrong.health.common.request.QueryRecommendPrescriptionSortReq;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.AssociationDetailVo;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.order.constants.constant.AgencyConstant;
import com.drstrong.health.product.model.dto.medicine.MedicineUsageDTO;
import com.drstrong.health.product.model.dto.product.GenerateCombinedProductCodeDTO;
import com.drstrong.health.product.model.dto.product.RecommendedPackageVO;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.enums.UpOffEnum;
import com.drstrong.health.product.model.request.chinese.ChineseManagerSkuRequest;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.model.request.sku.QueryPrescriptionRecommendPolicyResponse;
import com.drstrong.health.product.model.request.sku.SaveOrUpdatePrescriptionRecommendPolicyRequest;
import com.drstrong.health.product.model.response.category.v4.FrontCategoryVO;
import com.drstrong.health.product.model.response.chinese.ChineseManagerSkuVO;
import com.drstrong.health.product.model.response.medicine.MedicineUsageDetailVO;
import com.drstrong.health.product.model.response.product.v3.AgreementSkuInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.api.category.CategoryFacade;
import com.drstrong.health.product.remote.api.incentive.IncentiveManageRemoteApi;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.model.ChineseMedicineDTO;
import com.drstrong.health.product.remote.model.SkuChineseAgencyDTO;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum;
import com.drstrong.health.third.party.model.letao.request.MessageSendBatchRequest;
import com.drstrong.health.user.dto.request.UserDoctorSearchRequest;
import com.drstrong.health.user.vo.BsUserDoctorVO;
import com.drstrong.health.ware.model.response.SkuCanStockResponse;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.b2c.RecommendSkuBO;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.AgencyEnum;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.constants.ChineseConstant;
import com.naiterui.ehp.bs.cms.common.constants.RecomTypeEnum;
import com.naiterui.ehp.bs.cms.common.constants.*;
import com.naiterui.ehp.bs.cms.common.enums.OperateTypeEnum;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.BeanValidatorUtil;
import com.naiterui.ehp.bs.cms.common.utils.BigDecimalUtil;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.activity.excel.ExcelCellWidthStyleStrategy;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityReleationInfoVO;
import com.naiterui.ehp.bs.cms.modules.agency.service.AgencyService;
import com.naiterui.ehp.bs.cms.modules.agency.vo.AgencyVO;
import com.naiterui.ehp.bs.cms.modules.baseSales.constants.BaseSalesConstant;
import com.naiterui.ehp.bs.cms.modules.bigData.entity.AdsHuihuiRecomEffectDayStat;
import com.naiterui.ehp.bs.cms.modules.bigData.entity.AdsHuihuiRecomEffectDayStatExtra;
import com.naiterui.ehp.bs.cms.modules.bigData.service.BigDataService;
import com.naiterui.ehp.bs.cms.modules.chinese.feign.IB2cFeignClient;
import com.naiterui.ehp.bs.cms.modules.chinese.feign.ICustomPrescriptionFeignClient;
import com.naiterui.ehp.bs.cms.modules.handle.MqMessageHandler;
import com.naiterui.ehp.bs.cms.modules.healthmall.product.remote.plus.ProductRemotePlus;
import com.naiterui.ehp.bs.cms.modules.prescription.feign.IPrescriptionFeignClient;
import com.naiterui.ehp.bs.cms.modules.recommend.bo.PrescriptionRecomAuditBO;
import com.naiterui.ehp.bs.cms.modules.recommend.bo.PrescriptionRecomAuditDataBO;
import com.naiterui.ehp.bs.cms.modules.recommend.constant.PrescriptionRecomConstant;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.*;
import com.naiterui.ehp.bs.cms.modules.recommend.feign.pro.*;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.*;
import com.naiterui.ehp.bs.cms.modules.recommend.request.BatchInvalidRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.request.PrescriptionRecomLogicDeleteRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.request.UpdateEffectiveRateRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IChineseMedicineConflictService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionOperationLogService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomEffectiveService;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.*;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.excel.ComplexHeadStylesBO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.excel.HeadStyleWriteHandler;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.excel.PrescriptionRecomAuditResultExcelVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.*;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DoctorVO;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Service
@Slf4j
public class PrescriptionRecomServiceImpl extends ServiceImpl<PrescriptionRecomMapper, PrescriptionRecom> implements IPrescriptionRecomService {

    private final String ZQ = "周期：";
    private final Long SAFE_SLEEP = 1000L;

    private final String[] SOURCE = new String[]{"", "平台", "医生"};
    private final String[] AGENCY_NAME = new String[]{"桐庐与海南医院", "海南医院", "桐庐医院"};

    @Value("${strong.storage.config.domain}")
    private String qiniuDomain;

    @Value("${agreement.category.id:52}")
    private Long agreementCategoryId;

    @Autowired
    private PrescriptionRecomMapper prescriptionRecomMapper;
    @Autowired
    private PrescriptionRecomDetailMapper prescriptionRecomDetailMapper;
    @Autowired
    private PrescriptionRecomDiagnosisMapper prescriptionRecomDiagnosisMapper;
    @Autowired
    private ICustomPrescriptionFeignClient customPrescriptionFeignClient;
    @Autowired
    private IChineseMedicineConflictService chineseMedicineConflictService;
    @Autowired
    private IPrescriptionRecomEffectiveService prescriptionRecomEffectiveService;
    @Autowired
    private IDoctorService doctorService;
    @Autowired
    private PrescriptionRecomHistoryMapper prescriptionRecomHistoryMapper;
    @Autowired
    private PrescriptionRecomDetailHistoryMapper prescriptionRecomDetailHistoryMapper;
    @Autowired
    private PrescriptionRecomDiagnosisHistoryMapper prescriptionRecomDiagnosisHistoryMapper;
    @Autowired
    private ProductRemotePlus productRemotePlus;
    @Resource
    private AgencyService agencyService;
    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private IB2cFeignClient b2cFeignClient;

    @Autowired
    private BigDataService bigDataService;

    @Resource
    private IPrescriptionOperationLogService prescriptionOperationLogService;

    @Resource
    private IPrescriptionFeignClient prescriptionFeignClient;

    @Resource
    private IRecommendFeignClientPro recommendFeignClientPro;

    @Resource
    private UserRemoteApiPlus userRemoteApiPlus;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private StockManageRemoteApiPlus stockManageRemoteApiPlus;

    @Resource
    private LetaoMessageRemoteApiPlus letaoMessageRemoteApiPlus;

    @Resource
    private WorkSendEventRemoteApiPlus workSendEventRemoteApiPlus;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Value("${health.cms.send.event.topic}")
    private String workOrderEventTopic;

    @Value("${rocketmq.prescription_recom.denied.complete.event.tag}")
    private String tagIdPrescriptionRecomDeniedComplete;

    @Resource
    IncentiveManageRemoteApi incentiveManageRemoteApi;

    @Resource
    private CategoryFacade categoryFacade;

    @Value("${recommend.diagnosis.limit:1000}")
    private Integer diagnosisLimit;

    @Value("${recommend.chinese.diagnosis.limit:1000}")
    private Integer chineseDiagnosisLimit;

    @Override
    public PageVO<PrescriptionRecomVO> list(PageParamsVO pageParamsVO, PrescriptionRecomQueryVO queryVO) {
        QueryWrapper<PrescriptionRecom> entityWrapper = buildPrescriptionRecomEntityWrapper(pageParamsVO, queryVO);
        Page<PrescriptionRecom> prescriptionRecomList = prescriptionRecomMapper.selectPrescriptionRecomList(pageParamsVO.getPage(), entityWrapper);
        List<PrescriptionRecomVO> list = new ArrayList<>();
        List<PrescriptionRecom> records = prescriptionRecomList.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return PageVO.toPageVo(list, prescriptionRecomList.getTotal(), pageParamsVO.getPageNo(), pageParamsVO.getPageSize());
        }
        List<Long> ids = records.stream().map(r -> r.getId()).collect(Collectors.toList());

        List<PrescriptionRecomDiagnosis> diagnosisList = prescriptionRecomDiagnosisMapper.selectByRecomIds(ids);
        Map<Long, List<Diagnosis>> diagnosesMap = new HashMap<>();
        for (PrescriptionRecomDiagnosis prescriptionRecomDiagnosis : diagnosisList) {
            Long prescriptionRecomId = prescriptionRecomDiagnosis.getPrescriptionRecomId();
            List<Diagnosis> diagnoses = diagnosesMap.get(prescriptionRecomId);
            if (diagnoses == null) {
                diagnoses = new ArrayList<>();
            }
            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setId(prescriptionRecomDiagnosis.getDiagnosisId());
            diagnosis.setName(prescriptionRecomDiagnosis.getDiagnosisName());
            diagnoses.add(diagnosis);
            diagnosesMap.put(prescriptionRecomId, diagnoses);
        }

        List<PrescriptionRecomDetail> detailList = prescriptionRecomDetailMapper.selectByRecomIds(ids);
        Map<Long, List<MedicineVO>> detailMap = new HashMap<>();
        for (PrescriptionRecomDetail detail : detailList) {
            Long prescriptionRecomId = detail.getPrescriptionRecomId();
            List<MedicineVO> voList = detailMap.get(prescriptionRecomId);
            if (voList == null) {
                voList = new ArrayList<>();
            }
            MedicineVO vo = new MedicineVO();
            vo.setMedicineId(detail.getMedicineId());
            vo.setMedicineCode(detail.getMedicineCode());
            vo.setMedicineName(detail.getMedicineName());
            vo.setMedicineGrams(detail.getMedicineGrams());
            vo.setEffective(detail.getEffective());
            vo.setMedicineNum(detail.getMedicineNum());
            voList.add(vo);
            detailMap.put(prescriptionRecomId, voList);
        }
        Map<Long, List<PrescriptionRecomDetail>> recomDetailMap = detailList.stream().collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId));
        Map<String,List<PrescriptionBusinessRelationResponse>> prescriptionBusinessRelationResponseMap = getPrescriptionBusinessRelationResponseBySet(records.stream().map(PrescriptionRecom::getPrescriptionSn).collect(Collectors.toSet()));
        Set<String> skuCodes = detailList.stream().filter(d -> ChineseConstant.WESTERN.equals(d.getRecomType())).map(PrescriptionRecomDetail::getMedicineCode).collect(Collectors.toSet());
        Map<String, Medicine> westernMedicineMap = new HashMap<>();
        Map<String, MedicineUsageDTO> skuCodeUsageDtoMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(skuCodes)) {
            List<Medicine> westernMedicines = prescriptionRecomMapper.selectAllWesternMedicineBySkuCodes(skuCodes);
            // 供应链3.2迭代，新增的数据从mall-product查询一次
            skuCodeUsageDtoMap = productRemotePlus.queryMedicineUsageBySkuCode(skuCodes)
                    .stream().collect(Collectors.toMap(MedicineUsageDTO::getSkuCode, dto -> dto, (v1, v2) -> v1));
            westernMedicineMap = westernMedicines.stream().collect(Collectors.toMap(Medicine::getMedicineCode, m -> m));
        }
        //获取医生集合
        List<Long> doctorIds = records.stream().map(r -> r.getDoctorId()).collect(Collectors.toList());
        Map<Integer, String> map = doctorService.findList(null, doctorIds).stream().collect(Collectors.toMap(DoctorVO::getId, DoctorVO::getName));

        //医生绑定BD信息
        Map<Long, BsUserDoctorVO> doctorBindBdInfoMap = getDoctorBindBdInfo(doctorIds);
        for (PrescriptionRecom record : records) {
            PrescriptionRecomVO vo = new PrescriptionRecomVO();
            BeanUtils.copyProperties(record, vo);
            vo.setDiagnoses(diagnosesMap.get(record.getId()));
            vo.setMedicines(detailMap.get(record.getId()));
            vo.setSource(SOURCE[record.getPrescriptionSource()]);
            vo.setDoctor(map.get(Integer.parseInt(String.valueOf(record.getDoctorId()))) + "(" + record.getDoctorId().toString() + ")");
            if (ChineseConstant.CHINESE.equals(record.getRecomType())) {
                UsageBO usage = JSONObject.parseObject(record.getUsageDosage(), UsageBO.class);
                StringBuilder sb = new StringBuilder();
                sb.append(usage.getMode() + "；");
                sb.append(usage.getPostsNum() + "帖；");
                sb.append(usage.getTakeMode() + "；");
                sb.append(usage.getTakeTime() + "。");
                vo.setUsageDosage(sb.toString());
                vo.setUsage(usage);
            } else {
                List<PrescriptionBusinessRelationResponse> prescriptionBusinessRelationResponses = prescriptionBusinessRelationResponseMap.get(record.getPrescriptionSn());
                List<PrescriptionRecomDetail> recomDetails = recomDetailMap.get(record.getId());
                List<String> usageDosageList = generateUsageDosageListByDetail(recomDetails, westernMedicineMap, skuCodeUsageDtoMap,prescriptionBusinessRelationResponses, record.getPrescriptionSource());
                vo.setUsageDosageList(usageDosageList);
                vo.setPrescriptionBusinessRelationResponses(prescriptionBusinessRelationResponses);
                vo.setUsageDosage("");
            }
            // 如果是中药就展示 互联网医院  ， 西药就是使用医院 供应链1.1需求。
            if (Objects.equals(vo.getRecomType(), RecomTypeEnum.RECOM_TYPE_CH.getCode())){
                vo.setNewAgencyName(com.naiterui.ehp.bs.cms.common.enums.AgencyEnum.val(vo.getAgencyId()).getContent());
            }else {
                vo.setAgencyName(AgencyEnum.getName(vo.getAgencyId()));
            }

            //关联处方
            if (StrUtil.isNotEmpty(record.getAssociatedBusinessId())) {
                PrescriptionRecom prescriptionRecom = prescriptionRecomMapper.selectById(Long.valueOf(record.getAssociatedBusinessId()));
                vo.setAssociationDetailVo(prescriptionRecom == null ? new AssociationDetailVo() : new AssociationDetailVo(prescriptionRecom.getId(), prescriptionRecom.getName(), prescriptionRecom.getPrescriptionSn()));
            }

            BsUserDoctorVO userDoctorVO = doctorBindBdInfoMap.getOrDefault(record.getDoctorId(), new BsUserDoctorVO());
            vo.setAreaName(userDoctorVO.getAreaName());
            vo.setDeptName(userDoctorVO.getDeptName());
            vo.setBdName(userDoctorVO.getBdName());
            vo.setAuditStatus(record.getAuditStatus());
            vo.setChangedAt(record.getChangedAt());

            list.add(vo);
        }
        // 供应链3.2需求，西成药相关信息 和 互联网医院的名称，修改为从mall_product服务中获取
        buildStoreName(list, null);

        try {
            DynamicDataSourceContextHolder.push(DsName.ANALYSE);
            // 有效率判定  @Since 2023-9-18
            handleEffectiveRate(list);
        } finally {
            DynamicDataSourceContextHolder.clear();
        }
        // 增加推荐处方的政策值
        buildPrescriptionRecommendPolicy(list);
        PageVO<PrescriptionRecomVO> pageVO = PageVO.toPageVo(list, prescriptionRecomList.getTotal(), pageParamsVO.getPageNo(), pageParamsVO.getPageSize());
        return pageVO;
    }

    private void buildPrescriptionRecommendPolicy(List<PrescriptionRecomVO> list) {
        // 查询远程接口
        Set<String> prescriptionSnList = list.stream().map(PrescriptionRecomVO::getPrescriptionSn).collect(Collectors.toSet());
        List<QueryPrescriptionRecommendPolicyResponse> recommendPolicyResponseList = incentiveManageRemoteApi.queryPrescriptionRecommendPolicy(prescriptionSnList).getData();
        Map<String, BigDecimal> skuCodePolicyValueMap = recommendPolicyResponseList.stream().collect(Collectors.toMap(QueryPrescriptionRecommendPolicyResponse::getSkuCode, QueryPrescriptionRecommendPolicyResponse::getPolicyValue, (v1, v2) -> v1));
        // 组装参数
        list.forEach(prescriptionRecomVO -> {
            String prescriptionSn = prescriptionRecomVO.getPrescriptionSn();
            prescriptionRecomVO.setPolicyValue(skuCodePolicyValueMap.get(prescriptionSn));
        });
    }

    private void handleEffectiveRate(List<PrescriptionRecomVO> list) {
        // 查询推荐处方有效率
        Set<Long> idSet = list.stream().map(PrescriptionRecomVO::getId).collect(Collectors.toSet());
        List<AdsHuihuiRecomEffectDayStat> stats = bigDataService.getRecomEffectDayStatByPresRecomIds(idSet);
        Map<Long, AdsHuihuiRecomEffectDayStat> statMap = stats.stream().collect(Collectors.toMap(AdsHuihuiRecomEffectDayStat::getPrescriptionRecomId, i -> i));
        log.info("查询有效率相关数据：statMap={}", statMap);
        for (PrescriptionRecomVO prescriptionRecomVO : list) {
            prescriptionRecomVO.setValidRate("0.00%");
            prescriptionRecomVO.setCureRate("0.00%");
            if (CollectionUtil.isNotEmpty(statMap)) {
                if (statMap.get(prescriptionRecomVO.getId()) != null) {
                    prescriptionRecomVO.setValidRate(formatBigDecimal(statMap.get(prescriptionRecomVO.getId()).getValidRate()));
                    prescriptionRecomVO.setCureRate(formatBigDecimal(statMap.get(prescriptionRecomVO.getId()).getCureRate()));
                }
            }
        }
    }

    private String formatBigDecimal(BigDecimal bigDecimal) {
        return bigDecimal.multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP).toPlainString() + "%";
    }

    /**
     * 设置店铺信息
     */
    private void buildStoreName(List<PrescriptionRecomVO> recomVOList, List<PrescriptionRecomExcelVO> recomVOExcelList) {
        // 查询互联网医院数据
        Map<Long, String> agencyIdNameMap = agencyService.agencyListQuery().stream().collect(Collectors.toMap(AgencyVO::getId, AgencyVO::getName, (v1, v2) -> v1));
        // 组装数据
        if (CollectionUtils.isNotEmpty(recomVOList)) {
            recomVOList.forEach(prescriptionRecomVO -> {
                // 修改 agencyName
                prescriptionRecomVO.setAgencyName(AgencyNewContant.getNameByCode(prescriptionRecomVO.getAgencyId(), prescriptionRecomVO.getCreatedAt()));
                prescriptionRecomVO.setNewAgencyName(AgencyNewContant.getNameByCode(prescriptionRecomVO.getAgencyId(), prescriptionRecomVO.getCreatedAt()));
            });
        } else if (CollectionUtils.isNotEmpty(recomVOExcelList)) {
            recomVOExcelList.forEach(prescriptionRecomVO -> {
                // 修改 agencyName
                prescriptionRecomVO.setAgencyName(AgencyNewContant.getNameByCode(prescriptionRecomVO.getAgencyId(), prescriptionRecomVO.getCreatedAt()));
                prescriptionRecomVO.setNewAgencyName(AgencyNewContant.getNameByCode(prescriptionRecomVO.getAgencyId(), prescriptionRecomVO.getCreatedAt()));
            });
        }
    }

    /**
     * 设置用法用量，新老数据兼容
     */
    private List<String> generateUsageDosageListByDetail(List<PrescriptionRecomDetail> medicines, Map<String, Medicine> medicineMap,
                                                         Map<String, MedicineUsageDTO> skuCodeUsageDtoMap,
                                                         List<PrescriptionBusinessRelationResponse> prescriptionBusinessRelationResponses, Integer prescriptionSourceType) {
        List<String> list = new ArrayList<>();
        if (prescriptionSourceType != null && prescriptionSourceType == 2) {
            // 医生推荐处方  直接拼接detail中的值
            return medicines.stream().map(i -> {
                String usagesJson = i.getUsagesJson();
                if (StringUtils.isNotEmpty(usagesJson)) {
                    PrescriptionRecomUsageBO bo = JSONUtil.toBean(usagesJson, PrescriptionRecomUsageBO.class);
                    return bo.getUsages();
                }
                return "";
            }).collect(Collectors.toList());
        }

        for (PrescriptionRecomDetail medicine : Optional.ofNullable(medicines).orElse(Collections.emptyList())) {
            String medicineCode = medicine.getMedicineCode();
            DecimalFormat df = new DecimalFormat("##.##");
            if (medicineMap.containsKey(medicineCode)) {
                // 先从b2c中获取一次
                StringBuilder sb = new StringBuilder();
                Medicine m = medicineMap.get(medicineCode);
                Double dosageCycle = m.getDosageCycle();
                String dosageCycleStr = df.format(dosageCycle);
                generateUsageDosageStr(m, dosageCycleStr, sb);
                sb.append("，");
                sb.append("周期：" + df.format(medicine.getMedicineCycle()) + medicine.getMedicineCycleUnit());
                list.add(sb.toString());
            } else if (skuCodeUsageDtoMap.containsKey(medicineCode)) {
                // 如果b2c中的数据没有，则从商城中获取一次（后续数据迁移后，都能从商城中获取）
                MedicineUsageDTO medicineUsageDTO = skuCodeUsageDtoMap.get(medicineCode);
                String zq = ZQ + df.format(medicine.getMedicineCycle()) + medicine.getMedicineCycleUnit();
                list.add(medicineUsageDTO.getMedicineUsage(null) + "，" + zq);
            }
        }
        if (CollectionUtils.isNotEmpty(prescriptionBusinessRelationResponses)){
            for (PrescriptionBusinessRelationResponse response : prescriptionBusinessRelationResponses) {
                list.add(response.getUsageDosageStr());
            }
        }
        return list;
    }

    private List<String> generateUsageDosageListByDetail(List<PrescriptionRecomDetail> medicines, Map<Long, Medicine> medicineMap) {
        List<String> list = new ArrayList<>();
        for (PrescriptionRecomDetail medicine : medicines) {
            StringBuilder sb = new StringBuilder();
            Medicine m = medicineMap.get(medicine.getMedicineId());
            Double dosageCycle = m.getDosageCycle();
            DecimalFormat df = new DecimalFormat("##.##");
            String dosageCycleStr = df.format(dosageCycle);
            generateUsageDosageStr(m, dosageCycleStr, sb);
            sb.append("，");
            sb.append("周期：" + df.format(medicine.getMedicineCycle()) + medicine.getMedicineCycleUnit());
            list.add(sb.toString());
        }
        return list;
    }

    private QueryWrapper<PrescriptionRecom> buildPrescriptionRecomEntityWrapper(PageParamsVO pageParamsVO, PrescriptionRecomQueryVO queryVO) {
        QueryWrapper<PrescriptionRecom> entityWrapper = pageParamsVO.getEntityWrapper("a");
        if  ( queryVO.getAgencyId() != null ){
            entityWrapper.eq( "a.agency_id", queryVO.getAgencyId());
            entityWrapper.eq("a.recom_type", RecomTypeEnum.RECOM_TYPE_WS.getCode());
        }
        if  ( queryVO.getNewAgencyId() != null ){
            entityWrapper.eq( "a.agency_id", queryVO.getNewAgencyId());
        }
        entityWrapper.eq("a.del_flag", 0);
        entityWrapper.eq(queryVO.getId() != null, "a.id", queryVO.getId());
        entityWrapper.eq(queryVO.getRecomType() != null, "a.recom_type", queryVO.getRecomType());
        entityWrapper.eq(queryVO.getAgencyId() != null, "a.agency_id", queryVO.getAgencyId());
        entityWrapper.eq(queryVO.getInvalid() != null, "a.invalid", queryVO.getInvalid());
        entityWrapper.eq(queryVO.getInvalid() != null, "b.invalid", queryVO.getInvalid());
        entityWrapper.eq(queryVO.getEffective() != null, "a.effective", queryVO.getEffective());
        entityWrapper.eq(queryVO.getAuditStatus() != null, "a.audit_status", queryVO.getAuditStatus());
        entityWrapper.eq(queryVO.getDoctorId() != null, "a.doctor_id", queryVO.getDoctorId());

        entityWrapper.ge(queryVO.getChangeBegin() != null, "a.changed_at", queryVO.getChangeBegin());
        entityWrapper.le(queryVO.getChangeEnd() != null, "a.changed_at", queryVO.getChangeEnd());

        if (CharSequenceUtil.isNotEmpty(queryVO.getDoctorName())) {
            List<Long> doctorIds = doctorFacadePlus.selectDoctorIdByDoctorName(queryVO.getDoctorName());
            if (CollUtil.isNotEmpty(doctorIds)) {
                queryVO.setDoctorIds(doctorIds);
            } else {
                // 如果没有匹配到 不应该搜索出任何结果
                queryVO.setDoctorIds(Collections.singletonList(-1L));
            }
        }
        entityWrapper.in(CollUtil.isNotEmpty(queryVO.getDoctorIds()), "a.doctor_id", queryVO.getDoctorIds());

        entityWrapper.eq(Objects.nonNull(queryVO.getSource()),"a.prescription_source",queryVO.getSource());
        if (queryVO.getMedicineTypeInfo() != null) {
            String jsonQuery = buildJsonQuery(queryVO.getMedicineTypeInfo());
            entityWrapper.apply(jsonQuery);
        }
        entityWrapper.like(StringUtils.isNotBlank(queryVO.getName()), "a.name", queryVO.getName());
        entityWrapper.like(StringUtils.isNotBlank(queryVO.getDiagnosis()), "b.diagnosis_name", queryVO.getDiagnosis());
        return entityWrapper;
    }

    private String buildJsonQuery(List<Integer> medicineTypes) {
        StringBuilder query = new StringBuilder();
        query.append("JSON_CONTAINS(a.medicine_type_info, '");
        query.append(medicineTypes.toString());
        query.append("', '$')");
        return query.toString();
    }

    @Override
    public PrescriptionRecomChineseDetailVO chineseDetail(Long id) throws BusinessException {
        PrescriptionRecom prescriptionRecom = prescriptionRecomMapper.selectById(id);
        if (prescriptionRecom == null || prescriptionRecom.getDelFlag() == 1 || !ChineseConstant.CHINESE.equals(prescriptionRecom.getRecomType())) {
            throw new BusinessException("参数错误");
        }
        PrescriptionRecomChineseDetailVO vo = new PrescriptionRecomChineseDetailVO();
        BeanUtils.copyProperties(prescriptionRecom, vo);
        List<Diagnosis> diagnoses = getDiagnoses(id);
        vo.setDiagnoses(diagnoses);
        vo.setSourceStr(SOURCE[prescriptionRecom.getPrescriptionSource()]);
        // 中药房1.1 暂时对中西药 互联网医院 展示做区分
        if (!Objects.equals(prescriptionRecom.getRecomType(), RecomTypeEnum.RECOM_TYPE_CH.getCode()) || Objects.equals(prescriptionRecom.getAgencyId(), com.naiterui.ehp.bp.constants.AgencyEnum.ALL.getCode()) ){
            vo.setAgencyName(AGENCY_NAME[prescriptionRecom.getAgencyId()]);
        }else {
            vo.setNewAgencyName(com.naiterui.ehp.bs.cms.common.enums.AgencyEnum.val(prescriptionRecom.getAgencyId()).getContent());
        }
        //获取医生集合
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(prescriptionRecom.getDoctorId());
        Map<Integer, String> map = doctorService.findList(null, doctorIds).stream().collect(Collectors.toMap(DoctorVO::getId, DoctorVO::getName));
        vo.setDoctor(map.get(Integer.parseInt(String.valueOf(prescriptionRecom.getDoctorId()))) + "(" + prescriptionRecom.getDoctorId().toString() + ")");
        List<PrescriptionRecomDetail> detailList = prescriptionRecomDetailMapper.selectByRecomId(id);
        //  prescriptionRecomEffectiveService.effectivePrescriptionRecom(prescriptionRecom, detailList);
        List<ChineseMedicineDetail> medicines = new ArrayList<>();
        for (PrescriptionRecomDetail detail : detailList) {
            ChineseMedicineDetail medicine = new ChineseMedicineDetail();
            BeanUtils.copyProperties(detail, medicine);
            medicines.add(medicine);
        }
        vo.setMedicines(medicines);
        vo.setUsage(JSONObject.parseObject(prescriptionRecom.getUsageDosage(), UsageBO.class));
        return vo;
    }

    @Override
    public PrescriptionRecomDetailVO detail(Long id) throws BusinessException {
        PrescriptionRecom prescriptionRecom = this.baseMapper.getById(id);
        if (prescriptionRecom == null || prescriptionRecom.getDelFlag() == 1 || !ChineseConstant.WESTERN.equals(prescriptionRecom.getRecomType())) {
            throw new BusinessException("参数错误");
        }
        PrescriptionRecomDetailVO vo = new PrescriptionRecomDetailVO();
        BeanUtils.copyProperties(prescriptionRecom, vo);
        //查询分类信息
        if (CollUtil.isNotEmpty(prescriptionRecom.getFrontCategoryInfo())) {
            List<Long> frontCategoryInfo = prescriptionRecom.getFrontCategoryInfo();
            ResultVO<List<FrontCategoryVO>> categoryListByIds = categoryFacade.getCategoryListByIds(frontCategoryInfo);
            List<FrontCategoryVO> categoryList = Optional.ofNullable(categoryListByIds)
                    .map(ResultVO::getData)
                    .orElse(Collections.emptyList());
            vo.setPrescriptionCategory(categoryList);
        }
        try {
            vo.setRecommendReference(StringUtils.isNotBlank(prescriptionRecom.getRecommendReference())? JSONArray.parseArray(prescriptionRecom.getRecommendReference(),RecommendPrescriptionReferenceVO.class):null);
        }catch (Exception e){
            log.info("文献字段json转换失败 id:{}",id);
        }
        try {
            String medicineTypeInfoIdStr = prescriptionRecomMapper.selectByMedicineTypeInfoId(id);
            vo.setMedicineTypeInfo(StringUtils.isNotBlank(medicineTypeInfoIdStr)?JSONArray.parseArray(medicineTypeInfoIdStr, Integer.class):null);
        }catch (Exception e){
            log.info("药品类型json转换失败 id:{}",id);
        }
        //拼接域名
        setPrescriptionRecomImageUrl(prescriptionRecom, vo, qiniuDomain);
        List<Diagnosis> diagnoses = getDiagnoses(id);
        vo.setDiagnoses(diagnoses);
        vo.setSource(prescriptionRecom.getPrescriptionSource());
        vo.setSourceStr(SOURCE[prescriptionRecom.getPrescriptionSource()]);
        vo.setPrescriptionBusinessRelationResponses(getPrescriptionBusinessRelationResponse(prescriptionRecom.getPrescriptionSn()));
        // 供应链3.2 ，互联网医院信息，从cms的表中获取
        Long agencyId = Long.valueOf(prescriptionRecom.getAgencyId());
        Map<Long, String> agencyIdNameMap = agencyService.agencyListQuery().stream().collect(Collectors.toMap(AgencyVO::getId, AgencyVO::getName, (v1, v2) -> v1));
        vo.setAgencyName(agencyIdNameMap.getOrDefault(agencyId, ""));

        //来源明细为空时, 默认与推荐说明一致
        if (StringUtils.isEmpty(vo.getSourceRemark())) {
            vo.setSourceRemark(vo.getRecomReason());
        }

        //获取医生集合
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(prescriptionRecom.getDoctorId());
        Map<Integer, String> map = doctorService.findList(null, doctorIds).stream().collect(Collectors.toMap(DoctorVO::getId, DoctorVO::getName));
        if (prescriptionRecom.getDoctorId() != null) {
            vo.setDoctor(map.get(Integer.parseInt(String.valueOf(prescriptionRecom.getDoctorId()))) + "(" + prescriptionRecom.getDoctorId().toString() + ")");
            vo.setDoctorId(prescriptionRecom.getDoctorId());
            vo.setDoctorName(map.get(Integer.parseInt(String.valueOf(prescriptionRecom.getDoctorId()))));
        }
        List<PrescriptionRecomDetail> detailList = prescriptionRecomDetailMapper.selectByRecomId(id);
        prescriptionRecomEffectiveService.effectivePrescriptionRecom(prescriptionRecom, detailList);

        Set<String> skuCodes = detailList.stream().map(PrescriptionRecomDetail::getMedicineCode).collect(Collectors.toSet());
        List<Medicine> westernMedicines = CollectionUtils.isNotEmpty(skuCodes)?prescriptionRecomMapper.selectAllWesternMedicineBySkuCodes(skuCodes):Collections.emptyList();
        Map<String, Medicine> medicineMap = westernMedicines.stream().collect(Collectors.toMap(Medicine::getMedicineCode, c -> c));
        // 供应链3.2需求，兼容新老页面查询,需要从商城服务中查询一次
        Map<String, MedicineUsageDTO> skuCodeUsageDtoMap = productRemotePlus.queryMedicineUsageBySkuCode(skuCodes).stream()
                .collect(Collectors.toMap(MedicineUsageDTO::getSkuCode, dto -> dto, (v1, v2) -> v1));

        List<WesternMedicineDetail> medicines = new ArrayList<>();
        for (PrescriptionRecomDetail detail : detailList) {
            WesternMedicineDetail medicine = new WesternMedicineDetail();
            BeanUtils.copyProperties(detail, medicine);
            StringBuilder sb = new StringBuilder();
            Medicine m = medicineMap.get(medicine.getMedicineCode());
            if (m != null) {
                medicine.setMedicineCode(m.getMedicineCode());
                medicine.setMedicineName(m.getMedicineName());
                Double dosageCycle = m.getDosageCycle();
                DecimalFormat df = new DecimalFormat("##.##");
                String dosageCycleStr = df.format(dosageCycle);
                generateUsageDosageStr(m, dosageCycleStr, sb);
                medicine.setUsageDosage(sb.toString());
                medicine.setMedicineUnit(m.getQuantityUnit());
            } else if (skuCodeUsageDtoMap.containsKey(medicine.getMedicineCode())) {
                MedicineUsageDTO medicineUsageDTO = skuCodeUsageDtoMap.get(medicine.getMedicineCode());
                medicine.setEffective(UpOffEnum.checkIsUp(medicineUsageDTO.getSkuStatus()) ? 1 : 0);
                medicine.setSpecCode(medicineUsageDTO.getMedicineCode());
                medicine.setMedicineCode(medicineUsageDTO.getSkuCode());
                medicine.setMedicineName(medicineUsageDTO.getSkuName());
                medicine.setUsageDosage(medicineUsageDTO.hasMedicineUsage() ? medicineUsageDTO.getMedicineUsage(null) : CharSequenceUtil.EMPTY);
                medicine.setMedicineUnit(medicineUsageDTO.getPackingUnit());
            }

            // 赋值数据库中存的快照
            if (StrUtil.isNotEmpty(detail.getUsagesJson())) {
                PrescriptionRecomUsageBO bo = JSONUtil.toBean(detail.getUsagesJson(), PrescriptionRecomUsageBO.class);
                medicine.setUsageDosage(bo.getUsages());
                medicine.setMedicineUnit(bo.getQuantityUnit());
            }

            medicines.add(medicine);
        }
        vo.setMedicines(medicines);

        if (CollUtil.isNotEmpty(prescriptionRecom.getSelfRecommendDoctorInfo())) {
            vo.setSelfRecommendDoctorInfo(doctorService.queryDoctorInfoByUcIds(prescriptionRecom.getSelfRecommendDoctorInfo()));
        }

        try {
            DynamicDataSourceContextHolder.push(DsName.ANALYSE);
            // 有效率判定  @Since 2023-9-18
            handleDetailEffectiveRate(id, vo);
        } finally {
            DynamicDataSourceContextHolder.clear();
        }

        // 新增是否开具标记
        if (CharSequenceUtil.isNotEmpty(prescriptionRecom.getPrescriptionSn())) {
            vo.setIsIssue(isIssue(prescriptionRecom.getPrescriptionSn()) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
        }

        return vo;
    }

    private boolean isIssue(String prescriptionSn) {
        return prescriptionRecomMapper.selectCountByPrescriptionSn(prescriptionSn) > 0;
    }

    /**
     * 我这里只是提取了一个方法，代码不是写的
     */
    static void setPrescriptionRecomImageUrl(PrescriptionRecom prescriptionRecom, PrescriptionRecomDetailVO vo, String qiniuDomain) {
        if(StringUtils.isNotBlank(prescriptionRecom.getImageUrl())){
            String imageUrl = prescriptionRecom.getImageUrl();
            List<String> list = Arrays.asList(imageUrl.split(","));
            List<String> arrayList = new ArrayList<>(list.size());
            list.forEach(e->arrayList.add(qiniuDomain +e));
            vo.setImageUrl(arrayList);
        }
    }

    @Override
    public List<PrescriptionBusinessRelationResponse> getPrescriptionBusinessRelationResponse(String businessSn){
        PrescriptionBusinessRelationRequest relationRequest = new PrescriptionBusinessRelationRequest();
        relationRequest.setRelationBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        relationRequest.setBusinessCode(businessSn);
        List<PrescriptionBusinessRelationResponse> responseList = recommendFeignClientPro.selectPrescriptionBusinessRelation(relationRequest);
        setProtocolPrescriptions(responseList);
        return responseList;
    }


    private void setProtocolPrescriptions(List<PrescriptionBusinessRelationResponse> responseList) {
        if (CollectionUtils.isEmpty(responseList)) return;
        QueryPrescriptionRequest request = new QueryPrescriptionRequest();
        request.setPageSize(-1);
        request.setPrescriptionSnList(responseList.stream().map(PrescriptionBusinessRelationResponse::getRelationBusinessCode).collect(Collectors.toList()));
        PageResult<PrescriptionVO> result = prescriptionFeignClient.queryPage(request);
        List<PrescriptionVO> list = result.getList();
        Map<String,PrescriptionVO> map = Optional.ofNullable(list).orElse(Collections.emptyList()).stream().collect(Collectors.toMap(
                PrescriptionVO::getPrescriptionSn,i->i,(k1,k2)->k2
        ));
        for (PrescriptionBusinessRelationResponse i : responseList) {
            PrescriptionVO prescriptionVO = map.get(i.getRelationBusinessCode());
            if (Objects.isNull(prescriptionVO)) continue;
            i.setEfficientStatus(prescriptionVO.getEfficientStatus());
            i.setPrescriptionName(prescriptionVO.getPrescriptionName());
            i.setPrescriptionVO(prescriptionVO);
        }
    }

    public Map<String,List<PrescriptionBusinessRelationResponse>> getPrescriptionBusinessRelationResponseBySet(Set<String> businessSnList){
        PrescriptionBusinessRelationRequest relationRequest = new PrescriptionBusinessRelationRequest();
        relationRequest.setRelationBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        relationRequest.setBusinessCodeSet(businessSnList);
        List<PrescriptionBusinessRelationResponse> responseList = recommendFeignClientPro.selectPrescriptionBusinessRelation(relationRequest);
        Map<String,List<PrescriptionBusinessRelationResponse>> map = Optional.ofNullable(responseList).orElse(Collections.emptyList())
                .stream().collect(Collectors.groupingBy(PrescriptionBusinessRelationResponse::getBusinessCode));
        return map;
    }
    private void handleDetailEffectiveRate(Long presRecomId, PrescriptionRecomDetailVO vo) {
        // 查询推荐处方有效率
        AdsHuihuiRecomEffectDayStat stat = bigDataService.getRecomEffectDayStatByPresRecomId(presRecomId);
        AdsHuihuiRecomEffectDayStatExtra statExtra = bigDataService.getRecomEffectDayStatExtraByPresRecomId(presRecomId);
        log.info("查询有效率相关数据：stat={}, statExtra={}", stat, statExtra);
        vo.setValidRate(AdsHuihuiRecomEffectDayStatExtra.DEFAULT_RATE);
        vo.setCureRate(AdsHuihuiRecomEffectDayStatExtra.DEFAULT_RATE);
        vo.setEffectiveValueSwitch(AdsHuihuiRecomEffectDayStatExtra.SHOW_SWITCH_OFF);
        vo.setCustomEfficiency(AdsHuihuiRecomEffectDayStatExtra.DEFAULT_CUSTOM_RATE);
        vo.setEffectiveDoctorShowSwitch(AdsHuihuiRecomEffectDayStatExtra.SHOW_SWITCH_OFF);
        if (stat != null) {
            vo.setCureRate(formatBigDecimal(stat.getCureRate()));
            vo.setValidRate(formatBigDecimal(stat.getValidRate()));
        }
        if (statExtra != null) {
            vo.setEffectiveDoctorShowSwitch(statExtra.getEffectiveDoctorShowSwitch());
            vo.setCustomEfficiency(statExtra.getCustomEfficiency());
            vo.setEffectiveValueSwitch(statExtra.getEffectiveValueSwitch());
        }
    }

    private List<Diagnosis> getDiagnoses(Long id) {
        List<PrescriptionRecomDiagnosis> diagnosisList = prescriptionRecomDiagnosisMapper.selectByRecomId(id);
        List<Diagnosis> diagnoses = new ArrayList<>();
        for (PrescriptionRecomDiagnosis prescriptionRecomDiagnosis : diagnosisList) {
            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setId(prescriptionRecomDiagnosis.getDiagnosisId());
            diagnosis.setName(prescriptionRecomDiagnosis.getDiagnosisName());
            diagnosis.setChinese(prescriptionRecomDiagnosis.getRecomType());
            diagnoses.add(diagnosis);
        }
        return diagnoses;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addChinese(PrescriptionRecomAddChineseVO addChineseVO) throws BusinessException {
        List<Diagnosis> diagnoses = addChineseVO.getDiagnoses();
        if (diagnoses.size() > chineseDiagnosisLimit) {
            throw new BusinessException("中医推荐处方诊断数最多" + chineseDiagnosisLimit + "个");
        }
        checkDiagnoses(diagnoses, ChineseConstant.CHINESE);
        List<ChineseMedicineVO> medicines = addChineseVO.getMedicines();
        Map<Long, ChineseMedicine> medicineMap = checkChineseMedicine(medicines);
        checkConflict(medicines, medicineMap);
        //校验处方名称重复
        checkPrescriptionRecomRepeat(addChineseVO.getName());
        PrescriptionRecom prescriptionRecom = new PrescriptionRecom();
        BeanUtils.copyProperties(addChineseVO, prescriptionRecom);
        prescriptionRecom.setRecomType(ChineseConstant.CHINESE);
        prescriptionRecom.setAgencyId(addChineseVO.getAgencyId());
        prescriptionRecom.setUsageDosage(JSONObject.toJSONString(addChineseVO.getUsage()));
        String userName = UserUtils.getUserName();
        prescriptionRecom.setCreatedBy(userName);
        prescriptionRecom.setChangedBy(userName);
        Date nowTime = new Date();
        prescriptionRecom.setCreatedAt(nowTime);
        prescriptionRecom.setChangedAt(nowTime);
        prescriptionRecom.setVersion(0);
        prescriptionRecom.setInvalid(1);
        prescriptionRecomMapper.insert(prescriptionRecom);

        insertDetailAndDiagnosis(diagnoses, medicines, medicineMap, prescriptionRecom, userName, nowTime,addChineseVO.getAgencyId());
    }

    private void insertDetailAndDiagnosis(List<Diagnosis> diagnoses, List<ChineseMedicineVO> medicines, Map<Long, ChineseMedicine> medicineMap, PrescriptionRecom prescriptionRecom, String userName, Date nowTime,Integer agencyId) {
        List<PrescriptionRecomDetail> list = new ArrayList<>();
        for (ChineseMedicineVO medicine : medicines) {
            PrescriptionRecomDetail detail = new PrescriptionRecomDetail();
            detail.setRecomType(ChineseConstant.CHINESE);
            detail.setPrescriptionRecomId(prescriptionRecom.getId());
            Long medicineId = medicine.getMedicineId();
            detail.setMedicineId(medicineId);
            detail.setMedicineCode(medicineMap.get(medicineId).getCode());
            detail.setMedicineName(medicineMap.get(medicineId).getName());
            detail.setMedicineNum(0);
            detail.setMedicineCycle(0d);
            detail.setMedicineCycleUnit("");
            detail.setMedicineGrams(medicine.getMedicineGrams());
            detail.setCreatedBy(userName);
            detail.setChangedBy(userName);
            detail.setCreatedAt(nowTime);
            detail.setChangedAt(nowTime);
            detail.setVersion(0);
            detail.setInvalid(0);
            detail.setAgencyId(agencyId);
            list.add(detail);
        }
        prescriptionRecomDetailMapper.insertBatch(list);

        List<PrescriptionRecomDiagnosis> diagnosisList = new ArrayList<>();
        for (Diagnosis diagnosis : diagnoses) {
            PrescriptionRecomDiagnosis prescriptionRecomDiagnosis = new PrescriptionRecomDiagnosis();
            prescriptionRecomDiagnosis.setRecomType(ChineseConstant.CHINESE);
            prescriptionRecomDiagnosis.setAgencyId(agencyId);
            prescriptionRecomDiagnosis.setPrescriptionRecomId(prescriptionRecom.getId());
            prescriptionRecomDiagnosis.setDiagnosisId(diagnosis.getId());
            prescriptionRecomDiagnosis.setDiagnosisName(diagnosis.getName());
            prescriptionRecomDiagnosis.setCreatedBy(userName);
            prescriptionRecomDiagnosis.setChangedBy(userName);
            prescriptionRecomDiagnosis.setCreatedAt(nowTime);
            prescriptionRecomDiagnosis.setChangedAt(nowTime);
            prescriptionRecomDiagnosis.setVersion(0);
            prescriptionRecomDiagnosis.setInvalid(0);
            diagnosisList.add(prescriptionRecomDiagnosis);
        }
        prescriptionRecomDiagnosisMapper.insertBatch(diagnosisList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateChinese(PrescriptionRecomEditChineseVO editChineseVO) throws BusinessException {
        List<Diagnosis> diagnoses = editChineseVO.getDiagnoses();
        if (diagnoses.size() > 10) {
            throw new BusinessException("中医推荐处方诊断数最多10个");
        }
        checkDiagnoses(diagnoses, ChineseConstant.CHINESE);
        List<ChineseMedicineVO> medicines = editChineseVO.getMedicines();
        Map<Long, ChineseMedicine> medicineMap = checkChineseMedicine(medicines);
        checkConflict(medicines, medicineMap);
        //校验处方名称重复
        checkPrescriptionRecomRepeat(editChineseVO.getName(), editChineseVO.getId());
        PrescriptionRecom prescriptionRecom = prescriptionRecomMapper.selectById(editChineseVO.getId());
        if (prescriptionRecom == null || !ChineseConstant.CHINESE.equals(prescriptionRecom.getRecomType())) {
            throw new BusinessException("参数错误");
        }
        BeanUtils.copyProperties(editChineseVO, prescriptionRecom);
        prescriptionRecom.setUsageDosage(JSONObject.toJSONString(editChineseVO.getUsage()));
        String userName = UserUtils.getUserName();
        prescriptionRecom.setChangedBy(userName);
        Date nowTime = new Date();
        prescriptionRecom.setChangedAt(nowTime);
        prescriptionRecomMapper.updateById(prescriptionRecom);

        prescriptionRecomDetailMapper.deleteByPrescriptionRecomId(editChineseVO.getId());
        prescriptionRecomDiagnosisMapper.deleteByPrescriptionRecomId(editChineseVO.getId());

        insertDetailAndDiagnosis(diagnoses, medicines, medicineMap, prescriptionRecom, userName, nowTime,editChineseVO.getAgencyId());
        List<PrescriptionRecomDetail> detailList = prescriptionRecomDetailMapper.selectByRecomId(prescriptionRecom.getId());
        //prescriptionRecomEffectiveService.effectivePrescriptionRecom(prescriptionRecom, detailList);
    }

    private void checkConflict(List<ChineseMedicineVO> medicines, Map<Long, ChineseMedicine> medicineMap) throws BusinessException {
        //校验药材冲反
        List<MedicineDetail> medicineDetails = new ArrayList<>();
        for (ChineseMedicineVO medicine : medicines) {
            MedicineDetail medicineDetail = new MedicineDetail();
            medicineDetail.setId(medicine.getMedicineId());
            medicineDetail.setName(medicineMap.get(medicine.getMedicineId()).getName());
            medicineDetails.add(medicineDetail);
        }
        chineseMedicineConflictService.chineseMedicineConflict(medicineDetails);
    }

    private void checkPrescriptionRecomRepeat(String name, Long id) throws BusinessException {
        //推荐处方名称重复校验
        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("del_flag", 0);
        List<PrescriptionRecom> prescriptionRecoms = prescriptionRecomMapper.selectByMap(map);
        if (CollectionUtils.isEmpty(prescriptionRecoms)
                || (prescriptionRecoms.size() == 1 && id.equals(prescriptionRecoms.get(0).getId()))) {
            return;
        }
        throw new BusinessException("推荐处方名称重复");
    }

    private void checkPrescriptionRecomRepeat(String name) throws BusinessException {
        //推荐处方名称重复校验
        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("del_flag", 0);
        List<PrescriptionRecom> prescriptionRecoms = prescriptionRecomMapper.selectByMap(map);
        if (CollectionUtils.isNotEmpty(prescriptionRecoms)) {
            throw new BusinessException("推荐处方名称重复");
        }
    }

    private Map<Long, ChineseMedicine> checkChineseMedicine(List<ChineseMedicineVO> medicines) throws BusinessException {
        List<Long> ids = medicines.stream().map(m -> m.getMedicineId()).distinct().collect(Collectors.toList());
        if (ids.size() < medicines.size()) {
            throw new BusinessException("药品ID重复");
        }
        // List<ChineseMedicine> chineseMedicines = prescriptionRecomMapper.selectChineseMedicineByIds(ids);
        // 从新的中药材库查询
        List<ChineseMedicineDTO> chineseManagerSkuVOS = productRemotePlus.getChineseMedicineDTOListByIds(new HashSet<>(ids));
        List<ChineseMedicine> chineseMedicines = new ArrayList<>();
        Optional.ofNullable(chineseManagerSkuVOS).orElse(Collections.emptyList()).forEach(i->{
            ChineseMedicine chineseMedicine = new ChineseMedicine();
            chineseMedicine.setId(i.getId());
            chineseMedicine.setName(i.getMedicineName());
            chineseMedicine.setCode(i.getMedicineCode());
            chineseMedicines.add(chineseMedicine);
        });
        if (chineseMedicines.size() < medicines.size()) {
            throw new BusinessException("药品不存在");
        }
        Map<Long, ChineseMedicine> medicineMap = chineseMedicines.stream().collect(Collectors.toMap(ChineseMedicine::getId, c -> c));
        return medicineMap;
    }

    @Override
    public PageVO<Diagnosis> searchDiagnosis(PageParamsVO pageParamsVO, SearchVO searchVO) {
        Integer chinese = searchVO.getChinese();
        //默认倒序
        if (pageParamsVO.getOrderByField() == null) {
            pageParamsVO.setOrderByField("id");
            pageParamsVO.setOrderBy("asc");
        }
        Page<Diagnosis> diagnosisPage;
        QueryWrapper<Diagnosis> entityWrapper = buildEntityWrapper(pageParamsVO, searchVO);
        if (ChineseConstant.CHINESE.equals(chinese)) {
            diagnosisPage = prescriptionRecomMapper.searchChineseDiagnosis(pageParamsVO.getPage(), entityWrapper);
        } else {
            diagnosisPage = prescriptionRecomMapper.searchWesternDiagnosis(pageParamsVO.getPage(), entityWrapper);
        }
        diagnosisPage.getRecords().forEach(i->i.setChinese(searchVO.getChinese()));
        return PageVO.toPageVo(diagnosisPage);
    }

    @Override
    public PageVO<Diagnosis> searchDiagnosisNew(PageParamsVO pageParamsVO, SearchVO searchVO) {
        Integer chinese = Optional.ofNullable(searchVO.getChinese()).orElse(0);
        Integer chineseMedicine = chinese == 0 ? -1 : (chinese == 1 ? 0 : 1);
        PageResult<Diagnosis> pageResult = recommendFeignClientPro.searchDiagnosis(searchVO.getKeyword(), chineseMedicine, pageParamsVO.getPageNo(), pageParamsVO.getPageSize());
        List<Diagnosis> diagnoses = pageResult.getList();
        if (CollUtil.isNotEmpty(diagnoses)) {
            diagnoses.forEach(i -> i.setChinese(chinese));
            return PageVO.toPageVo(diagnoses, Long.valueOf(pageResult.getTotalCount()), pageResult.getPageSize(), pageResult.getCurrPage());
        }
        return PageVO.toPageVo(Collections.emptyList(), 0L, pageParamsVO.getPageSize(), pageParamsVO.getPageNo());
    }

    /**
     * 校验新老数据中，是否存在用法用量，不存在直接报错。报错信息和之前老代码一致
     *
     * @author liuqiuyi
     * @date 2023/8/2 12:04
     */
    private void checkHasMedicineUsage(Map<String, Medicine> medicineMap, Map<String, MedicineUsageDTO> skuCodeMedicineUsageDTOMap) throws BusinessException {
        boolean oldDataFlag = CollectionUtil.isEmpty(medicineMap);
        boolean newDataFlag = CollectionUtil.isEmpty(skuCodeMedicineUsageDTOMap) || skuCodeMedicineUsageDTOMap.entrySet().stream()
                .anyMatch(stringMedicineUsageDtoEntry -> !stringMedicineUsageDtoEntry.getValue().hasMedicineUsage());
        if (oldDataFlag && newDataFlag) {
            throw new BusinessException("药品不存在或未设置用法用量");
        }
    }

    private List<Diagnosis> filterCommonDiagnosis(PrescriptionRecomAddVO dto, int diagnosis) {
        return dto.getDiagnoses().stream().filter(d->ObjectUtil.equals(d.getChinese(),diagnosis)).collect(Collectors.toList());
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(PrescriptionRecomAddVO addVO) throws BusinessException {
        validateAddParam(addVO);
        List<Diagnosis> diagnoses = addVO.getDiagnoses();
        List<Diagnosis> westernDiagnosis = filterCommonDiagnosis(addVO, 1);
        if (CollUtil.size(westernDiagnosis) > diagnosisLimit) {
            throw new BusinessException("西医诊断数量不能超过" + diagnosisLimit + "个");
        }
        List<Diagnosis> chineseDiagnosis = filterCommonDiagnosis(addVO, 2);
        if (CollUtil.size(chineseDiagnosis) > chineseDiagnosisLimit) {
            throw new BusinessException("中医证型数量不能超过" + chineseDiagnosisLimit + "个");
        }
        checkDiagnoses(diagnoses.stream().filter(i->Objects.equals(i.getChinese(),ChineseConstant.WESTERN)).collect(Collectors.toList()), ChineseConstant.WESTERN);
        checkDiagnoses(diagnoses.stream().filter(i->Objects.equals(i.getChinese(),ChineseConstant.CHINESE)).collect(Collectors.toList()), ChineseConstant.CHINESE);
        Assert.isTrue(CollectionUtils.isNotEmpty(addVO.getMedicines()) || CollectionUtils.isNotEmpty(addVO.getPrescriptionBusinessRelationRequests()),()->new com.drstrong.health.common.exception.BusinessException("药品和协定方信息不能都为空"));
        List<WesternMedicineVO> medicines = new ArrayList<>();
        Map<String, Medicine> medicineMap = new HashMap<>();
        Map<String, MedicineUsageDTO> skuCodeMedicineUsageDTOMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(addVO.getMedicines())) {
            medicines = addVO.getMedicines();
            medicineMap = checkMedicine(medicines);
            // 供应链3.2 兼容新老系统的sku
            skuCodeMedicineUsageDTOMap = queryMedicineUsageByCodes(medicineMap, medicines);
            checkHasMedicineUsage(medicineMap, skuCodeMedicineUsageDTOMap);
        }
        Assert.isFalse(Objects.nonNull(addVO.getPrescriptionBusinessRelationRequests()) && addVO.getPrescriptionBusinessRelationRequests().size() > 5,()->new com.drstrong.health.common.exception.BusinessException("协定方数量过多"));
        Assert.isFalse(Objects.nonNull(addVO.getMedicines()) && addVO.getMedicines().size() > 5,()->new com.drstrong.health.common.exception.BusinessException("西药数量过多"));
        //校验处方名称重复
        checkPrescriptionRecomRepeat(addVO.getName());

        // 当创建医生推荐处方时 需校验自荐医生是否有重复的药品组合
        checkDoctorRecommendRepeat(addVO);

        //校验自荐医生
        checkSelfRecommendDoctor(addVO.getSelfRecommendDoctorInfo());
        PrescriptionRecom prescriptionRecom = new PrescriptionRecom();
        BeanUtils.copyProperties(addVO, prescriptionRecom);
        prescriptionRecom.setSelfRecommendDoctorInfoIds(JSONArray.toJSONString(addVO.getSelfRecommendDoctorInfo()));
        prescriptionRecom.setSingleTreatmentDays(addVO.getSingleTreatmentDays());
        prescriptionRecom.setRecommendReference(JSONObject.toJSONString(CollectionUtils.isNotEmpty(addVO.getRecommendReference())?addVO.getRecommendReference():Collections.emptyList()));
        prescriptionRecom.setPrescriptionTaboo("");
        prescriptionRecom.setRecomType(ChineseConstant.WESTERN);
        StringBuilder sb = generateUsageDosage(medicines, medicineMap, skuCodeMedicineUsageDTOMap);
        prescriptionRecom.setUsageDosage(sb.toString());
        String userName = UserUtils.getUserName();
        prescriptionRecom.setCreatedBy(userName);
        prescriptionRecom.setChangedBy(userName);
        Date nowTime = new Date();
        prescriptionRecom.setCreatedAt(nowTime);
        prescriptionRecom.setChangedAt(nowTime);
        prescriptionRecom.setVersion(0);
        prescriptionRecom.setInvalid(1);
        prescriptionRecom.setPrescriptionSn(getPrescriptionRecomSn());
        //去掉图片域名
        if(CollectionUtils.isNotEmpty(addVO.getImageUrl())){
            List<String> imageUrl = addVO.getImageUrl();
            //去掉图片域名
            String url = imageUrl.stream().map(e -> e.replace(qiniuDomain, "")).collect(Collectors.joining(","));
            prescriptionRecom.setImageUrl(url);
        }
        //保存分类
        if (CollUtil.isNotEmpty(addVO.getPrescriptionCategory())){
            List<Long> ids = addVO.getPrescriptionCategory().stream().map(FrontCategoryVO::getId).collect(Collectors.toList());
            //设置分类id列表
            prescriptionRecom.setFrontCategoryInfo(ids);
        }
        prescriptionRecomMapper.insert(prescriptionRecom);

        insertDetailAndDiagnosisWestern(addVO.getAgencyId(), diagnoses, medicines, medicineMap, skuCodeMedicineUsageDTOMap, prescriptionRecom, userName, nowTime, true);
        if (addVO.getMedicineTypeInfo().contains(ProductTypeEnum.AGREEMENT.getCode())){
            savePrescriptionBusinessRelationList(addVO.getPrescriptionBusinessRelationRequests(),prescriptionRecom);
        }

        // @Since 2023-9-18 有效率判定  更新处方推荐有效率设置
        UpdateEffectiveRateRequest request = new UpdateEffectiveRateRequest()
                .setPresRecomId(prescriptionRecom.getId())
                .setCustomEfficiency(addVO.getCustomEfficiency())
                .setEffectiveValueSwitch(addVO.getEffectiveValueSwitch())
                .setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .setPrescriptionSn(prescriptionRecom.getPrescriptionSn())
                .setEffectiveDoctorShowSwitch(addVO.getEffectiveDoctorShowSwitch());
        bigDataService.updateEffectiveRate(request);

        prescriptionOperationLogService.addOperationLogAsync(prescriptionRecom.getId().toString(), OperationPrescriptionTypeEnum.RECOMMEND.getCode(), UserUtils.getUser().getUsername(), SAFE_SLEEP, OperateTypeEnum.INSERT.getCode());

        // 新增推荐处方后，需要增加默认的推荐处方政策信息
        savePrescriptionRecommendPolicy(prescriptionRecom);
    }

    private void checkDoctorRecommendRepeat(PrescriptionRecomAddVO addVO) {
        if (addVO.getPrescriptionSource().equals(PrescriptionSourceTypeEnum.DOCTOR.getValue())) {
            AssertUtils.notTrue(addVO.getDoctorId() == null || addVO.getDoctorId() <= 0, "医生类型推荐处方医生信息不能为空");
            // 医生类型的推荐处方，需要校验自荐医生是否有重复的药品组合
            List<PrescriptionRecom> list = this.list(Wrappers.<PrescriptionRecom>lambdaQuery().eq(PrescriptionRecom::getDoctorId, addVO.getDoctorId())
                    .eq(PrescriptionRecom::getPrescriptionSource, PrescriptionSourceTypeEnum.DOCTOR.getValue()).select(PrescriptionRecom::getId));
            if (CollectionUtil.isNotEmpty(list)) {
                String addMedicineStr = addVO.getMedicines().stream().sorted(Comparator.comparing(WesternMedicineVO::getMedicineId)).map(x -> String.format("%s-%s", x.getMedicineId(), x.getMedicineNum())).collect(Collectors.joining(";"));

                List<Long> prescriptionRecomIds = list.stream().map(PrescriptionRecom::getId).collect(Collectors.toList());
                List<PrescriptionRecomDetail> recomDetailList = prescriptionRecomDetailMapper.selectByRecomIds(prescriptionRecomIds);
                Map<Long, List<PrescriptionRecomDetail>> prescriptionRecomDetailMap = recomDetailList.stream().collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId));
                for (Long prescriptionRecommendId : prescriptionRecomDetailMap.keySet()) {
                    List<PrescriptionRecomDetail> prescriptionRecomDetails = prescriptionRecomDetailMap.get(prescriptionRecommendId);
                    if (CollectionUtil.isNotEmpty(prescriptionRecomDetails)) {
                        String medicineDetailStr = prescriptionRecomDetails.stream().sorted(Comparator.comparing(PrescriptionRecomDetail::getMedicineId)).map(x -> String.format("%s-%s", x.getMedicineId(), x.getMedicineNum())).collect(Collectors.joining(";"));
                        AssertUtils.notTrue(medicineDetailStr.equals(addMedicineStr), "医生类型推荐处方，自荐医生有重复的药品组合，请重新选择");
                    }
                }
            }
        }
    }

    private void savePrescriptionRecommendPolicy(PrescriptionRecom prescriptionRecom) {
        SaveOrUpdatePrescriptionRecommendPolicyRequest recommendPolicyRequest = SaveOrUpdatePrescriptionRecommendPolicyRequest.builder()
                .agencyId(Long.valueOf(prescriptionRecom.getAgencyId()))
                .skuCode(prescriptionRecom.getPrescriptionSn())
                .build();
        JwtUser jwtUser = UserUtils.getUser();
        recommendPolicyRequest.setOperatorId(jwtUser.getId());
        recommendPolicyRequest.setOperatorName(jwtUser.getUsername());
        ResultVO<Void> voidResultVO = incentiveManageRemoteApi.saveOrUpdatePrescriptionRecommendPolicy(recommendPolicyRequest);
        if (Objects.isNull(voidResultVO) || !voidResultVO.isSuccess()) {
            log.error("保存推荐处方的默认政策信息失败，参数为：{}，响应值为：{}", JSONUtil.toJsonStr(recommendPolicyRequest), JSONUtil.toJsonStr(voidResultVO));
        }
    }

    private void validateAddParam(PrescriptionRecomAddVO addVO) throws BusinessException {
        if (addVO.getSuggestWeight() < 1 || addVO.getSuggestWeight() > 9999999) {
            throw new BusinessException("推荐排序参数有误");
        }

        Assert.isTrue(Objects.nonNull(addVO.getSuggestionCycleEnd())||Objects.nonNull(addVO.getSuggestionCycleBegin()),()->new BusinessException("推荐周期不得为空"));
    }

    private void insertDetailAndDiagnosisWestern(Integer agencyId, List<Diagnosis> diagnoses, List<WesternMedicineVO> medicines,
                                                 Map<String, Medicine> medicineMap, Map<String, MedicineUsageDTO> skuCodeMedicineUsageDTOMap,
                                                 PrescriptionRecom prescriptionRecom, String userName, Date nowTime, boolean insertMedicineFlag) {
        if (insertMedicineFlag) {
            List<PrescriptionRecomDetail> list = new ArrayList<>();

            Map<Long, RecommendSkuBO> recommendSkuMap = getRecommendSkuBOMap(agencyId, medicines);

            for (WesternMedicineVO medicine : medicines) {
                String medicineCode = "";
                String medicineName = "";
                RecommendSkuBO recommendSkuBO = recommendSkuMap.get(medicine.getMedicineId());
                AssertUtils.notTrue(recommendSkuBO == null, "药品未维护用法用量");
                if (medicineMap.containsKey(medicine.getMedicineCode())) {
                    Medicine oldMedicine = medicineMap.get(medicine.getMedicineCode());
                    medicineCode = oldMedicine.getMedicineCode();
                    medicineName = oldMedicine.getMedicineName();
                } else if (skuCodeMedicineUsageDTOMap.containsKey(medicine.getMedicineCode())) {
                    MedicineUsageDTO medicineUsageDTO = skuCodeMedicineUsageDTOMap.get(medicine.getMedicineCode());
                    medicineCode = medicineUsageDTO.getSkuCode();
                    medicineName = medicineUsageDTO.getSkuName();
                }

                PrescriptionRecomDetail detail = new PrescriptionRecomDetail();
                detail.setRecomType(ChineseConstant.WESTERN);
                detail.setAgencyId(agencyId);
                detail.setPrescriptionRecomId(prescriptionRecom.getId());
                Long medicineId = medicine.getMedicineId();
                detail.setMedicineId(medicineId);
                detail.setMedicineCode(medicineCode);
                detail.setMedicineName(medicineName);
                detail.setMedicineNum(medicine.getMedicineNum());
                detail.setMedicineCycle(medicine.getMedicineCycle());
                detail.setMedicineCycleUnit(medicine.getMedicineCycleUnit());
                detail.setMedicineGrams(BigDecimal.ZERO);
                detail.setCreatedBy(userName);
                detail.setChangedBy(userName);
                detail.setCreatedAt(nowTime);
                detail.setChangedAt(nowTime);
                detail.setVersion(0);
                detail.setInvalid(0);

                String usagesJson = buildUsagesJsonByRecommendSkuBO(recommendSkuBO, detail);
                AssertUtils.notTrue(StrUtil.isEmpty(usagesJson), "药品维护用法用量信息不完整");
                detail.setUsagesJson(usagesJson);
                list.add(detail);
            }

            if (CollectionUtils.isNotEmpty(list)) {
                prescriptionRecomDetailMapper.insertBatch(list);
            }
        }

        List<PrescriptionRecomDiagnosis> diagnosisList = new ArrayList<>();
        for (Diagnosis diagnosis : diagnoses) {
            PrescriptionRecomDiagnosis prescriptionRecomDiagnosis = new PrescriptionRecomDiagnosis();
            prescriptionRecomDiagnosis.setRecomType(diagnosis.getChinese());
            prescriptionRecomDiagnosis.setAgencyId(agencyId);
            prescriptionRecomDiagnosis.setPrescriptionRecomId(prescriptionRecom.getId());
            prescriptionRecomDiagnosis.setDiagnosisId(diagnosis.getId());
            prescriptionRecomDiagnosis.setDiagnosisName(diagnosis.getName());
            prescriptionRecomDiagnosis.setCreatedBy(userName);
            prescriptionRecomDiagnosis.setChangedBy(userName);
            prescriptionRecomDiagnosis.setCreatedAt(nowTime);
            prescriptionRecomDiagnosis.setChangedAt(nowTime);
            prescriptionRecomDiagnosis.setVersion(0);
            prescriptionRecomDiagnosis.setInvalid(0);
            diagnosisList.add(prescriptionRecomDiagnosis);
        }
        prescriptionRecomDiagnosisMapper.insertBatch(diagnosisList);
    }

    private String buildUsagesJsonByRecommendSkuBO(RecommendSkuBO recommendSkuBO, PrescriptionRecomDetail detail) {

        String usages = generateUsages(recommendSkuBO, detail.getMedicineCycle(), detail.getMedicineCycleUnit());
        PrescriptionRecomUsageBO usagesEntity = new PrescriptionRecomUsageBO()
                .setUsages(usages)
                .setDosageCount(recommendSkuBO.getDosageCount())
                .setDosageCycle(recommendSkuBO.getDosageCycle().toString())
                .setDosageCycleUnit(recommendSkuBO.getDosageCycleUnit())
                .setDrugCycle(detail.getMedicineCycle().toString())
                .setDrugCycleUnit(detail.getMedicineCycleUnit())
                .setEachDosageCount(recommendSkuBO.getEachDosageCount())
                .setQuantityUnit(recommendSkuBO.getQuantityUnit())
                // .setUsageFullName(detail.get)
                .setUsageMethod(recommendSkuBO.getUsageMethod())
                .setUsageTime(recommendSkuBO.getUsageTime())
                .setEachDoseUnit(recommendSkuBO.getEachDoseUnit());
        return JSONUtil.toJsonStr(usagesEntity);
    }

    private String generateUsages(RecommendSkuBO recommendSkuBO, Double medicineCycle, String medicineCycleUnit) {
        //用法用量拼接
        StringBuilder sb = new StringBuilder();
        if (recommendSkuBO.getDosageCycleUnit() == null
                || recommendSkuBO.getDosageCycle() == null
                || recommendSkuBO.getDosageCount() == null
                || recommendSkuBO.getEachDosageCount() == null
                || recommendSkuBO.getEachDoseUnit() == null
                || recommendSkuBO.getUsageTime() == null
                || recommendSkuBO.getUsageMethod() == null) {
            return StrUtil.EMPTY;
        }
        if (StrUtil.isNotBlank(recommendSkuBO.getUsages())) {
            sb.append(recommendSkuBO.getUsages());
        } else {
            if ("需要时".equals(recommendSkuBO.getDosageCycleUnit()) || "必要时".equals(recommendSkuBO.getDosageCycleUnit())) {
                sb.append(recommendSkuBO.getDosageCycleUnit());
            } else {
                if (!"隔日".equals(recommendSkuBO.getDosageCycleUnit())) {
                    sb.append("每");
                }
                if (!"1d".equals(recommendSkuBO.getDosageCycle())) {
                    sb.append(subZeroAndDot(recommendSkuBO.getDosageCycle().toString()));
                }
                sb.append(recommendSkuBO.getDosageCycleUnit());
                sb.append(recommendSkuBO.getDosageCount());
                sb.append("次");
            }
        }
        sb.append("，");
        sb.append("每次" + recommendSkuBO.getEachDosageCount() + recommendSkuBO.getEachDoseUnit() + "，");
        sb.append(recommendSkuBO.getUsageTime() + recommendSkuBO.getUsageMethod() + "，");
        sb.append("周期" + subZeroAndDot(medicineCycle.toString()) + medicineCycleUnit);
        return sb.toString();
    }

    public String subZeroAndDot(String s) {
        if (s.indexOf(".") > 0) {
            s = s.replaceAll("0+?$", "");// 去掉多余的0
            s = s.replaceAll("[.]$", "");// 如最后一位是.则去掉
        }
        return s;
    }

    private Map<Long, RecommendSkuBO> getRecommendSkuBOMap(Integer agencyId, List<WesternMedicineVO> medicines) {
        List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
        for (WesternMedicineVO medicine : medicines) {
            recommendSkuInfoList.add(RecommendSkuInfo.builder()
                    .skuId(medicine.getMedicineId())
                    .quantity(medicine.getMedicineNum())
                    .build());
        }
        RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                .enableCompatibleOld(Boolean.TRUE)
                .agencyId(agencyId)
                .recommendSkuInfoList(recommendSkuInfoList)
                .build();
        return productBussinessRemoteApi.getRecommendSkuMap(recommendSkuRequest).getData();
    }

    private String buildUsagesJsonByMedicineUsageDTO(MedicineUsageDTO medicineUsageDTO) {
        PrescriptionRecomUsageBO usagesEntity = new PrescriptionRecomUsageBO()
                .setUsages(medicineUsageDTO.getMedicineUsage("，"))
                .setDosageCount(medicineUsageDTO.getDosageCount().toString())
                .setDosageCycle(medicineUsageDTO.getDosageCycle().toString())
                .setDosageCycleUnit(medicineUsageDTO.getDosageCycleUnit())
                .setDrugCycle(medicineUsageDTO.getMedicationCycle().toString())
                .setDrugCycleUnit(medicineUsageDTO.getDosageCycleUnit())
                .setEachDosageCount(medicineUsageDTO.getEachDosageCount())
                .setQuantityUnit(medicineUsageDTO.getPackingUnit())
                .setUsageFullName("")
                .setUsageMethod(medicineUsageDTO.getUsageMethod())
                .setUsageTime(medicineUsageDTO.getUsageTime())
                .setEachDoseUnit(medicineUsageDTO.getEachDoseUnit());
        return JSONUtil.toJsonStr(usagesEntity);
    }


    private void savePrescriptionBusinessRelationList(List<PrescriptionBusinessRelationRequest> prescriptionBusinessRelationRequests, PrescriptionRecom prescriptionRecom) {
        for (PrescriptionBusinessRelationRequest request : prescriptionBusinessRelationRequests) {
            Assert.isTrue(Objects.nonNull(request.getRelationBusinessCode()));
            Assert.isTrue(Objects.nonNull(request.getRelationNum()));
            request.setBusinessCode(prescriptionRecom.getPrescriptionSn());
            request.setBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
            request.setRelationBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        }
        //如果为空删除原数据
        if (CollectionUtils.isEmpty(prescriptionBusinessRelationRequests)){
            recommendFeignClientPro.deleteByBusinessCode(prescriptionRecom.getPrescriptionSn());
            return;
        }
        recommendFeignClientPro.updatePrescriptionBusinessRelationsByBusinessCode(prescriptionBusinessRelationRequests);
    }


    @Override
    public void initPrescriptionSn(){
        List<PrescriptionRecom> prescriptionRecomList = prescriptionRecomMapper.selectAll();
        prescriptionRecomList = prescriptionRecomList.stream().filter(i->{
            return  Objects.isNull(i.getPrescriptionSn()) || StringUtils.isBlank(i.getPrescriptionSn());
        }).collect(Collectors.toList());
        Integer size = prescriptionRecomList.size();
        log.info("一共:{}天数据需要处理",size);

        List<GenerateCombinedProductCodeDTO> combinedProductCodeDTOS = new ArrayList<>();
        for (PrescriptionRecom prescriptionRecom : prescriptionRecomList) {
            GenerateCombinedProductCodeDTO generateCombinedProductCodeDTO = GenerateCombinedProductCodeDTO.builder()
                    .id(prescriptionRecom.getId())
                    .code(ProductTypeEnum.PRESCRIPTION_RECOMMEND.getCode())
                    .date(prescriptionRecom.getCreatedAt())
                    .build();
            combinedProductCodeDTOS.add(generateCombinedProductCodeDTO);
        }
        Map<Long,GenerateCombinedProductCodeDTO>  combinedProductCodeDTOSSnList =  productRemotePlus.generateCombinedProductCode(combinedProductCodeDTOS).stream().collect(Collectors.toMap(GenerateCombinedProductCodeDTO::getId,i->i,(k1,k2)->k2));

        for (PrescriptionRecom prescriptionRecom:prescriptionRecomList){
            log.info("开始处理第:{}",size);
            if (combinedProductCodeDTOSSnList.get(prescriptionRecom.getId())==null || StringUtils.isBlank(combinedProductCodeDTOSSnList.get(prescriptionRecom.getId()).getSn())){
                continue;
            }
            String sn = combinedProductCodeDTOSSnList.get(prescriptionRecom.getId()).getSn();
            prescriptionRecom.setPrescriptionSn(sn);
            prescriptionRecomMapper.updateSnById(prescriptionRecom.getPrescriptionSn(),prescriptionRecom.getId());
            size--;
        }
    }

    private String getPrescriptionRecomSn(){
        GenerateCombinedProductCodeDTO generateCombinedProductCodeDTO = GenerateCombinedProductCodeDTO.builder()
                .code(ProductTypeEnum.PRESCRIPTION_RECOMMEND.getCode())
                .date(new Date())
                .build();
        List<GenerateCombinedProductCodeDTO> combinedProductCodeDTOS  = productRemotePlus.generateCombinedProductCode(Collections.singletonList(generateCombinedProductCodeDTO));
        Assert.isTrue(Objects.nonNull(combinedProductCodeDTOS)&&Objects.nonNull(combinedProductCodeDTOS.get(0))&&StringUtils.isNotBlank(combinedProductCodeDTOS.get(0).getSn()));
        return combinedProductCodeDTOS.get(0).getSn();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(PrescriptionRecomEditVO editVO) throws BusinessException {
        // 医生自荐推荐处方  不允许编辑
        AssertUtils.notTrue(editVO.getId() == null, "推荐处方ID不能为空");
         PrescriptionRecom prescriptionRecom = prescriptionRecomMapper.getById(editVO.getId());
        AssertUtils.notTrue(prescriptionRecom == null, "推荐处方不存在");
//        AssertUtils.notTrue(prescriptionRecom.getPrescriptionSource() == 2, "医生自荐推荐处方不允许编辑");

        List<Diagnosis> diagnoses = editVO.getDiagnoses();
        if (diagnoses.stream().filter(i -> Objects.equals(i.getChinese(), 1)).count() > diagnosisLimit) {
            throw new BusinessException("西医诊断数量不能超过" + diagnosisLimit + "个");
        }
        if (diagnoses.stream().filter(i -> Objects.equals(i.getChinese(), 2)).count() > chineseDiagnosisLimit) {
            throw new BusinessException("中医证型数量不能超过" + chineseDiagnosisLimit + "个");
        }
        Assert.isTrue(Objects.nonNull(editVO.getSuggestionCycleEnd())||Objects.nonNull(editVO.getSuggestionCycleBegin()),()->new BusinessException("推荐周期不得为空"));
        // 时间范围默认值
        editVO.setSuggestionCycleBegin(Objects.nonNull(editVO.getSuggestionCycleBegin())?editVO.getSuggestionCycleBegin():0);
        editVO.setSuggestionCycleEnd(Objects.nonNull(editVO.getSuggestionCycleEnd())?editVO.getSuggestionCycleEnd():0);
        checkDiagnoses(diagnoses.stream().filter(i->Objects.equals(i.getChinese(),ChineseConstant.WESTERN)).collect(Collectors.toList()), ChineseConstant.WESTERN);
        checkDiagnoses(diagnoses.stream().filter(i->Objects.equals(i.getChinese(),ChineseConstant.CHINESE)).collect(Collectors.toList()), ChineseConstant.CHINESE);

        Assert.isTrue(CollectionUtils.isNotEmpty(editVO.getMedicines()) || CollectionUtils.isNotEmpty(editVO.getPrescriptionBusinessRelationRequests()), () -> new com.drstrong.health.common.exception.BusinessException("药品和协定方信息不能都为空"));
        List<WesternMedicineVO> medicines = new ArrayList<>();
        Map<String, Medicine> medicineMap = new HashMap<>();
        Map<String, MedicineUsageDTO> skuCodeMedicineUsageDTOMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(editVO.getMedicines())) {
            medicines = editVO.getMedicines();
            medicineMap = checkMedicine(medicines);
            // 供应链3.2 兼容新老系统的sku
            skuCodeMedicineUsageDTOMap = queryMedicineUsageByCodes(medicineMap, medicines);
            checkHasMedicineUsage(medicineMap, skuCodeMedicineUsageDTOMap);
        }

        //校验自荐医生
        checkSelfRecommendDoctor(editVO.getSelfRecommendDoctorInfo());

        //校验处方名称重复
        checkPrescriptionRecomRepeat(editVO.getName(), editVO.getId());
        Assert.isFalse(Objects.nonNull(editVO.getPrescriptionBusinessRelationRequests()) && editVO.getPrescriptionBusinessRelationRequests().size() > 5,()->new com.drstrong.health.common.exception.BusinessException("协定方数量过多"));
        Assert.isFalse(Objects.nonNull(editVO.getMedicines()) && editVO.getMedicines().size() > 5,()->new com.drstrong.health.common.exception.BusinessException("西药数量过多"));
        String sn = prescriptionRecom.getPrescriptionSn();
//        try {
//            String medicineTypeInfoIdStr = prescriptionRecomMapper.selectByMedicineTypeInfoId(prescriptionRecom.getId());
//            prescriptionRecom.setMedicineTypeInfo(StringUtils.isNotBlank(medicineTypeInfoIdStr)?JSONArray.parseArray(medicineTypeInfoIdStr, Integer.class):null);
//        }catch (Exception e){
//            log.info("药品类型json转换失败 id:{}",prescriptionRecom.getId());
//        }

        // 校验是否可编辑
        checkUpdatePermissions(editVO, prescriptionRecom, sn);
//        recordModifyHistory(prescriptionRecom);
        BeanUtils.copyProperties(editVO, prescriptionRecom);
        prescriptionRecom.setSelfRecommendDoctorInfoIds(JSONArray.toJSONString(editVO.getSelfRecommendDoctorInfo()));
        prescriptionRecom.setRecommendReference(JSONObject.toJSONString(CollectionUtils.isNotEmpty(editVO.getRecommendReference())?editVO.getRecommendReference():Collections.emptyList()));
        prescriptionRecom.setPrescriptionTaboo("");
        StringBuilder sb = generateUsageDosage(medicines, medicineMap, skuCodeMedicineUsageDTOMap);
        prescriptionRecom.setUsageDosage(sb.toString());
        String userName = UserUtils.getUserName();
        prescriptionRecom.setChangedBy(userName);
        Date nowTime = new Date();
        prescriptionRecom.setChangedAt(nowTime);
        prescriptionRecom.setPrescriptionSn(sn);
        //去掉图片域名
        if(CollectionUtils.isNotEmpty(editVO.getImageUrl())){
            List<String> imageUrl = editVO.getImageUrl();
            //去掉图片域名
            String url = imageUrl.stream().map(e -> e.replace(qiniuDomain, "")).collect(Collectors.joining(","));
            prescriptionRecom.setImageUrl(url);
        }else {
            prescriptionRecom.setImageUrl("");
        }
        prescriptionRecom.setSingleTreatmentDays(editVO.getSingleTreatmentDays());
        // 当由医生类型改为平台类型时，去掉医生id
        if (editVO.getPrescriptionSource() == 0) {
            prescriptionRecom.setDoctorId(0L);
        }
        if (CollUtil.isNotEmpty(editVO.getPrescriptionCategory())){
            List<Long> ids = editVO.getPrescriptionCategory().stream().map(FrontCategoryVO::getId).collect(Collectors.toList());
            //设置分类id列表
            prescriptionRecom.setFrontCategoryInfo(ids);
        }


//        if (ObjectUtil.equals(prescriptionRecom.getAuditStatus(), PrescriptionRecomStatusEnum.REFUSE.getVale())) {
//            //判断是否发生过修改，是则改为待审核状态
//            if (checkIsModify(editVO)) {
//                log.info("推荐处方内容更改,修改状态为待审核,preSn:{},auditStatus:{}", prescriptionRecom.getPrescriptionSn(), prescriptionRecom.getAuditStatus());
//                prescriptionRecom.setAuditStatus(PrescriptionRecomStatusEnum.TO_AUDIT.getVale());
//                completePrescriptionRecomDenied(prescriptionRecom, PrescriptionRecomStatusEnum.TO_AUDIT.getDesc());
//            }
//        }
        log.info("更新处方推荐开始: jsonString={}, list={}, prescriptionRecom={}", JSONArray.toJSONString(editVO.getSelfRecommendDoctorInfo()), editVO.getSelfRecommendDoctorInfo(), prescriptionRecom);
        prescriptionRecomMapper.updateById(prescriptionRecom);

        // 药品可编辑时才删除  而后新增  否则不处理
        if (editVO.isMedicineCanModify()) {
            prescriptionRecomDetailMapper.deleteByPrescriptionRecomId(editVO.getId());
        }
        prescriptionRecomDiagnosisMapper.deleteByPrescriptionRecomId(editVO.getId());

        insertDetailAndDiagnosisWestern(editVO.getAgencyId(), diagnoses, medicines, medicineMap, skuCodeMedicineUsageDTOMap, prescriptionRecom, userName, nowTime, editVO.isMedicineCanModify());
        if (editVO.getMedicineTypeInfo().contains(ProductTypeEnum.AGREEMENT.getCode()) || CollectionUtils.isEmpty(editVO.getPrescriptionBusinessRelationRequests())){
            if (editVO.isMedicineCanModify()) {
                savePrescriptionBusinessRelationList(editVO.getPrescriptionBusinessRelationRequests(),prescriptionRecom);
            }
        }
        List<PrescriptionRecomDetail> detailList = prescriptionRecomDetailMapper.selectByRecomId(prescriptionRecom.getId());
        prescriptionRecomEffectiveService.effectivePrescriptionRecom(prescriptionRecom, detailList);

        // @Since 2023-9-18 有效率判定  更新处方推荐有效率设置
        UpdateEffectiveRateRequest request = new UpdateEffectiveRateRequest()
                .setPresRecomId(editVO.getId())
                .setCustomEfficiency(editVO.getCustomEfficiency())
                .setEffectiveValueSwitch(editVO.getEffectiveValueSwitch())
                .setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .setPrescriptionSn(sn)
                .setEffectiveDoctorShowSwitch(editVO.getEffectiveDoctorShowSwitch());
        bigDataService.updateEffectiveRate(request);

        prescriptionOperationLogService.addOperationLogAsync(prescriptionRecom.getId().toString(), OperationPrescriptionTypeEnum.RECOMMEND.getCode(), UserUtils.getUser().getUsername(), SAFE_SLEEP, OperateTypeEnum.UPDATE.getCode());
    }

    private void checkUpdatePermissions(PrescriptionRecomEditVO editVO, PrescriptionRecom prescriptionRecom, String sn) throws BusinessException {
        AssertUtils.notTrue(!ChineseConstant.WESTERN.equals(prescriptionRecom.getRecomType()), "参数错误");
        AssertUtils.notTrue(!editVO.getPrescriptionSource().equals(prescriptionRecom.getPrescriptionSource()), "来源不可修改");
        AssertUtils.notTrue(!Objects.equals(editVO.getDoctorId() == null ? 0 : editVO.getDoctorId(), prescriptionRecom.getDoctorId()), "关联医生不可修改");

        // 平台类型
        if (prescriptionRecom.getPrescriptionSource().equals(PrescriptionSourceTypeEnum.PLATFORM.getValue())) {
            // 使用后 互联网医院不可修改
            if (Objects.equals(prescriptionRecom.getUsed(),1) && isIssue(sn)) {
                AssertUtils.notTrue(!editVO.getAgencyId().equals(prescriptionRecom.getAgencyId()) , "推荐处方被使用后互联网医院不可修改");
                // 药品组合不允许修改
                compareObjects(editVO, prescriptionRecom, "该推荐处方已被开具，无法修改药方内容");
                editVO.setMedicineCanModify(false);
            }
            try {
                Date defaultDate = new SimpleDateFormat("yyyy-MM-dd").parse("2010-01-01");
                AssertUtils.notTrue(!editVO.getAgencyId().equals(prescriptionRecom.getAgencyId()) && prescriptionRecom.getFirstUseTime().after(defaultDate), "上架后互联网医院不可修改");
            } catch (ParseException e) {
                log.error("defaultDate new Exception");
            }
        }

        // 医生类型  互联网医院/来源/关联医生/药品组合/推荐文献/疗程周期的结束字段/关联推荐医生
        if (prescriptionRecom.getPrescriptionSource().equals(PrescriptionSourceTypeEnum.DOCTOR.getValue())) {
            AssertUtils.notTrue(!editVO.getAgencyId().equals(prescriptionRecom.getAgencyId()), "医生推荐处方 互联网医院不可修改");


            String editRecommendReference = JSONObject.toJSONString(CollectionUtils.isNotEmpty(editVO.getRecommendReference()) ? editVO.getRecommendReference() : Collections.emptyList());
            AssertUtils.notTrue(!StrUtil.equals(editRecommendReference, prescriptionRecom.getRecommendReference()), "医生推荐处方 推荐文献不可修改");

            AssertUtils.notTrue(!CollectionUtil.isEqualList(editVO.getSelfRecommendDoctorInfo(), prescriptionRecom.getSelfRecommendDoctorInfo()), "医生推荐处方 关联推荐医生不可修改");
            AssertUtils.notTrue(!Objects.equals(editVO.getSuggestionCycleEnd(), prescriptionRecom.getSuggestionCycleEnd()), "医生推荐处方 疗程周期的结束字段不可修改");

            // 药品组合不允许重复
            compareObjects(editVO, prescriptionRecom, "医生推荐处方 不能修改药品组合");
            editVO.setMedicineCanModify(false);
        }
    }

    public static void main(String[] args) {
        // 示例数据
        List<Long> list1 = Arrays.asList(1L, 2L, 3L, 6042481L);
        List<Long> list2 = Arrays.asList(1L, 2L, 3L, 6042481L);
        List<Long> list3 = new ArrayList<>();

        // 打印两个列表的内容
        System.out.println("list1: " + list1);
        System.out.println("list2: " + list2);

        // 使用 Hutool 的 CollectionUtil.isEqualList 进行比较
        boolean isEqual1 = CollectionUtil.isEqualList(list3, list3);
        boolean isEqual2 = CollectionUtil.isEqualList(list2, new ArrayList<>());
        boolean isEqual3 = CollectionUtil.isEqualList(list3, null);
        boolean isEqual4 = CollectionUtil.isEqualList(null, null);
        System.out.println("Lists are equal: " + isEqual1);
        System.out.println("Lists are equal: " + isEqual2);
        System.out.println("Lists are equal: " + isEqual3);
        System.out.println("Lists are equal: " + isEqual4);
    }

    @Override
    public void checkSelfRecommendDoctor(List<Long> doctorUcIds) throws BusinessException {
        if (CollUtil.isNotEmpty(doctorUcIds)) {
            List<com.drstrong.health.user.vo.doctor.DoctorVO> doctorVOList = userRemoteApiPlus.selectDoctorByUcUserIds(doctorUcIds);
            Map<Long, com.drstrong.health.user.vo.doctor.DoctorVO> doctorMap = doctorVOList.stream().collect(Collectors.toMap(com.drstrong.health.user.vo.doctor.DoctorVO::getUcUserId, i -> i));
            boolean anyDoctorNotExist = doctorUcIds.stream().anyMatch(ucId -> !doctorMap.containsKey(ucId));
            if (anyDoctorNotExist) {
                throw new BusinessException("自荐医生不存在");
            }
        }
    }

    @Override
    public Integer getRecommendedPrescriptionSort(QueryRecommendPrescriptionSortReq queryRecommendPrescriptionSortReq) throws BusinessException {
        if (CollectionUtils.isEmpty(queryRecommendPrescriptionSortReq.getChineseDiagnosisVOList()) && CollectionUtils.isEmpty(queryRecommendPrescriptionSortReq.getWesternDiagnosisVOList())) {
            throw new BusinessException("诊断和中医证型不能同时为空");
        }
        return recommendFeignClientPro.getRecommendedPrescriptionSort(queryRecommendPrescriptionSortReq);
    }

    public void compareObjects(PrescriptionRecomEditVO editVO, PrescriptionRecom prescriptionRecom, String message) throws BusinessException {

        List<PrescriptionRecomDetail> detailsByRecomId = prescriptionRecomDetailMapper.selectByRecomId(editVO.getId());
        // 西药集合
        if (CollUtil.isNotEmpty(detailsByRecomId)) {
            String codeInDb = detailsByRecomId.stream().sorted(Comparator.comparing(PrescriptionRecomDetail::getMedicineId)).map(x -> String.format("%s-%s-%s-%s", x.getMedicineId(), x.getMedicineNum(), x.getMedicineCycle(), x.getMedicineCycleUnit())).collect(Collectors.joining(";"));
            String westCode = editVO.getWestCode();
            log.info("codeInDb:{}, westCode:{}", codeInDb, westCode);
            if (!codeInDb.equalsIgnoreCase(westCode)) {
                throw new com.naiterui.ehp.bp.support.exception.BusinessException(20240326, message);
            }
        }

        List<PrescriptionBusinessRelation> prescriptionBusinessRelations = prescriptionRecomDetailMapper.queryRecommendPrescriptionRelationPrescription(prescriptionRecom.getPrescriptionSn());
        if (CollUtil.isNotEmpty(prescriptionBusinessRelations)) {
            String codeInDb = prescriptionBusinessRelations.stream().sorted(Comparator.comparing(PrescriptionBusinessRelation::getRelationBusinessCode)).map(x -> String.format("%s-%s", x.getRelationBusinessCode(), x.getRelationNum())).collect(Collectors.joining(";"));
            log.info("协定方 codeInDb:{}, westCode:{}", codeInDb, editVO.getProtocolCode());
            if (!codeInDb.equalsIgnoreCase(editVO.getProtocolCode())) {
                throw new com.naiterui.ehp.bp.support.exception.BusinessException(20240326, message);
            }
        }


        // Compare medicineTypeInfo
//        if ((editVO.getMedicineTypeInfo() == null && !prescriptionRecom.getMedicineTypeInfo().isEmpty())
//                || (prescriptionRecom.getMedicineTypeInfo() == null && !editVO.getMedicineTypeInfo().isEmpty())
//                || (editVO.getMedicineTypeInfo() != null && prescriptionRecom.getMedicineTypeInfo() != null
//                &&(!new HashSet<>(editVO.getMedicineTypeInfo()).containsAll(prescriptionRecom.getMedicineTypeInfo()) || !new HashSet<>(prescriptionRecom.getMedicineTypeInfo()).containsAll(editVO.getMedicineTypeInfo()))
//        )) {
//            throw new BusinessException(20240326, "MedicineTypeInfo are not equal.");
//        }

        if (!Objects.equals(prescriptionRecom.getAgencyId(),editVO.getAgencyId())) {
            throw new BusinessException("agencyId are not equal.");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateStatus(PrescriptionRecomUpdateStatusVO updateStatusVO) throws BusinessException {
        PrescriptionRecom prescriptionRecom = prescriptionRecomMapper.selectById(updateStatusVO.getId());
        if (prescriptionRecom == null || prescriptionRecom.getDelFlag() == 1) {
            throw new BusinessException("参数错误");
        }
        List<PrescriptionRecomDetail> detailList = prescriptionRecomDetailMapper.selectByRecomId(prescriptionRecom.getId());
        prescriptionRecomEffectiveService.effectivePrescriptionRecom(prescriptionRecom, detailList);
        if (Objects.equals(updateStatusVO.getStatus(),0) && Objects.equals(prescriptionRecom.getEffective(),0)){
            return Boolean.FALSE;
        }
        prescriptionRecomMapper.updateStatus(updateStatusVO.getId(), updateStatusVO.getStatus(), new Date(), UserUtils.getUserName());

        Integer operateType = OperateTypeEnum.UN_USE.getCode();
        if (Objects.equals(updateStatusVO.getStatus(), 0)) {
            Boolean isFirstUse = ObjectUtil.equals(prescriptionRecom.getUsed(), 0) && ObjectUtil.equals(updateStatusVO.getStatus(), 0);
            LambdaUpdateWrapper<PrescriptionRecom> updateWrapper = Wrappers.<PrescriptionRecom>lambdaUpdate()
                    .eq(PrescriptionRecom::getId, updateStatusVO.getId())
                    .set(PrescriptionRecom::getUsed, 1)
                    .set(isFirstUse, PrescriptionRecom::getFirstUseTime, DateUtil.getCurrentDate())
                    .set(PrescriptionRecom::getChangedAt, DateUtil.getCurrentDate())
                    .set(PrescriptionRecom::getChangedBy, UserUtils.getUserName());
            this.update(updateWrapper);
            operateType = OperateTypeEnum.USE.getCode();

            if (isFirstUse && ObjectUtil.isNotNull(prescriptionRecom.getDoctorId()) && ObjectUtil.equals(prescriptionRecom.getAuditStatus(), PrescriptionRecomStatusEnum.PASS.getVale())) {
                try {
                    //推送BD系统消息
                    com.drstrong.health.user.vo.doctor.DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(prescriptionRecom.getDoctorId());
                    Map<Long, BsUserDoctorVO> doctorBindBdInfoMap = getDoctorBindBdInfo(Collections.singletonList(prescriptionRecom.getDoctorId()));
                    sendBatchLeTaoMsg(doctorVO, prescriptionRecom.getName(), doctorBindBdInfoMap, UserUtils.getUser().getId());
                } catch (Exception e) {
                    log.error("推荐处方上架推送bd系统消息异常,preId:{}", prescriptionRecom.getId());
                }
            }
        }
        prescriptionRecomDetailMapper.updateStatus(updateStatusVO.getId(), updateStatusVO.getStatus());
        prescriptionRecomDiagnosisMapper.updateStatus(updateStatusVO.getId(), updateStatusVO.getStatus());

        // 处理记录操作日志
        prescriptionOperationLogService.addOperationLogAsync(prescriptionRecom.getId().toString(), OperationPrescriptionTypeEnum.RECOMMEND.getCode(),
                UserUtils.getUser().getUsername(), operateType, "", null);
        return Boolean.TRUE;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void medicineReplace(PrescriptionRecomWesternMedicineReplaceVO replaceVO) throws BusinessException {
        Long originalMedicineId = replaceVO.getOriginalMedicineId();
        WesternMedicineVO medicineVO = replaceVO.getMedicine();
        List<Long> recomIdList = prescriptionRecomDetailMapper.selectRecomIdByMedicineId(replaceVO.getOriginalMedicineId());
        if (CollectionUtils.isEmpty(recomIdList)) {
            throw new BusinessException("根据药品查找不到要替换的推荐处方");
        }
        if (medicineVO != null) {
            BeanValidatorUtil.check(medicineVO);
            Long replaceMedicineId = medicineVO.getMedicineId();
            List<Long> ids = new ArrayList<>();
            ids.add(originalMedicineId);
            ids.add(replaceMedicineId);
            //List<Medicine> westernMedicines = prescriptionRecomMapper.selectAllWesternMedicineByIds(ids);
            List<MedicineUsageDetailVO> medicineUsageDetailVOS = productBussinessRemoteApi.getMedicineUsageDetail(ids, AgencyConstant.ALL_AGENCY).getData();
            if (medicineUsageDetailVOS.size() < 2) {
                throw new BusinessException("参数异常");
            }
            Map<Long, MedicineUsageDetailVO> medicineMap = medicineUsageDetailVOS.stream().collect(Collectors.toMap(MedicineUsageDetailVO::getMedicineId, c -> c));
            MedicineUsageDetailVO replaceMedicine = medicineMap.get(replaceMedicineId);
            //替换药品不能是下架状态
            if (replaceMedicine.getStatus() == 0) {
                throw new BusinessException("参数异常");
            }
            //校验推荐处方中不能有重复的药品
            List<PrescriptionRecomDetail> recomDetailList = prescriptionRecomDetailMapper.selectByRecomIds(recomIdList);
            for (PrescriptionRecomDetail detail : recomDetailList) {
                if (replaceMedicineId.equals(detail.getMedicineId())) {
                    throw new BusinessException("替换后推荐处方中的药品重复");
                }
            }
            prescriptionRecomDetailMapper.updateMedicineIdByMedicineId(originalMedicineId, replaceMedicineId, replaceMedicine.getMedicineCode(), replaceMedicine.getMedicineName(),
                    medicineVO.getMedicineNum(), medicineVO.getMedicineCycle(), medicineVO.getMedicineCycleUnit());
            //更新推荐处方主表的用法用量
            updateMainUsageDosage(recomIdList);
        } else {
            List<RecomNum> recomNums = prescriptionRecomDetailMapper.selectCountByRecomIds(recomIdList);
            //按medicineId删除详情
            prescriptionRecomDetailMapper.deleteByMedicineId(replaceVO.getOriginalMedicineId());
            List<Long> recomIds = new ArrayList<>();
            List<Long> updateRecomIds = new ArrayList<>();
            for (RecomNum recomNum : recomNums) {
                if (recomNum.getNum() == 1) {
                    recomIds.add(recomNum.getRecomId());
                } else {
                    updateRecomIds.add(recomNum.getRecomId());
                }
            }
            //把只有一个药品的推荐方数据删除
            if (CollectionUtils.isNotEmpty(recomIds)) {
                prescriptionRecomMapper.deleteBatchIds(recomIds);
                prescriptionRecomDiagnosisMapper.deleteByRecomIds(recomIds);
            }
            //更新药品推荐方数据时间和操作人
            if (CollectionUtils.isNotEmpty(updateRecomIds)) {
                //更新推荐处方主表的用法用量
                updateMainUsageDosage(updateRecomIds);
            }
        }
    }

    private void updateMainUsageDosage(List<Long> recomIdList) {
        List<PrescriptionRecomDetail> detailList = prescriptionRecomDetailMapper.selectByRecomIds(recomIdList);
        List<Long> medicineIds = detailList.stream().map(d -> d.getMedicineId()).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(medicineIds)) {
            log.warn("未获取到处方药品明细，不更新处方用法用量，处方id为：{}", recomIdList);
            return;
        }
        Map<Long, List<PrescriptionRecomDetail>> detailMap = detailList.stream().collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId));
        //List<Medicine> westernMedicineList = prescriptionRecomMapper.selectAllWesternMedicineByIds(medicineIds);
        Map<Integer, List<PrescriptionRecomDetail>> prescriptionRecomDetailMap = detailList.stream().collect(Collectors.groupingBy(PrescriptionRecomDetail::getAgencyId));
        List<MedicineUsageDetailVO> medicineUsageDetailVOS = Lists.newArrayList();
        prescriptionRecomDetailMap.forEach((agencyId, rescriptionRecomDetails) -> {
            medicineUsageDetailVOS.addAll(productBussinessRemoteApi.getMedicineUsageDetail(rescriptionRecomDetails.stream().map(PrescriptionRecomDetail::getPrescriptionRecomId).collect(Collectors.toList()), agencyId).getData());
        });
        Map<Long, MedicineUsageDetailVO> westernMedicineMap = medicineUsageDetailVOS.stream().collect(Collectors.toMap(MedicineUsageDetailVO::getMedicineId, c -> c));
        List<PrescriptionRecom> prescriptionRecoms = prescriptionRecomMapper.selectBatchIds(recomIdList);
        Map<Long, PrescriptionRecom> prescriptionRecomMap = prescriptionRecoms.stream().collect(Collectors.toMap(PrescriptionRecom::getId, t -> t));
        for (Long recomId : recomIdList) {
            List<PrescriptionRecomDetail> details = detailMap.get(recomId);
            if (CollectionUtil.isEmpty(details)) {
                log.warn("当前处方未获取到处方明细，不更新用法用量，处方id为：{}", recomId);
                continue;
            }
            StringBuilder sb = generateUsageDosageByDetail(details, westernMedicineMap);
            PrescriptionRecom prescriptionRecom = prescriptionRecomMap.get(recomId);
            prescriptionRecom.setUsageDosage(sb.toString());
            prescriptionRecom.setChangedAt(new Date());
            prescriptionRecom.setChangedBy(UserUtils.getUserName());
            prescriptionRecomMapper.updateById(prescriptionRecom);
        }
    }

    private StringBuilder generateUsageDosageByDetail(List<PrescriptionRecomDetail> medicines, Map<Long, MedicineUsageDetailVO> medicineMap) {
        StringBuilder sb = new StringBuilder();
        for (PrescriptionRecomDetail medicine : medicines) {
            MedicineUsageDetailVO m = medicineMap.get(medicine.getMedicineId());
            if (sb.length() > 0) {
                sb.append(";");
            }
            sb.append(m.getDosageCycle())
                    .append(",每次").append(m.getEachDosageCount()).append(m.getEachDoseUnit()).append(",")
                    .append(m.getUsageTime()).append(m.getUsageMethod())
                    .append(",周期:").append(medicine.getMedicineCycle()).append(medicine.getMedicineCycleUnit());
        }
/*        for (PrescriptionRecomDetail medicine : medicines) {
            MedicineUsageDetailVO m = medicineMap.get(medicine.getMedicineId());
            Double dosageCycle = m.getDosageCycle();
            DecimalFormat df = new DecimalFormat("##.##");
            String dosageCycleStr = df.format(dosageCycle);
            if (sb.length() > 0) {
                sb.append("\n");
            }
            generateUsageDosageStr(m, dosageCycleStr, sb);
            sb.append("，");
            sb.append("周期：" + df.format(medicine.getMedicineCycle()) + medicine.getMedicineCycleUnit());
        }*/
        return sb;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void del(Long id) throws BusinessException {
        completePrescriptionRecomDeniedByPreId(id, DelFlagEnum.IS_DELETED.getValue());
        prescriptionOperationLogService.addOperationLogAsync(id.toString(), OperationPrescriptionTypeEnum.RECOMMEND.getCode(), UserUtils.getUser().getUsername(), null, OperateTypeEnum.DELETE.getCode());

        prescriptionRecomMapper.deleteById(id);
        prescriptionRecomDetailMapper.deleteByPrescriptionRecomId(id);
        prescriptionRecomDiagnosisMapper.deleteByPrescriptionRecomId(id);
    }

    @Override
    @Transactional
    public void logicDelete(PrescriptionRecomLogicDeleteRequest logicDeleteRequest) {
        AssertUtils.notTrue(logicDeleteRequest.getPrescriptionRecomId() == null, "推荐处方ID不能为空");
        singleLogicDelete(logicDeleteRequest.getPrescriptionRecomId());
    }

    private void singleLogicDelete(Long prescriptionRecomId) {
        prescriptionOperationLogService.addOperationLogAsync(prescriptionRecomId.toString(), OperationPrescriptionTypeEnum.RECOMMEND.getCode(), UserUtils.getUser().getUsername(), null, OperateTypeEnum.DELETE.getCode());
        //完成工单
        completePrescriptionRecomDeniedByPreId(prescriptionRecomId, DelFlagEnum.IS_DELETED.getValue());
        prescriptionRecomMapper.logicDelete(prescriptionRecomId, new Date(), UserUtils.getUserName());
        prescriptionRecomDetailMapper.logicDeleteByPrescriptionRecomId(prescriptionRecomId, new Date(), UserUtils.getUserName());
        prescriptionRecomDiagnosisMapper.logicDeleteByPrescriptionRecomId(prescriptionRecomId, new Date(), UserUtils.getUserName());
    }

    @Override
    @Transactional
    public void logicDeleteBatch(PrescriptionRecomLogicDeleteRequest logicDeleteRequest) {
        AssertUtils.notTrue(CollectionUtil.isEmpty(logicDeleteRequest.getPrescriptionRecomIds()), "推荐处方IDS不能为空");
        for (Long prescriptionRecomId : logicDeleteRequest.getPrescriptionRecomIds()) {
            singleLogicDelete(prescriptionRecomId);
        }
    }

    @Override
    public List<String> enumList(Integer code) {
        return customPrescriptionFeignClient.enumList(code);
    }

    private final String[] recom_type_str = new String[]{"", "西医处方", "中医处方"};
    private final String[] invalid_str = new String[]{"使用中", "未使用"};
    private final String[] effective_str = new String[]{"失效", "有效"};

    @Override
    public void exportList(PageParamsVO pageParamsVO, PrescriptionRecomQueryVO queryVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("推荐方列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        QueryWrapper<PrescriptionRecom> entityWrapper = buildPrescriptionRecomEntityWrapper(pageParamsVO, queryVO);
        List<PrescriptionRecom> prescriptionRecomList = prescriptionRecomMapper.exportList(entityWrapper);
        //没有数据不导出
        if (CollectionUtils.isEmpty(prescriptionRecomList)) {
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        List<Long> ids = prescriptionRecomList.stream().map(r -> r.getId()).collect(Collectors.toList());
        List<PrescriptionRecomDiagnosis> diagnosisList = prescriptionRecomDiagnosisMapper.selectByRecomIds(ids);
        Map<Long, List<Diagnosis>> diagnosesMap = new HashMap<>();
        for (PrescriptionRecomDiagnosis prescriptionRecomDiagnosis : diagnosisList) {
            Long prescriptionRecomId = prescriptionRecomDiagnosis.getPrescriptionRecomId();
            List<Diagnosis> diagnoses = diagnosesMap.get(prescriptionRecomId);
            if (diagnoses == null) {
                diagnoses = new ArrayList<>();
            }
            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setId(prescriptionRecomDiagnosis.getDiagnosisId());
            diagnosis.setName(prescriptionRecomDiagnosis.getDiagnosisName());
            diagnoses.add(diagnosis);
            diagnosesMap.put(prescriptionRecomId, diagnoses);
        }

        List<PrescriptionRecomDetail> detailList = prescriptionRecomDetailMapper.selectByRecomIds(ids);
        Map<Long, List<MedicineVO>> detailMap = new HashMap<>();
        for (PrescriptionRecomDetail detail : detailList) {
            Long prescriptionRecomId = detail.getPrescriptionRecomId();
            List<MedicineVO> voList = detailMap.get(prescriptionRecomId);
            if (voList == null) {
                voList = new ArrayList<>();
            }
            MedicineVO vo = new MedicineVO();
            vo.setMedicineId(detail.getMedicineId());
            vo.setMedicineCode(detail.getMedicineCode());
            vo.setMedicineName(detail.getMedicineName());
            vo.setMedicineGrams(detail.getMedicineGrams());
            voList.add(vo);
            detailMap.put(prescriptionRecomId, voList);
        }
        Map<Long, List<PrescriptionRecomDetail>> recomDetailMap = detailList.stream().collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId));
        Map<String,List<PrescriptionBusinessRelationResponse>> prescriptionBusinessRelationResponseMap = getPrescriptionBusinessRelationResponseBySet(prescriptionRecomList.stream().map(PrescriptionRecom::getPrescriptionSn).collect(Collectors.toSet()));
        Set<String> skuCodes = detailList.stream().filter(d -> ChineseConstant.WESTERN.equals(d.getRecomType())).map(PrescriptionRecomDetail::getMedicineCode).collect(Collectors.toSet());
        Map<String, Medicine> westernMedicineMap = new HashMap<>();
        Map<String, MedicineUsageDTO> skuCodeUsageDtoMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(skuCodes)) {
            List<Medicine> westernMedicines = prescriptionRecomMapper.selectAllWesternMedicineBySkuCodes(skuCodes);
            // 供应链3.2迭代，新增的数据从mall-product查询一次,,之前的大佬写了两份基本一致的代码，，，，，，改不动改不动
            skuCodeUsageDtoMap = productRemotePlus.queryMedicineUsageBySkuCode(skuCodes)
                    .stream().collect(Collectors.toMap(MedicineUsageDTO::getSkuCode, dto -> dto, (v1, v2) -> v1));
            westernMedicineMap = westernMedicines.stream().collect(Collectors.toMap(Medicine::getMedicineCode, m -> m));
        }
        List<PrescriptionRecomExcelVO> list = new ArrayList<>();
        //获取医生集合
        List<Long> doctorIds = prescriptionRecomList.stream().map(r -> r.getDoctorId()).collect(Collectors.toList());
        Map<Integer, String> map = doctorService.findList(null, doctorIds).stream().collect(Collectors.toMap(DoctorVO::getId, DoctorVO::getName));

        //医生绑定BD信息
        Map<Long, BsUserDoctorVO> doctorBindBdInfoMap = getDoctorBindBdInfo(doctorIds);

        //审核备注信息
        Map<Long, String> remarkMap = getPrescriptionAuditRemark(ids);

        for (PrescriptionRecom record : prescriptionRecomList) {
            PrescriptionRecomExcelVO vo = new PrescriptionRecomExcelVO();
            BeanUtils.copyProperties(record, vo);
            if (ChineseConstant.CHINESE.equals(record.getRecomType())) {
                UsageBO usage = JSONObject.parseObject(record.getUsageDosage(), UsageBO.class);
                StringBuilder sb = new StringBuilder();
                sb.append(usage.getMode() + "；");
                sb.append(usage.getPostsNum() + "帖；");
                sb.append(usage.getTakeMode() + "；");
                sb.append(usage.getTakeTime() + "。");
                vo.setUsageDosage(sb.toString());
                vo.setUsage(usage);
            } else {
                List<PrescriptionBusinessRelationResponse> prescriptionBusinessRelationResponses = prescriptionBusinessRelationResponseMap.get(record.getPrescriptionSn());
                List<PrescriptionRecomDetail> recomDetails = recomDetailMap.get(record.getId());
                List<String> usageDosageList = generateUsageDosageListByDetail(recomDetails, westernMedicineMap, skuCodeUsageDtoMap,prescriptionBusinessRelationResponses, record.getPrescriptionSource());
                StringBuilder usageDosage = new StringBuilder();
                for (String s : usageDosageList) {
                    usageDosage.append(s + "\n");
                }
                vo.setUsageDosage(usageDosage.toString());
                vo.setUsageDosageList(usageDosageList);
            }
            vo.setSource(SOURCE[record.getPrescriptionSource()]);
            //有医生字段则导出
            if (record.getDoctorId() > 0) {
                vo.setDoctor(map.get(Integer.parseInt(String.valueOf(record.getDoctorId()))) + "(" + record.getDoctorId().toString() + ")");
            }
            // 如果是中药就展示 互联网医院  ， 西药就是使用医院 供应链1.1需求。
            if (Objects.equals(vo.getRecomType(), RecomTypeEnum.RECOM_TYPE_CH.getCode())){
                vo.setNewAgencyName(com.naiterui.ehp.bs.cms.common.enums.AgencyEnum.val(vo.getAgencyId()).getContent());
            }else {
                vo.setAgencyName(AgencyEnum.getName(vo.getAgencyId()));
            }
            vo.setRecomTypeStr(recom_type_str[vo.getRecomType()]);
            vo.setInvalidStr(invalid_str[vo.getInvalid()]);
            vo.setEffectiveStr(effective_str[vo.getEffective()]);
            //诊断str
            List<Diagnosis> diagnoses = diagnosesMap.get(record.getId());
            StringBuilder diagnosesStr = new StringBuilder();
            for (Diagnosis diagnosis : diagnoses) {
                diagnosesStr.append(diagnosis.getName() + "\n");
            }
            vo.setDiagnosesStr(diagnosesStr.toString());
            //药品str
            StringBuilder medicinesStr = new StringBuilder();
            List<MedicineVO> medicineVOS = detailMap.get(record.getId());
            for (MedicineVO medicineVO : Optional.ofNullable(medicineVOS).orElse(Collections.emptyList())) {
                medicinesStr.append(medicineVO.getMedicineName()).append(";"+"\n");
            }
            List<PrescriptionBusinessRelationResponse> prescriptionBusinessRelationResponseList = prescriptionBusinessRelationResponseMap.get(record.getPrescriptionSn());
            if (CollectionUtils.isNotEmpty(prescriptionBusinessRelationResponseList)){
                for (PrescriptionBusinessRelationResponse prescriptionBusinessRelationResponse :prescriptionBusinessRelationResponseList){
                    medicinesStr.append(prescriptionBusinessRelationResponse.getPrescriptionName()).append(";"+"\n");
                }
            }
            vo.setMedicinesStr(medicinesStr.toString());
            BsUserDoctorVO userDoctorVO = doctorBindBdInfoMap.getOrDefault(record.getDoctorId(), new BsUserDoctorVO());
            vo.setAreaName(userDoctorVO.getAreaName());
            vo.setDeptName(userDoctorVO.getDeptName());
            vo.setBdName(userDoctorVO.getBdName());
            vo.setAuditStatus(record.getAuditStatus());
            vo.setAuditRemark(remarkMap.getOrDefault(record.getId(), StrUtil.EMPTY));
            vo.setChangedAt(record.getChangedAt());
            list.add(vo);
        }
        handleExcelVoEffectiveRate(list);
        // 供应链3.2需求，西成药相关信息 和 互联网医院的名称，修改为从mall_product服务中获取
        buildStoreName(null, list);

        if (ObjectUtil.notEqual(1, queryVO.getNewPageQuery())) {
            EasyExcel.write(response.getOutputStream(), PrescriptionRecomExcelVO.class).sheet("推荐方列表").doWrite(list);
        } else {
            EasyExcel.write(response.getOutputStream(), PrescriptionRecomV2ExcelVO.class).sheet("推荐方列表").doWrite(list);
        }
    }

    private void handleExcelVoEffectiveRate(List<PrescriptionRecomExcelVO> list) {
        // 查询推荐处方有效率
        Set<Long> idSet = list.stream().map(PrescriptionRecomExcelVO::getId).collect(Collectors.toSet());
        List<AdsHuihuiRecomEffectDayStat> stats = bigDataService.getRecomEffectDayStatByPresRecomIds(idSet);
        Map<Long, AdsHuihuiRecomEffectDayStat> statMap = stats.stream().collect(Collectors.toMap(AdsHuihuiRecomEffectDayStat::getPrescriptionRecomId, i -> i));
        log.info("查询有效率相关数据：statMap={}", statMap);
        for (PrescriptionRecomExcelVO prescriptionRecomVO : list) {
            prescriptionRecomVO.setValidRate("0.00%");
            prescriptionRecomVO.setCureRate("0.00%");
            if (CollectionUtil.isNotEmpty(statMap)) {
                if (statMap.get(prescriptionRecomVO.getId()) != null) {
                    prescriptionRecomVO.setValidRate(formatBigDecimal(statMap.get(prescriptionRecomVO.getId()).getValidRate()));
                    prescriptionRecomVO.setCureRate(formatBigDecimal(statMap.get(prescriptionRecomVO.getId()).getCureRate()));
                }
            }
        }
    }




    private StringBuilder generateUsageDosage(List<WesternMedicineVO> medicines, Map<String, Medicine> medicineMap, Map<String, MedicineUsageDTO> skuCodeMedicineUsageDTOMap) {
        StringBuilder sb = new StringBuilder();
        for (WesternMedicineVO medicine : medicines) {
            if (medicineMap.containsKey(medicine.getMedicineCode())) {
                // 老的逻辑
                Medicine m = medicineMap.get(medicine.getMedicineCode());
                Double dosageCycle = m.getDosageCycle();
                DecimalFormat df = new DecimalFormat("##.##");
                String dosageCycleStr = df.format(dosageCycle);
                if (sb.length() > 0) {
                    sb.append("\n");
                }
                if (!"隔日".equals(m.getDosageCycleUnit())) {
                    sb.append("每");
                }
                generateUsageDosageStr(m, dosageCycleStr, sb);
                sb.append("，");
                sb.append("周期：" + df.format(medicine.getMedicineCycle()) + medicine.getMedicineCycleUnit());
            } else if (skuCodeMedicineUsageDTOMap.containsKey(medicine.getMedicineCode())) {
                // 从商城中获取的sku
                MedicineUsageDTO medicineUsageDTO = skuCodeMedicineUsageDTOMap.get(medicine.getMedicineCode());
                sb.append(medicineUsageDTO.getMedicineUsage(null));
            }
        }
        return sb;
    }

    private Page<MedicineVO> searchChineseMedicine(ChineseManagerSkuRequest request){
        com.drstrong.health.product.model.response.PageVO<ChineseManagerSkuVO>  pageVO = productRemotePlus.pageChineseManagerSku(request);
        Page<MedicineVO> page = new Page<>(pageVO.getPageNo(),pageVO.getPageSize(),pageVO.getTotalCount());
        List<ChineseManagerSkuVO> list = pageVO.getResult();
        List<MedicineVO> rList = new ArrayList<>();
        Optional.ofNullable(list).orElse(Collections.emptyList()).forEach(i->{
            MedicineVO medicineVO = new MedicineVO();
            medicineVO.setMedicineCode(i.getMedicineCode());
            medicineVO.setMedicineName(i.getSkuName());
            medicineVO.setMedicineId(i.getOldMedicineId());
            medicineVO.setDosageForm(i.getDosageForm());
            medicineVO.setSkuCode(i.getSkuCode());
            rList.add(medicineVO);
        });
        page.setRecords(rList);
        return page;
    }



    @Override
    public PageVO<MedicineVO> medicineSearch(PageParamsVO pageParamsVO, SearchVO searchVO, Integer all, Integer agencyId,Integer dosageForm) {
        Page<MedicineVO> page;
        // 查询中药
        if (ChineseConstant.CHINESE.equals(searchVO.getChinese())) {
            ChineseManagerSkuRequest request = buildChineseMedicineQuery(pageParamsVO,searchVO,all, agencyId,dosageForm);
            page = searchChineseMedicine(request);
        } else {
            if (ObjectUtil.notEqual(searchVO.getNewPageQuery(), 1)) {
                // 老查询逻辑，从b2c中获取西药
                page = oldMedicineVOPageQuery(pageParamsVO, searchVO, all, agencyId);
            } else {
                // 新查询逻辑，从 mall-product 中获取西药
                page = newMedicineVOPageQuery(pageParamsVO, searchVO, Long.valueOf(agencyId));
            }
        }
        return PageVO.toPageVo(page);
    }

    private Page<MedicineVO> newMedicineVOPageQuery(PageParamsVO pageParamsVO, SearchVO searchVO, Long agencyId) {
        // 1.根据条件，模糊查询sku信息
        com.drstrong.health.product.model.response.PageVO<AgreementSkuInfoVO> agreementSkuInfoVOPageVO = productRemotePlus.pageQuerySkuInfo(searchVO.getKeyword(), agencyId, pageParamsVO.getPageNo(), pageParamsVO.getPageSize());
        List<AgreementSkuInfoVO> skuInfoVOPageVOList = agreementSkuInfoVOPageVO.getResult();
        if (CollectionUtils.isEmpty(skuInfoVOPageVOList)) {
            log.info("根据查询条件未从product服务获取到任何商品数据，请求参数为：{},{}", searchVO.getKeyword(), agencyId);
            return new Page<>();
        }
        // 2.根据skuCode查询用法用量
        Set<String> skuCodes = skuInfoVOPageVOList.stream().map(AgreementSkuInfoVO::getSkuCode).collect(Collectors.toSet());
        Map<String, MedicineUsageDTO> skuCodeMedicineUsageDtoMap = productRemotePlus.queryMedicineUsageBySkuCode(skuCodes).stream().collect(Collectors.toMap(MedicineUsageDTO::getSkuCode, dto -> dto, (v1, v2) -> v1));
        // 3.组装返回值
        List<MedicineVO> medicineVOList = Lists.newArrayListWithCapacity(skuInfoVOPageVOList.size());
        skuInfoVOPageVOList.forEach(skuInfoVO -> {
            if (!skuCodeMedicineUsageDtoMap.containsKey(skuInfoVO.getSkuCode())) {
                return;
            }
            MedicineUsageDTO medicineUsageDTO = skuCodeMedicineUsageDtoMap.get(skuInfoVO.getSkuCode());
            MedicineVO medicineVO = new MedicineVO();
            medicineVO.setEffective(UpOffEnum.checkIsUp(medicineUsageDTO.getSkuStatus()) ? 1 : 0);
            medicineVO.setMedicineCode(medicineUsageDTO.getSkuCode());
            medicineVO.setSpecCode(medicineUsageDTO.getMedicineCode());
            medicineVO.setMedicineId(medicineUsageDTO.getSkuId());
            medicineVO.setMedicineName(medicineUsageDTO.getSkuName());
            medicineVO.setQuantityUnit(medicineUsageDTO.getPackingUnit());
            medicineVO.setUsageDosage(medicineUsageDTO.hasMedicineUsage() ? medicineUsageDTO.getMedicineUsage(null) : CharSequenceUtil.EMPTY);
            medicineVOList.add(medicineVO);
        });
        Page<MedicineVO> resultPage = new Page<>();
        resultPage.setRecords(medicineVOList);
        resultPage.setTotal(agreementSkuInfoVOPageVO.getTotalCount());
        resultPage.setSize(agreementSkuInfoVOPageVO.getPageSize());
        resultPage.setCurrent(agreementSkuInfoVOPageVO.getPageNo());
        return resultPage;
    }

    /**
     * 执行分页查询逻辑
     * <p/>如果不是海南agencyId查询，或者gsp未启用，则走老逻辑
     * <p/> 如果是海南的agencyId查询，需要额外查询出桐庐的协定方
     *
     *
     * @author liuqiuyi
     * @date 2023/9/21 15:10
     */
    private Page<MedicineVO> doSearchWesternMedicine(PageParamsVO pageParamsVO, Integer agencyId, List<Integer> agencyIdList, SearchVO searchVO, QueryWrapper<MedicineVO> entityWrapper) {
        Boolean gspIsEnable;
        try {
            gspIsEnable = b2cFeignClient.queryGspIsEnable(agencyId);
        } catch (Throwable e) {
            log.warn("调用b2c查询GSP是否启用出错，参数为：{}，依旧走之前的老逻辑，不进行海南协定方查询", agencyId, e);
            gspIsEnable = Boolean.FALSE;
        }
        if (ObjectUtil.notEqual(AgencyContant.HAINAN_AGENCY, agencyId) || !gspIsEnable) {
            // gsp未启用，或者不是海南医院的agencyId，直接走老的查询逻辑
            return prescriptionRecomMapper.searchWesternMedicine(pageParamsVO.getPage(), entityWrapper, agencyIdList, searchVO.getKeyword(), agencyIdList.size());
        }
        return prescriptionRecomMapper.searchWesternMedicineAndTongLuAgreement(pageParamsVO.getPage(), entityWrapper, agencyIdList, searchVO.getKeyword(), agencyIdList.size(), agreementCategoryId);
    }

    private Page<MedicineVO> oldMedicineVOPageQuery(PageParamsVO pageParamsVO, SearchVO searchVO, Integer all, Integer agencyId){
        // 查询西药
        QueryWrapper<MedicineVO> entityWrapper = buildMedicineEntityWrapper(pageParamsVO, searchVO, all);
        List<Integer> agencyIdList = new ArrayList<>();
        if (AgencyContant.ALL_AGENCY.equals(agencyId)) {
            agencyIdList.add(AgencyContant.HAINAN_AGENCY);
            agencyIdList.add(AgencyContant.TONGLU_AGENCY);
        } else if (AgencyContant.HAINAN_AGENCY.equals(agencyId)) {
            agencyIdList.add(AgencyContant.HAINAN_AGENCY);
        } else if (AgencyContant.TONGLU_AGENCY.equals(agencyId)) {
            agencyIdList.add(AgencyContant.TONGLU_AGENCY);
        }
        entityWrapper.eq("g.status", 0);
        entityWrapper.eq("p.status", 0);
        entityWrapper.in("p.agency_id", agencyIdList);
//        Page<MedicineVO> page = prescriptionRecomMapper.searchWesternMedicine(pageParamsVO.getPage(), entityWrapper, agencyIdList, searchVO.getKeyword(), agencyIdList.size());
        Page<MedicineVO> page = doSearchWesternMedicine(pageParamsVO, agencyId, agencyIdList, searchVO, entityWrapper);
        List<MedicineVO> records = page.getRecords();
        if (CollectionUtils.isNotEmpty(records)) {
            List<Long> medicineIds = records.stream().map(MedicineVO::getMedicineId).collect(Collectors.toList());
            //List<Medicine> medicineList = prescriptionRecomMapper.selectAllWesternMedicineByIds(medicineIds);
            List<MedicineUsageDetailVO> medicineUsageDetailVOS = productBussinessRemoteApi.getMedicineUsageDetail(medicineIds, agencyId).getData();
            Map<Long, MedicineUsageDetailVO> medicineMap = medicineUsageDetailVOS.stream().collect(Collectors.toMap(MedicineUsageDetailVO::getMedicineId, m -> m));
            for (MedicineVO record : records) {
                MedicineUsageDetailVO medicineUsageDetailVO = medicineMap.get(record.getMedicineId());
                //Double dosageCycle = m.getDosageCycle();
                if (medicineUsageDetailVO != null) {
/*                    DecimalFormat df = new DecimalFormat("##.##");
                    String dosageCycleStr = df.format(dosageCycle);
                    StringBuilder sb = new StringBuilder();
                    generateUsageDosageStr(m, dosageCycleStr, sb);
                    record.setUsageDosage(sb.toString());*/
                    StringBuilder sb = new StringBuilder();
                    sb.append(medicineUsageDetailVO.getDosageCycle())
                            .append(",每次").append(medicineUsageDetailVO.getEachDosageCount()).append(medicineUsageDetailVO.getEachDoseUnit()).append(",")
                            .append(medicineUsageDetailVO.getUsageTime()).append(medicineUsageDetailVO.getUsageMethod());
                    record.setUsageDosage(sb.toString());
                }
                record.setMedicineName(record.getMedicineName().trim());
            }
        }
        return page;
    }

    private void generateUsageDosageStr(Medicine m, String dosageCycleStr, StringBuilder sb) {
        if (!"隔日".equals(m.getDosageCycleUnit())) {
            sb.append("每");
        }
        sb.append(("1".equals(dosageCycleStr) ? "" : dosageCycleStr) + m.getDosageCycleUnit() + m.getDosageCount() + "次，");
        sb.append("每次" + m.getEachDosageCount() + m.getEachDoseUnit() + "，");
        sb.append(m.getUsageTime() + m.getUsageMethod());
    }

    private QueryWrapper<MedicineVO> buildMedicineEntityWrapper(PageParamsVO pageParamsVO, SearchVO searchVO, Integer all) {
        QueryWrapper<MedicineVO> entityWrapper = pageParamsVO.getEntityWrapper("a");
        entityWrapper.like("a.name", searchVO.getKeyword());
        entityWrapper.eq(ChineseConstant.CHINESE.equals(searchVO.getChinese()), "a.invalid", 0);
        entityWrapper.eq(ChineseConstant.WESTERN.equals(searchVO.getChinese()) && all.equals(0), "a.status", 1);
        return entityWrapper;
    }


    private ChineseManagerSkuRequest buildChineseMedicineQuery(PageParamsVO pageParamsVO, SearchVO searchVO, Integer all, Integer agencyId,Integer dosageForm) {
        ChineseManagerSkuRequest skuRequest = new ChineseManagerSkuRequest();
        skuRequest.setPageNo(pageParamsVO.getPageNo());
        skuRequest.setPageSize(pageParamsVO.getPageSize());
        skuRequest.setSkuName(searchVO.getKeyword());
        skuRequest.setSkuState(1);
        skuRequest.setDosageForm(dosageForm);
        if (agencyId != null && agencyId!=0){
            Map<Long,Long> listStoreByAgencyIdMap =  productRemotePlus.listStoreAgencyIdMap(new HashSet<>(Collections.singletonList(Long.valueOf(agencyId))));
            skuRequest.setStoreId(listStoreByAgencyIdMap.get(Long.valueOf(agencyId)));
        }
        return skuRequest;
    }

    private void checkDiagnoses(List<Diagnosis> diagnoses, Integer chinese) throws BusinessException {
        List<Long> ids = diagnoses.stream().map(d -> d.getId()).distinct().collect(Collectors.toList());
        if (ids.size() < diagnoses.size()) {
            throw new BusinessException("诊断ID重复");
        }
        if (CollectionUtils.isEmpty(ids)){
            return;
        }
        List<Diagnosis> diagnosisList;
        if (ChineseConstant.CHINESE.equals(chinese)) {
            diagnosisList = prescriptionRecomMapper.selectChineseDiagnosesByIds(ids);
        } else {
            diagnosisList = prescriptionRecomMapper.selectWesternDiagnosesByIds(ids);
        }
        if (diagnosisList.size() < diagnoses.size()) {
            throw new BusinessException("诊断不存在");
        }
        Map<Long, String> diagnosisMap = diagnosisList.stream().collect(Collectors.toMap(Diagnosis::getId, Diagnosis::getName));
        for (Diagnosis diagnosis : diagnoses) {
            if (!diagnosis.getName().equals(diagnosisMap.get(diagnosis.getId()))) {
                throw new BusinessException("诊断名称不正确");
            }
        }
    }

    private Map<String, Medicine> checkMedicine(List<WesternMedicineVO> medicines) throws BusinessException {
        Set<String> skuCodes = medicines.stream().map(WesternMedicineVO::getMedicineCode).collect(Collectors.toSet());
        List<Medicine> chineseMedicines = prescriptionRecomMapper.selectAllWesternMedicineBySkuCodes(skuCodes);
        return chineseMedicines.stream().collect(Collectors.toMap(Medicine::getMedicineCode, c -> c));
    }

    /**
     * 从商城服务中获取sku信息
     */
    private Map<String, MedicineUsageDTO> queryMedicineUsageByCodes(Map<String, Medicine> medicineMap, List<WesternMedicineVO> medicines) {
        Set<String> skuCodes = medicines.stream()
                .filter(westernMedicineVO -> !medicineMap.containsKey(westernMedicineVO.getMedicineCode()))
                .map(WesternMedicineVO::getMedicineCode)
                .collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(skuCodes)) {
            return Maps.newHashMap();
        }
        log.info("以下skuCode将从商城服务中获取，skuCode：{}", JSONUtil.toJsonStr(skuCodes));
        return productRemotePlus.queryMedicineUsageBySkuCode(skuCodes).stream()
                .collect(Collectors.toMap(MedicineUsageDTO::getSkuCode, dto -> dto, (v1, v2) -> v1));
    }

    private QueryWrapper<Diagnosis> buildEntityWrapper(PageParamsVO pageParamsVO, SearchVO searchVO) {
        QueryWrapper<Diagnosis> entityWrapper = pageParamsVO.getEntityWrapper("a");
        if (ChineseConstant.CHINESE.equals(searchVO.getChinese())) {
            entityWrapper.like("a.gb21_name", searchVO.getKeyword());
        } else {
            entityWrapper.like("a.name", searchVO.getKeyword());
            entityWrapper.eq("a.data_version", Diagnosis.WESTERN_LAST_DATA_VERSION);
        }
        return entityWrapper;
    }

    /**
     * 备份原模板信息到history表作为更改记录
     *
     * @param prescriptionRecom
     */
    @Deprecated
    public void recordModifyHistory(PrescriptionRecom prescriptionRecom) {
        PrescriptionRecomHistory prescriptionRecomHistory = new PrescriptionRecomHistory();
        List<PrescriptionRecomDetailHistory> prescriptionRecomDetailHistories = new ArrayList<>();
        List<PrescriptionRecomDiagnosisHistory> prescriptionRecomDiagnosisHistories = new ArrayList<>();
        Date now = new Date();
        String userName = UserUtils.getUserName();
        Long recomId = prescriptionRecom.getId();
        prescriptionRecomHistory.setPrescriptionRecomId(recomId);
        BeanUtils.copyProperties(prescriptionRecom, prescriptionRecomHistory);
        PrescriptionRecomHistory recomHistory = prescriptionRecomHistoryMapper.getByRecomId(recomId);
        //历史版本号加1
        if (recomHistory == null) {
            prescriptionRecomHistory.setHistoryVersion(1);
        } else {
            prescriptionRecomHistory.setHistoryVersion(recomHistory.getHistoryVersion() + 1);
        }
        prescriptionRecomHistory.setVersion(0);
        prescriptionRecomHistoryMapper.insert(prescriptionRecomHistory);
        //西药推荐模板历史药品列表
        List<PrescriptionRecomDetail> prescriptionRecomDetailList = prescriptionRecomDetailMapper.selectByRecomIds(Arrays.asList(recomId));
        prescriptionRecomDetailList.forEach(p -> {
            PrescriptionRecomDetailHistory prescriptionRecomDetailHistory = new PrescriptionRecomDetailHistory();
            BeanUtils.copyProperties(p, prescriptionRecomDetailHistory);
            prescriptionRecomDetailHistory.setModifyHistoryId(prescriptionRecomHistory.getId());
            prescriptionRecomDetailHistory.setChangedAt(now);
            prescriptionRecomDetailHistory.setChangedBy(userName);
            prescriptionRecomDetailHistory.setVersion(0);
            prescriptionRecomDetailHistories.add(prescriptionRecomDetailHistory);
        });
        //西药推荐模板历史诊断列表
        List<PrescriptionRecomDiagnosis> prescriptionRecomDiagnoses = prescriptionRecomDiagnosisMapper.getByRecomId(recomId);
        prescriptionRecomDiagnoses.forEach(p -> {
            PrescriptionRecomDiagnosisHistory prescriptionRecomDiagnosisHistory = new PrescriptionRecomDiagnosisHistory();
            BeanUtils.copyProperties(p, prescriptionRecomDiagnosisHistory);
            prescriptionRecomDiagnosisHistory.setModifyHistoryId(prescriptionRecomHistory.getId());
            prescriptionRecomDiagnosisHistory.setChangedAt(now);
            prescriptionRecomDiagnosisHistory.setChangedBy(userName);
            prescriptionRecomDiagnosisHistory.setVersion(0);
            prescriptionRecomDiagnosisHistories.add(prescriptionRecomDiagnosisHistory);
        });
        if (CollectionUtils.isNotEmpty(prescriptionRecomDetailHistories)){
            prescriptionRecomDetailHistoryMapper.insertBatch(prescriptionRecomDetailHistories);
        }
        if (CollectionUtils.isNotEmpty(prescriptionRecomDiagnosisHistories)){
            prescriptionRecomDiagnosisHistoryMapper.insertBatch(prescriptionRecomDiagnosisHistories);
        }
    }

    @Override
    public List<ActivityReleationInfoVO> getActivityReleationInfo(String key, Integer agencyId) {
        List<ActivityReleationInfoVO> result = Lists.newArrayList();
        LambdaQueryWrapper<PrescriptionRecom> recomLambdaQueryWrapper = new LambdaQueryWrapper<PrescriptionRecom>()
                .eq(PrescriptionRecom::getRecomType, OtherContants.RECOM_TYPE_XI)
                .eq(PrescriptionRecom::getAgencyId, agencyId)
                .like(PrescriptionRecom::getName, key)
                .eq(PrescriptionRecom::getInvalid, 0)
                .eq(PrescriptionRecom::getEffective, 1);
        List<PrescriptionRecom> prescriptionRecoms = prescriptionRecomMapper.selectList(recomLambdaQueryWrapper);
        if (CollectionUtils.isNotEmpty(prescriptionRecoms)) {
            for (PrescriptionRecom prescriptionRecom : prescriptionRecoms) {
                ActivityReleationInfoVO vo = new ActivityReleationInfoVO();
                vo.setId(prescriptionRecom.getId());
                vo.setName(prescriptionRecom.getName());
                vo.setType(0);
                result.add(vo);
            }
        }
        List<RecommendedPackageVO> recommendedPackageVOList = productBussinessRemoteApi.getActivityPackageList(key, agencyId).getData();
        if (CollectionUtils.isNotEmpty(recommendedPackageVOList)) {
            for (RecommendedPackageVO recommendedPackageVO : recommendedPackageVOList) {
                ActivityReleationInfoVO vo = new ActivityReleationInfoVO();
                vo.setId(recommendedPackageVO.getId());
                vo.setName(recommendedPackageVO.getPackageName());
                vo.setType(1);
                result.add(vo);
            }
        }
        return result;
    }

    @Override
    public void pollingPrescriptionRecom() {
        // 1 查询推荐方详情表（prescription_recom_detail）所有的中药 medicine_id
        LambdaQueryWrapper<PrescriptionRecomDetail> query = Wrappers.lambdaQuery();
        query.eq(PrescriptionRecomDetail::getRecomType, RecomTypeEnum.RECOM_TYPE_CH.getCode());
        List<PrescriptionRecomDetail> prescriptionRecoms = prescriptionRecomDetailMapper.selectList(query);
        if (CollectionUtils.isEmpty(prescriptionRecoms)) {
            return;
        }
        Set<Long> medicineIdSet = prescriptionRecoms.stream().map(PrescriptionRecomDetail::getMedicineId).collect(Collectors.toSet());
        // 2 通过 Set<medicine_id> 调取商品服务 查询SKU上架\下架
        List<SkuChineseAgencyDTO> saleList = productRemotePlus.getChineseMedicineDTOListByIds(medicineIdSet,SkuChineseAgencyDTO.SALE);
        List<SkuChineseAgencyDTO> noSaleList = productRemotePlus.getChineseMedicineDTOListByIds(medicineIdSet,SkuChineseAgencyDTO.NO_SALE);
        // 3 通过 medicine_id + agency_id 对 prescription_recom_detail 上下架 状态进行更新
        Integer saleChangeCount = prescriptionRecomDetailMapper.updateEffectiveByMedicineIdAndAgencyId(saleList, SkuChineseAgencyDTO.SALE);
        Integer noSaleChangeCount = prescriptionRecomDetailMapper.updateEffectiveByMedicineIdAndAgencyId(noSaleList, SkuChineseAgencyDTO.NO_SALE);
        log.info("prescription_recom_detail 共有:{} 上架 & 共有:{} 下架 ",saleChangeCount ,noSaleChangeCount);
        // 4 查询无效效处方
        Set<Long> noSaleIdSet = prescriptionRecomDetailMapper.selectMedicineIdByEffective();
        // 5 通过 id 对prescription_recom 上架状态进行更新操作
        // 如果查询到需要下架的推荐方
        if (CollectionUtils.isNotEmpty(noSaleIdSet)){
            LambdaUpdateWrapper<PrescriptionRecom> queryNoSale = Wrappers.lambdaUpdate();
            queryNoSale.in(PrescriptionRecom::getId,noSaleIdSet);
            queryNoSale.eq(PrescriptionRecom::getRecomType,RecomTypeEnum.RECOM_TYPE_CH.getCode());
            queryNoSale.set(PrescriptionRecom::getEffective, SkuChineseAgencyDTO.NO_SALE);
            this.update(queryNoSale);
        }
        // 剩余的就是上架的
        LambdaUpdateWrapper<PrescriptionRecom> querySale = Wrappers.lambdaUpdate();
        querySale.notIn(PrescriptionRecom::getId,noSaleIdSet);
        querySale.eq(PrescriptionRecom::getRecomType,RecomTypeEnum.RECOM_TYPE_CH.getCode());
        querySale.set(PrescriptionRecom::getEffective, SkuChineseAgencyDTO.SALE);
        this.update(querySale);
    }


    @Override
    public void association(Long prescriptionRecomId, String associationId) throws BusinessException {
        if (StrUtil.isNotEmpty(associationId)) {
            PrescriptionRecom prescriptionRecom = prescriptionRecomMapper.selectById(associationId);
            if (ObjectUtil.equals(prescriptionRecom.getInvalid(), YesNoEnum.YES.getValue()) && ObjectUtil.equals(prescriptionRecom.getEffective(), YesNoEnum.NO.getValue())) {
                throw new BusinessException("所关联的推荐处方已作废或已无效");
            }
        }
        prescriptionRecomMapper.associationById(prescriptionRecomId, associationId);
    }

    @Override
    public BatchOperaPrescriptionRecomVO batchUpdateInvalid(BatchInvalidRequest request) {
        InvalidEnum invalidEnum = InvalidEnum.getByCode(request.getInvalid());
        AssertUtils.notNull(invalidEnum, "使用状态不正确");
        AssertUtils.notTrue(CollUtil.isEmpty(request.getPreIds()), "处方id不能为空");

        BatchOperaPrescriptionRecomVO vo = BatchOperaPrescriptionRecomVO.builder().successCnt(0).failInfoList(Collections.emptyList()).build();

        LambdaQueryWrapper<PrescriptionRecom> query = Wrappers.lambdaQuery();
        query.in(PrescriptionRecom::getId, request.getPreIds())
                .select(PrescriptionRecom::getId, PrescriptionRecom::getName, PrescriptionRecom::getDoctorId, PrescriptionRecom::getUsed, PrescriptionRecom::getAuditStatus, PrescriptionRecom::getInvalid);
        List<PrescriptionRecom> prescriptionRecoms = this.list(query);
        if (CollUtil.isEmpty(prescriptionRecoms)) {
            return vo;
        }

        Long operationUserId = UserUtils.getUser().getId();

        List<Long> doctorIds = prescriptionRecoms.stream().map(PrescriptionRecom::getDoctorId).collect(Collectors.toList());
        //医生信息Map
        Map<Long, com.drstrong.health.user.vo.doctor.DoctorVO> doctorMap = getDoctorMap(doctorIds);
        //医生绑定BD信息Map
        Map<Long, BsUserDoctorVO> doctorBindBdInfoMap = getDoctorBindBdInfo(doctorIds);

        Integer successCnt = 0;
        List<OperationPrescriptionFailVO> failVOS = new ArrayList<>();

        Integer invalid = request.getInvalid();
        Integer operateType = invalid == 0 ? OperateTypeEnum.USE.getCode() : OperateTypeEnum.UN_USE.getCode();
        for (PrescriptionRecom pr : prescriptionRecoms) {
            if (ObjectUtil.notEqual(pr.getAuditStatus(), 1)) {
                log.info("批量操作使用/不使用不成功,prId:{},auditStatus:{}", pr.getId(), pr.getAuditStatus());
                failVOS.add(new OperationPrescriptionFailVO(pr.getId(), pr.getName(), RecomConstants.AUDIT_STATUS_PASS_OPERATION));
                continue;
            }

            if (ObjectUtil.equals(invalid, pr.getInvalid())) {
                continue;
            }
            Boolean isFirstUse = ObjectUtil.equals(pr.getUsed(), 0) && ObjectUtil.equals(invalid, InvalidEnum.IS_DELETED.getCode());
            LambdaUpdateWrapper<PrescriptionRecom> updateWrapper = Wrappers.lambdaUpdate();
            updateWrapper.eq(PrescriptionRecom::getId, pr.getId());
            updateWrapper.set(PrescriptionRecom::getInvalid, invalid)
                    .set(invalid == 0, PrescriptionRecom::getLastUseTime, DateUtil.getCurrentDate())
                    .set(PrescriptionRecom::getChangedAt, DateUtil.getCurrentDate())
                    .set(PrescriptionRecom::getChangedBy, UserUtils.getUserName())
                    .set(isFirstUse, PrescriptionRecom::getFirstUseTime, DateUtil.getCurrentDate());
            boolean update = this.update(updateWrapper);
            prescriptionRecomDetailMapper.updateStatus(pr.getId(), invalid);
            prescriptionRecomDiagnosisMapper.updateStatus(pr.getId(), invalid);

            if (update) {
                successCnt++;
            }
            if(isFirstUse){
                sendBatchLeTaoMsg(doctorMap.get(pr.getDoctorId()), pr.getName(), doctorBindBdInfoMap, operationUserId);
            }
            // 处理记录操作日志
            prescriptionOperationLogService.addOperationLogAsync(pr.getId().toString(), OperationPrescriptionTypeEnum.RECOMMEND.getCode(),
                    UserUtils.getUser().getUsername(), operateType, "", null);
        }

        vo.setSuccessCnt(successCnt);
        vo.setFailInfoList(failVOS);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(PrescriptionRecomAuditDTO dto) {
        dto.setOperatorId(UserUtils.getUser().getId());
        dto.setOperatorName(UserUtils.getUserName());
        dto.setAuditRole(Optional.ofNullable(UserUtils.getUser())
                .map(JwtUser::getRoles)
                .filter(roles -> !roles.isEmpty())
                .map(roles -> roles.get(0)).orElse(StrUtil.EMPTY));
        log.info("推荐处方手动审核param:{}", JSONUtil.toJsonStr(dto));
        PrescriptionRecom recom = prescriptionRecomMapper.selectByPrescriptionSn(dto.getPrescriptionSn());
        prescriptionFeignClient.artificialAudit(dto);


        if (recom != null) {
            Integer auditStatus = dto.getAuditStatus();
            StringBuilder operationAction = new StringBuilder().append(auditStatus.equals(PrescriptionRecomStatusEnum.PASS.getVale()) ? "审核通过。" : "审核不通过。");
            if (StrUtil.isNotEmpty(dto.getRemark())) {
                operationAction.append("{").append(dto.getRemark()).append("}");
            }
            prescriptionOperationLogService.addOperationLogAsync(recom.getId().toString(), OperationPrescriptionTypeEnum.RECOMMEND.getCode(),
                    UserUtils.getUser().getUsername(), OperateTypeEnum.AUDIT.getCode(), operationAction.toString(), null);
        }

        PrescriptionRecomAuditBO bo = buildPrescriptionRecomAuditBO(dto, recom);
        if (ObjectUtil.equals(dto.getAuditStatus(), PrescriptionRecomStatusEnum.PASS.getVale())) {
            //审核通过发送医生、BD系统通知
            bo.setIsFirstUse(Boolean.FALSE);
            sendAuditMsgNotice(Collections.singletonList(bo));
        } else if (ObjectUtil.equals(dto.getAuditStatus(), PrescriptionRecomStatusEnum.REFUSE.getVale())) {
            //创建BD待办工单
            Long doctorId = recom.getDoctorId();

            //医生信息Map
            List<Long> doctorIds = Collections.singletonList(doctorId);
            Map<Long, com.drstrong.health.user.vo.doctor.DoctorVO> doctorMap = getDoctorMap(doctorIds);

            //医生绑定BD信息Map
            Map<Long, BsUserDoctorVO> doctorBindBdInfoMap = getDoctorBindBdInfo(doctorIds);

            com.drstrong.health.user.vo.doctor.DoctorVO doctorVO = doctorMap.get(doctorId);
            BsUserDoctorVO userDoctorVO = doctorBindBdInfoMap.get(doctorId);
            if (ObjectUtil.isNotNull(doctorVO) && ObjectUtil.isNotNull(userDoctorVO)) {
                log.info("处方审核未通过,发送bd待办工单,preId:{}", recom.getId());
                PrescriptionDeniedEventRequest deniedEventRequest = buildPrescriptionDeniedEventRequest(bo, userDoctorVO, doctorVO);
                String workOrderIdStr = workSendEventRemoteApiPlus.prescriptionRecomDenied(deniedEventRequest);
                log.info("处方审核未通过工单创建成功,workOrderId:{}", workOrderIdStr);
            }
        }
    }

    @Override
    public void auditDataExport(PageParamsVO pageParamsVO, PrescriptionRecomQueryVO queryVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        QueryWrapper<PrescriptionRecom> entityWrapper = buildPrescriptionRecomEntityWrapper(pageParamsVO, queryVO);
        List<PrescriptionRecom> prescriptionRecomList = prescriptionRecomMapper.exportList(entityWrapper);
        //没有数据不导出
        if (CollectionUtils.isEmpty(prescriptionRecomList)) {
            throw new BusinessException(OtherContants.EXCEL_NULL_EXCRPTION);
        }
        List<PrescriptionRecomAuditDataBO> auditDataBOS = new ArrayList<>();

        List<Long> recomIds = prescriptionRecomList.stream().map(PrescriptionRecom::getId).collect(Collectors.toList());
        Set<String> prescriptionSnSet = prescriptionRecomList.stream().map(PrescriptionRecom::getPrescriptionSn).collect(Collectors.toSet());

        //关联协定方查询
        CompletableFuture<List<PrescriptionBusinessRelationResponse>> relationFuture = CompletableFuture.supplyAsync(() -> getPrescriptionBusinessRelationResponse(prescriptionSnSet));
        //推荐处方金额查询
        CompletableFuture<Result<Map<Long, BigDecimal>>> prescriptionPriceFuture = CompletableFuture.supplyAsync(() -> prescriptionFeignClient.getPrescriptionPriceByPreIds(recomIds));

        //药品信息
        List<PrescriptionRecomDetail> prescriptionRecomDetailList = prescriptionRecomDetailMapper.selectByRecomIds(recomIds);

        //推荐处方成本价
        CompletableFuture<Map<String, List<SkuCanStockResponse>>> stockFuture = CompletableFuture.supplyAsync(() -> querySkuBaseDetailInfoBySkuCodes(prescriptionRecomDetailList));

        Map<Long, List<PrescriptionRecomDetail>> detailMap = prescriptionRecomDetailList.stream().collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId));

        //审核备注信息
        Map<Long, String> prescriptionAuditRemark = getPrescriptionAuditRemark(recomIds);

        for (PrescriptionRecom prescriptionRecom : prescriptionRecomList) {
            PrescriptionRecomAuditDataBO bo = new PrescriptionRecomAuditDataBO();
            List<PrescriptionRecomDetail> recomDetails = detailMap.get(prescriptionRecom.getId());
            bo.setAuditStatus(prescriptionRecom.getAuditStatus());
            bo.setId(prescriptionRecom.getId());
            bo.setPrescriptionSn(prescriptionRecom.getPrescriptionSn());
            bo.setName(prescriptionRecom.getName());
            bo.setRemark(prescriptionAuditRemark.getOrDefault(prescriptionRecom.getId(), StrUtil.EMPTY));
            if (CollUtil.isNotEmpty(recomDetails)) {
                List<WesternMedicineDetail> medicines = Lists.newArrayListWithCapacity(recomDetails.size());
                for (PrescriptionRecomDetail recomDetail : recomDetails) {
                    WesternMedicineDetail medicineDetail = new WesternMedicineDetail();
                    medicineDetail.setMedicineCode(recomDetail.getMedicineCode());
                    medicineDetail.setMedicineName(recomDetail.getMedicineName());
                    medicineDetail.setMedicineNum(recomDetail.getMedicineNum());
                    medicineDetail.setMedicineId(recomDetail.getMedicineId());
                    medicines.add(medicineDetail);
                }
                bo.setMedicines(medicines);
            } else {
                bo.setMedicines(Collections.emptyList());
            }
            auditDataBOS.add(bo);
        }

        //获取异步数据
        Map<Long, BigDecimal> priceMap = prescriptionPriceFuture.join().getData();
        Map<String, List<SkuCanStockResponse>> stockMap = stockFuture.join();
        List<PrescriptionBusinessRelationResponse> businessRelation = relationFuture.join();

        //价格处理
        handlePrescriptionRecomPrice(stockMap, priceMap, auditDataBOS, prescriptionRecomList);

        //excel导出
        converterExcel(auditDataBOS, businessRelation, response);
    }

    @Override
    public BatchOperaPrescriptionRecomVO auditResultImport(MultipartFile file) throws BusinessException {
        JwtUser user = UserUtils.getUser();
        //1.文件校验
        List<PrescriptionRecomAuditResultExcelVO> result;
        try {
            result = EasyExcel.read(file.getInputStream()).head(PrescriptionRecomAuditResultExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException(BaseSalesConstant.NOT_ACCORDING_TO_TEMPLATE_EXCRPTION);
        }

        List<Long> ids = result.stream().map(PrescriptionRecomAuditResultExcelVO::getId)
                .filter(id -> ObjectUtil.isNotNull(id)).collect(Collectors.toList());

        if (CollUtil.isEmpty(result) || CollUtil.isEmpty(ids)) {
            throw new BusinessException(BaseSalesConstant.NO_DATA_EXCRPTION);
        }

        if (result.size() > 500) {
            throw new BusinessException(PrescriptionRecomConstant.RECOM_PRESCRIPTION_UPLOAD_DATA_LIMIT);
        }

        BatchOperaPrescriptionRecomVO vo = BatchOperaPrescriptionRecomVO.builder().total(result.size()).build();

        List<PrescriptionRecom> prescriptionRecoms = this.listByIds(ids);

        Map<Long, PrescriptionRecom> recomMap = prescriptionRecoms.stream().collect(Collectors.toMap(PrescriptionRecom::getId, Function.identity()));
        Integer successCnt = 0;
        List<OperationPrescriptionFailVO> failInfoList = new ArrayList<>();
        List<PrescriptionRecomAuditBO> auditBOS = new ArrayList<>();

        Set<Long> preRecomIds = new HashSet<>();

        for (PrescriptionRecomAuditResultExcelVO excelVO : result) {
            PrescriptionRecom prescriptionRecom = recomMap.get(excelVO.getId());

            Long prescriptionRecomId = Optional.ofNullable(prescriptionRecom).map(PrescriptionRecom::getId).orElse(0L);
            String auditStatusDesc = excelVO.getAuditStatusDesc();
            Integer exportAuditStatus = -1;
            Integer invalid = InvalidEnum.IS_DELETED.getCode();
            if (StrUtil.equals(auditStatusDesc, PrescriptionRecomConstant.RECOM_PRESCRIPTION_PASS_DESC)) {
                exportAuditStatus = PrescriptionRecomStatusEnum.PASS.getVale();
                invalid = InvalidEnum.IS_DELETED.getCode();
            } else if (StrUtil.equals(auditStatusDesc, PrescriptionRecomConstant.RECOM_PRESCRIPTION_NOT_PASS_DESC)) {
                exportAuditStatus = PrescriptionRecomStatusEnum.REFUSE.getVale();
                invalid = InvalidEnum.UN_DELETED.getCode();
            } else if (StrUtil.equals(auditStatusDesc, PrescriptionRecomStatusEnum.TO_AUDIT.getDesc())) {
                exportAuditStatus = PrescriptionRecomStatusEnum.TO_AUDIT.getVale();
            }

            if (ObjectUtil.isNotNull(prescriptionRecom) && ObjectUtil.equals(prescriptionRecom.getAuditStatus(), exportAuditStatus)) {
                log.info("导入审核状态前后一致不处理,id:{}", prescriptionRecomId);
                continue;
            }

            //添加无法审核通过处方信息
            if (!addAuditFailInfo(prescriptionRecom, excelVO, exportAuditStatus, failInfoList, preRecomIds)) {
                log.info("存在审核无法通过处方, excelVO:{}", JSONUtil.toJsonStr(excelVO));
                continue;
            }

            PrescriptionRecomAuditDTO auditDTO = buildPrescriptionRecomAuditDTO(exportAuditStatus, excelVO.getRemark(), prescriptionRecom);
            PrescriptionRecomAuditBO bo = buildPrescriptionRecomAuditBO(auditDTO, prescriptionRecom);
            log.info("保存审核记录param:{}", JSONUtil.toJsonStr(bo));

            Long auditId = this.baseMapper.saveAuditRecord(bo);

            log.info("审核结果导入,prescriptionRecomId:{},auditStatus:{},invalid:{},auditId:{}", prescriptionRecomId, exportAuditStatus, invalid, auditId);
            if (ObjectUtil.isNotNull(auditId) && auditId > 0) {
                prescriptionRecom.setInvalid(invalid);
                Boolean isFirstUse = ObjectUtil.equals(prescriptionRecom.getUsed(), PrescriptionUseStateEnum.NOT_USED.getCode()) && ObjectUtil.equals(invalid, InvalidEnum.IS_DELETED.getCode());
                if (ObjectUtil.equals(invalid, InvalidEnum.IS_DELETED.getCode())) {
                    prescriptionRecom.setUsed(PrescriptionUseStateEnum.USED.getCode());
                }
                if (isFirstUse) {
                    //首次上架推送消息
                    bo.setIsFirstUse(Boolean.TRUE);
                    prescriptionRecom.setFirstUseTime(DateUtil.getCurrentDate());
                }
                prescriptionRecom.setAuditStatus(exportAuditStatus);
                prescriptionRecom.setChangedBy(user.getUsername());

                this.updateById(prescriptionRecom);
                prescriptionRecomDetailMapper.updateStatus(prescriptionRecomId, invalid);
                prescriptionRecomDiagnosisMapper.updateStatus(prescriptionRecomId, invalid);

                auditBOS.add(bo);
                successCnt++;

                // 处理记录审核日志
                StringBuilder operationAction = new StringBuilder().append(exportAuditStatus.equals(PrescriptionRecomStatusEnum.PASS.getVale()) ? "审核通过。" : "审核不通过。");
                if (StrUtil.isNotEmpty(excelVO.getRemark())) {
                    operationAction.append("{").append(excelVO.getRemark()).append("}");
                }
                prescriptionOperationLogService.addOperationLogAsync(prescriptionRecom.getId().toString(), OperationPrescriptionTypeEnum.RECOMMEND.getCode(),
                        UserUtils.getUser().getUsername(), OperateTypeEnum.AUDIT.getCode(), operationAction.toString(), null);
            }
        }
        sendAuditMsgNotice(auditBOS);
        vo.setSuccessCnt(successCnt);
        vo.setFailInfoList(failInfoList);
        return vo;
    }

    private Map<Long, BsUserDoctorVO> getDoctorBindBdInfo(List<Long> doctorIds) {
        UserDoctorSearchRequest request = new UserDoctorSearchRequest();
        request.setDoctorIds(doctorIds);
        request.setUdStatus(0);
        List<BsUserDoctorVO> bsUserDoctorVOS = ucUserFacadePlus.queryBdInfoByDoctorIdListAndUdStatus(request);
        return Optional.ofNullable(bsUserDoctorVOS)
                .orElse(Collections.emptyList())
                .stream()
                .collect(Collectors.toMap(BsUserDoctorVO::getDoctorId, ud -> ud, (v1, v2) -> v1));
    }


    private void converterExcel(List<PrescriptionRecomAuditDataBO> dataList, List<PrescriptionBusinessRelationResponse> businessRelation, HttpServletResponse response){
        ExcelCellWidthStyleStrategy excelCellWidthStyleStrategy = new ExcelCellWidthStyleStrategy();
        List<List<String>> content = new ArrayList<>();
        List<List<String>> headerRow1 = new ArrayList<>();
        Map<String, List<PrescriptionBusinessRelationResponse>> relationMap = CollUtil.isNotEmpty(businessRelation) ?
                businessRelation.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelationResponse::getPrescriptionSn)) : MapUtil.empty();

        headerRow1.add(Collections.singletonList("审核状态"));
        headerRow1.add(Collections.singletonList("审核备注"));
        headerRow1.add(Collections.singletonList("推荐处方ID"));
        headerRow1.add(Collections.singletonList("推荐处方名称"));
        Integer medicineCnt = 0;
        for (PrescriptionRecomAuditDataBO bo : dataList) {
            bo.setPrescriptionBusinessRelationResponses(relationMap.getOrDefault(bo.getPrescriptionSn(), Collections.emptyList()));
            if (Optional.ofNullable(bo.getMedicines()).map(List::size).orElse(0) + bo.getPrescriptionBusinessRelationResponses().size() > medicineCnt) {
                medicineCnt = bo.getMedicines().size() + bo.getPrescriptionBusinessRelationResponses().size();
            }
        }
        for (Integer i = 0; i < medicineCnt; i++) {
            headerRow1.add(Collections.singletonList("药品" + (i + 1)));
            headerRow1.add(Collections.singletonList("数量"));
            headerRow1.add(Collections.singletonList("单产品成本" + (i + 1)));
        }

        for (PrescriptionRecomAuditDataBO data : dataList) {
            List<String> row = new ArrayList<>();
            String auditStr = StrUtil.EMPTY;
            if (ObjectUtil.equals(data.getAuditStatus(), PrescriptionRecomStatusEnum.PASS.getVale())) {
                auditStr = PrescriptionRecomConstant.RECOM_PRESCRIPTION_PASS_DESC;
            } else if (ObjectUtil.equals(data.getAuditStatus(), PrescriptionRecomStatusEnum.REFUSE.getVale())) {
                auditStr = PrescriptionRecomConstant.RECOM_PRESCRIPTION_NOT_PASS_DESC;
            } else {
                auditStr = PrescriptionRecomStatusEnum.TO_AUDIT.getDesc();
            }
            row.add(auditStr);
            row.add(data.getRemark());
            row.add(StrUtil.toString(data.getId()));
            row.add(data.getName());
            List<WesternMedicineDetail> medicines = data.getMedicines();
            List<PrescriptionBusinessRelationResponse> responseList = data.getPrescriptionBusinessRelationResponses();
            for (WesternMedicineDetail medicineDetail : medicines) {
                row.add(medicineDetail.getMedicineName());
                row.add(String.valueOf(medicineDetail.getMedicineNum()));
                BigDecimalUtil.F2Y(medicineDetail.getCostPrice());
                row.add(null);
            }
            for (PrescriptionBusinessRelationResponse relationResponse : responseList) {
                row.add(relationResponse.getPrescriptionName());
                row.add(relationResponse.getRelationNum().toString());
                row.add(null);
            }
            int skuSize = Optional.ofNullable(medicines).map(List::size).orElse(0) +
                    Optional.ofNullable(responseList).map(List::size).orElse(0);

            int targetSize = (medicineCnt - skuSize) * 3 + 1;
            for (Integer i = 0; i < targetSize; i++) {
                if (i == targetSize - 1) {
                    row.add(Optional.ofNullable(data.getPrice()).orElse("0.00"));
                } else {
                    row.add("");
                }
            }
            content.add(row);
        }

        headerRow1.add(Collections.singletonList("推荐处方价格/元"));
        headerRow1.add(Collections.singletonList("成本"));
        headerRow1.add(Collections.singletonList("税务"));
        headerRow1.add(Collections.singletonList("费用"));
        headerRow1.add(Collections.singletonList("利润"));
        headerRow1.add(Collections.singletonList("利润率"));

        // 处理中文乱码并写入数据
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");

        ArrayBlockingQueue<ComplexHeadStylesBO> complexHeadStylesArrayBlockingQueue = new ArrayBlockingQueue<>(8);
        //前三个表头、后五个表头字段背景黄色
        for(int i = 0; i < 3; i++){
            complexHeadStylesArrayBlockingQueue.add(new ComplexHeadStylesBO(0, i, IndexedColors.YELLOW1.getIndex()));
        }
        for(int i = 5; i > 0; i--){
            complexHeadStylesArrayBlockingQueue.add(new ComplexHeadStylesBO(0, headerRow1.size() - i, IndexedColors.YELLOW1.getIndex()));
        }
        // 自定义表头策略
        HeadStyleWriteHandler headStyleWriteHandler = new HeadStyleWriteHandler(complexHeadStylesArrayBlockingQueue);
        try {
            String fileName = URLEncoder.encode("推荐处方审核数据" + cn.hutool.core.date.DateUtil.now(), "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream())
                    .head(headerRow1)
                    .registerWriteHandler(headStyleWriteHandler)
                    .registerWriteHandler(excelCellWidthStyleStrategy)
                    .sheet("推荐处方审核数据")
                    .doWrite(content);
        } catch (IOException ignored) {
            log.error("推荐处方审核数据excel导出异常", ignored);
        }
    }

    private void sendAuditMsgNotice(List<PrescriptionRecomAuditBO> recomAuditList) {
        log.info("审核成功发送系统通知,param:{}", JSONUtil.toJsonStr(recomAuditList));
        if (CollUtil.isEmpty(recomAuditList)) {
            return;
        }

        List<NoticePushMqRequest> needData = Lists.newArrayList();
        List<Long> doctorIds = recomAuditList.stream().map(PrescriptionRecomAuditBO::getDoctorId).collect(Collectors.toList());

        //医生信息Map
        Map<Long, com.drstrong.health.user.vo.doctor.DoctorVO> doctorMap = getDoctorMap(doctorIds);
        //医生绑定BD信息Map
        Map<Long, BsUserDoctorVO> doctorBindBdInfoMap = getDoctorBindBdInfo(doctorIds);

        for (PrescriptionRecomAuditBO bo : recomAuditList) {
            BsUserDoctorVO userDoctorVO = doctorBindBdInfoMap.get(bo.getDoctorId());
            com.drstrong.health.user.vo.doctor.DoctorVO doctorVO = doctorMap.get(bo.getDoctorId());
            if (ObjectUtil.isNull(userDoctorVO)) {
                log.info("医生未绑定BD,doctorId:{},prescriptionId:{}", bo.getDoctorId(), bo.getPrescriptionId());
                continue;
            }
            if (ObjectUtil.equals(bo.getAuditStatus(), PrescriptionRecomStatusEnum.PASS.getVale())) {
                needData.add(buildNoticePushMqRequest(bo.getPrescriptionName(), doctorVO.getUcUserId()));
                if (bo.getIsFirstUse()) {
                    log.info("审核通过首次上架发送乐桃通知, firstUse:{}, prescriptionId:{}", bo.getIsFirstUse(), bo.getPrescriptionId());
                    //发送乐桃消息
                    sendBatchLeTaoMsg(doctorVO, bo.getPrescriptionName(), doctorBindBdInfoMap, Optional.ofNullable(bo.getAuditUserId()).map(userId -> Long.valueOf(userId)).orElse(0L));
                }
                //完成工单
                completePrescriptionRecomDeniedByPrescriptionSn(bo.getPrescriptionSn(), PrescriptionRecomConstant.RECOM_PRESCRIPTION_PASS_DESC);
            } else if (ObjectUtil.equals(bo.getAuditStatus(), PrescriptionRecomStatusEnum.REFUSE.getVale())) {
                //处方审核未通过工单
                PrescriptionDeniedEventRequest deniedEventRequest = buildPrescriptionDeniedEventRequest(bo, userDoctorVO, doctorVO);
                String workOrderIdStr = workSendEventRemoteApiPlus.prescriptionRecomDenied(deniedEventRequest);

                log.info("创建处方审核未通过工单,workOrderId:{}", workOrderIdStr);
            }
        }
        //批量发送医生系统通知
        doctorFacadePlus.batchSendDoctorNotice(needData);
    }

    private Map<Long, com.drstrong.health.user.vo.doctor.DoctorVO> getDoctorMap(List<Long> doctorIds) {
        if (CollUtil.isEmpty(doctorIds)) {
            return Collections.emptyMap();
        }
        List<com.drstrong.health.user.vo.doctor.DoctorVO> doctorVOList = doctorFacadePlus.selectByDoctorIdList(doctorIds);
        if (CollUtil.isEmpty(doctorVOList)) {
            return Collections.emptyMap();
        }
        return doctorVOList.stream().collect(Collectors.toMap(com.drstrong.health.user.vo.doctor.DoctorVO::getId, i -> i, (k1, k2) -> k2));
    }

    private NoticePushMqRequest buildNoticePushMqRequest(String prescriptionName, Long ucDoctorId) {
        //医生系统通知参数构建
        NoticePushMqRequest request = new NoticePushMqRequest();
        String content = String.format(PrescriptionRecomConstant.PRESCRIPTION_RECOM_AUDIT_PASS_NOTICE, prescriptionName);
        request.setNoticeDetailSource(NoticeTypeEnum.NOTICETYPE_SYSTEM.getSource());
        request.setNoticeTypeId(NoticeTypeEnum.NOTICETYPE_SYSTEM.getCode());
        request.setUcUserIdList(Collections.singletonList(ucDoctorId));
        request.setAccountType(AccountTypeEnum.DOCTOR.getValue());
        request.setNoticeDetailTitle(content);
        request.setNoticeDetailClientType(AccountTypeEnum.DOCTOR.getValue());
        request.setNoticeDetailSendTime(cn.hutool.core.date.DateUtil.date());
        return request;
    }

    private MessageSendBatchRequest buildMessageSendBatchRequest(com.drstrong.health.user.vo.doctor.DoctorVO doctorVO, String prescriptionName, Long receiverUserId, Long auditUserId) {
        MessageSendBatchRequest sendBatchRequest = new MessageSendBatchRequest();
        sendBatchRequest.setContent(String.format(PrescriptionRecomConstant.DOCTOR_RECOM_PRESCRIPTION_LISTING_CONTENT, doctorVO.getHospitalName(), doctorVO.getName(), prescriptionName));
        sendBatchRequest.setTitle(PrescriptionRecomConstant.RECOM_PRESCRIPTION_LISTING_NOTIFICATION_TITLE);
        sendBatchRequest.setOperatorId(auditUserId);
        sendBatchRequest.setReceiverUserIds(Collections.singletonList(receiverUserId));
        sendBatchRequest.setMsgBizCode(LetaoBusinessCodeEnum.PRESCRIPTION.getValue());
        return sendBatchRequest;
    }

    private PrescriptionDeniedEventRequest buildPrescriptionDeniedEventRequest(PrescriptionRecomAuditBO bo, BsUserDoctorVO userDoctorVO, com.drstrong.health.user.vo.doctor.DoctorVO doctorVO) {
        PrescriptionDeniedEventRequest deniedEventRequest = new PrescriptionDeniedEventRequest();
        deniedEventRequest.setUcDoctorId(doctorVO.getUcUserId());
        deniedEventRequest.setDoctorId(bo.getDoctorId());
        deniedEventRequest.setUcDoctorName(doctorVO.getName());
        deniedEventRequest.setUcBDId(userDoctorVO.getBdUcId());
        deniedEventRequest.setErpId(userDoctorVO.getErpId());
        deniedEventRequest.setUcBDName(userDoctorVO.getBdName());
        deniedEventRequest.setAuditRemark(bo.getRemark());
        deniedEventRequest.setPrescriptionRecomId(bo.getPrescriptionId());
        deniedEventRequest.setPrescriptionRecomSn(bo.getPrescriptionSn());
        log.info("处方审核未通过创建工单请求参数,param:{}", JSONUtil.toJsonStr(deniedEventRequest));
        return deniedEventRequest;
    }

    private Map<Long, String> getPrescriptionAuditRemark(List<Long> preIds) {
        if (CollUtil.isEmpty(preIds)) {
            return MapUtil.empty();
        }
        List<PrescriptionRecomAuditBO> remarkList = prescriptionRecomMapper.getPrescriptionRecomAuditRemarkByPreIds(preIds);
        if (CollUtil.isEmpty(remarkList)) {
            return MapUtil.empty();
        }
        Map<Long, String> remarkMap = remarkList.stream().collect(Collectors.toMap(PrescriptionRecomAuditBO::getPrescriptionId, PrescriptionRecomAuditBO::getRemark));
        return remarkMap;
    }

    private PrescriptionRecomAuditBO buildPrescriptionRecomAuditBO(PrescriptionRecomAuditDTO dto, PrescriptionRecom recom) {
        PrescriptionRecomAuditBO bo = new PrescriptionRecomAuditBO();
        bo.setPrescriptionId(recom.getId());
        bo.setPrescriptionSn(recom.getPrescriptionSn());
        bo.setPrescriptionName(recom.getName());
        bo.setPrescriptionType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
        bo.setDoctorId(recom.getDoctorId());
        bo.setUcDoctorId(Optional.ofNullable(doctorFacadePlus.selectUcUserIdByDoctorId(recom.getDoctorId())).orElse(0L));
        bo.setAuditType(PrescriptionRecommendConstant.AUDIT_TYPE_ARTIFICIAL);
        bo.setBeforeAuditStatus(recom.getAuditStatus());
        bo.setAuditStatus(dto.getAuditStatus());
        bo.setAuditRole(dto.getAuditRole());
        bo.setAuditUserId(String.valueOf(dto.getOperatorId()));
        bo.setAuditName(dto.getOperatorName());
        bo.setRemark(StrUtil.isEmpty(dto.getRemark()) ? StrUtil.EMPTY : dto.getRemark());
        bo.setCreatedBy(dto.getOperatorName());
        bo.setIsFirstUse(ObjectUtil.equals(recom.getUsed(), PrescriptionUseStateEnum.NOT_USED.getCode()) &&
                ObjectUtil.equals(dto.getAuditStatus(), PrescriptionRecomStatusEnum.PASS.getVale()));
        return bo;
    }

    private PrescriptionRecomAuditDTO buildPrescriptionRecomAuditDTO(Integer auditStatus, String auditRemark, PrescriptionRecom prescriptionRecom) {
        JwtUser user = UserUtils.getUser();
        PrescriptionRecomAuditDTO dto = new PrescriptionRecomAuditDTO();
        dto.setPrescriptionId(prescriptionRecom.getId());
        dto.setPrescriptionSn(prescriptionRecom.getPrescriptionSn());
        dto.setDoctorId(prescriptionRecom.getDoctorId());
        dto.setAuditType(PrescriptionRecommendConstant.AUDIT_TYPE_ARTIFICIAL);
        dto.setBeforeAuditStatus(prescriptionRecom.getAuditStatus());
        dto.setAuditStatus(auditStatus);
        dto.setAuditRole(Optional.ofNullable(user)
                .map(JwtUser::getRoles)
                .filter(roles -> !roles.isEmpty())
                .map(roles -> roles.get(0)).orElse(StrUtil.EMPTY));
        dto.setAuditUserId(String.valueOf(user.getId()));
        dto.setAuditName(user.getUsername());
        dto.setRemark(auditRemark);
        dto.setOperatorId(user.getId());
        dto.setOperatorName(user.getUsername());
        log.info("buildPrescriptionRecomAuditDTO,param:{}", JSONUtil.toJsonStr(dto));
        return dto;
    }

    private void handlePrescriptionRecomPrice(Map<String, List<SkuCanStockResponse>> stockMap, Map<Long, BigDecimal> priceMap, List<PrescriptionRecomAuditDataBO> data, List<PrescriptionRecom> prescriptionRecomList) {

        if (CollUtil.isEmpty(prescriptionRecomList)) {
            return;
        }

        Map<Long, PrescriptionRecomAuditDataBO> patientVOMap = data.stream().collect(Collectors.toMap(PrescriptionRecomAuditDataBO::getId, i -> i));
        for (PrescriptionRecom prescriptionRecom : prescriptionRecomList) {
            PrescriptionRecomAuditDataBO auditDataBO = patientVOMap.get(prescriptionRecom.getId());
            if (ObjectUtil.isNull(auditDataBO)) {
                continue;
            }
            BigDecimal price = priceMap.getOrDefault(prescriptionRecom.getId(), BigDecimal.ZERO);
            auditDataBO.setPrice(NumberUtil.toStr(price));
            List<WesternMedicineDetail> medicines = auditDataBO.getMedicines();
            if (CollUtil.isEmpty(medicines)) {
                continue;
            }
            for (WesternMedicineDetail medicine : medicines) {
                List<SkuCanStockResponse> stockList = stockMap.get(medicine.getMedicineCode() + "_" + prescriptionRecom.getAgencyId());
                if (CollUtil.isEmpty(stockList)) {
                    medicine.setCostPrice(0L);
                } else {
                    Long maxCostPriceItem = stockList.stream()
                            .max(Comparator.comparing(SkuCanStockResponse::getCostPrice)).map(SkuCanStockResponse::getCostPrice).orElse(0L);
                    medicine.setCostPrice(maxCostPriceItem);
                }
            }
        }
    }
    public List<PrescriptionBusinessRelationResponse> getPrescriptionBusinessRelationResponse(Set<String> businessSnSet){
        PrescriptionBusinessRelationRequest relationRequest = new PrescriptionBusinessRelationRequest();
        relationRequest.setRelationBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        relationRequest.setBusinessCodeSet(businessSnSet);
        relationRequest.setBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
        List<PrescriptionBusinessRelationResponse> responseList = recommendFeignClientPro.selectPrescriptionBusinessRelation(relationRequest);
        setProtocolPrescriptions(responseList);
        return responseList;
    }

    private void completePrescriptionRecomDeniedByPrescriptionSn(String prescriptionSn, String changeDesc) {
        log.info("完成推荐处方审核未通过工单-ByPrescriptionSn,prescriptionSn:{},changeDesc:{}", prescriptionSn, changeDesc);
        try {
            PrescriptionRecom prescriptionRecom = this.baseMapper.selectByPrescriptionSn(prescriptionSn);
            completePrescriptionRecomDenied(prescriptionRecom, changeDesc);
        } catch (Exception e){
            log.error("推荐处方审核未通过工单完成失败", e);
        }
    }

    private void completePrescriptionRecomDeniedByPreId(Long preId, String changeDesc) {
        log.info("完成推荐处方审核未通过工单-ByPreId,preId:{},changeDesc:{}", preId, changeDesc);
        try {
            PrescriptionRecom prescriptionRecom = this.getById(preId);
            completePrescriptionRecomDenied(prescriptionRecom, changeDesc);
        } catch (Exception e) {
            log.error("推荐处方审核未通过工单完成失败", e);
        }
    }

    private void completePrescriptionRecomDenied(PrescriptionRecom prescriptionRecom, String changeDesc){
        log.info("发送MQ完成推荐处方审核未通过工单,prescriptionRecom:{},changeDesc:{}", JSONUtil.toJsonStr(prescriptionRecom), changeDesc);
        String prescriptionSn = prescriptionRecom.getPrescriptionSn();
        if (ObjectUtil.isNull(prescriptionRecom)) {
            log.info("推荐处方不存在:{}", prescriptionSn);
            return;
        }

        if (ObjectUtil.notEqual(prescriptionRecom.getPrescriptionSource(), PrescriptionSourceTypeEnum.DOCTOR.getValue())) {
            log.info("推荐处方非合作推荐方:{}", prescriptionSn);
            return;
        }

        if (ObjectUtil.isNull(prescriptionRecom.getDoctorId())) {
            log.info("推荐处方医生id不存在:{}", prescriptionSn);
            return;
        }

        try {
            PrescriptionRecomDeniedCompleteMqMsg msg = new PrescriptionRecomDeniedCompleteMqMsg();
            Long ucDoctorId = doctorFacadePlus.selectUcUserIdByDoctorId(prescriptionRecom.getDoctorId());
            msg.setProcessTitle(String.format(PrescriptionRecommendConstant.RECOM_PRESCRIPTION_STATUS_CHANGE, changeDesc));
            msg.setPrescriptionRecomSn(prescriptionSn);
            msg.setUcDoctorId(ucDoctorId);
            mqMessageHandler.sendMsg(workOrderEventTopic, tagIdPrescriptionRecomDeniedComplete, msg);
        } catch (Exception e) {
            log.error("发送MQ完成推荐处方审核未通过工单,prescriptionSn:{}", prescriptionSn, e);
        }
    }

    private Boolean checkIsModify(PrescriptionRecomEditVO editVO) {
        PrescriptionRecom prescriptionRecom = prescriptionRecomMapper.getById(editVO.getId());
        if (isModified(editVO.getName(), prescriptionRecom.getName()) ||
                isModified(editVO.getRecomReason(), prescriptionRecom.getRecomReason()) ||
                isModified(editVO.getAgencyId(), prescriptionRecom.getAgencyId()) ||
                isModified(editVO.getPrescriptionSource(), prescriptionRecom.getPrescriptionSource()) ||
                isModified(editVO.getDoctorId(), prescriptionRecom.getDoctorId()) ||
                isModified(editVO.getSourceRemark(), prescriptionRecom.getSourceRemark()) ||
                !Optional.ofNullable(editVO.getSelfRecommendDoctorInfo()).map(HashSet::new).equals(Optional.ofNullable(prescriptionRecom.getSelfRecommendDoctorInfo()).map(HashSet::new)) ||
                isModified(editVO.getSuggestionCycleBegin(), prescriptionRecom.getSuggestionCycleBegin()) ||
                isModified(editVO.getSuggestionCycleEnd(), prescriptionRecom.getSuggestionCycleEnd()) ||
                isModified(editVO.getTreatmentCourse(), prescriptionRecom.getTreatmentCourse()) ||
                isModified(editVO.getSingleTreatmentDays(), prescriptionRecom.getSingleTreatmentDays()) ||
                !isDiagnosesEqual(editVO.getDiagnoses(), prescriptionRecom.getId()) ||
                !isMedicinesEqual(editVO.getMedicines(), prescriptionRecom.getId()) ||
                !isBusinessRelationsEqual(editVO.getPrescriptionBusinessRelationRequests(), prescriptionRecom.getPrescriptionSn())) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private boolean isModified(Object editValue, Object originalValue) {
        return !ObjectUtil.equal(editValue, originalValue);
    }

    private boolean isDiagnosesEqual(List<Diagnosis> diagnoses, Long recomId) {
        List<PrescriptionRecomDiagnosis> sourceDiagnoses = prescriptionRecomDiagnosisMapper.getByRecomId(recomId);
        if (diagnoses.size() != sourceDiagnoses.size()) {
            return false;
        }
        Set<String> diagnosisSet = diagnoses.stream()
                .map(diagnosis -> diagnosis.getChinese() + "-" + diagnosis.getId())
                .collect(Collectors.toSet());
        Set<String> sourceDiagnosesSet = sourceDiagnoses.stream()
                .map(diagnosis -> diagnosis.getRecomType() + "-" + diagnosis.getDiagnosisId())
                .collect(Collectors.toSet());
        return diagnosisSet.equals(sourceDiagnosesSet);
    }

    private boolean isMedicinesEqual(List<WesternMedicineVO> medicines, Long recomId) {
        List<PrescriptionRecomDetail> sourceDetailList = prescriptionRecomDetailMapper.selectByRecomId(recomId);
        if (medicines.size() != sourceDetailList.size()) {
            return false;
        }
        Set<String> medicinesSet = medicines.stream()
                .map(m -> m.getMedicineCode() + "-" + m.getMedicineNum())
                .collect(Collectors.toSet());
        Set<String> sourceDetailSet = sourceDetailList.stream()
                .map(d -> d.getMedicineCode() + "-" + d.getMedicineNum())
                .collect(Collectors.toSet());
        return medicinesSet.equals(sourceDetailSet);
    }

    private boolean isBusinessRelationsEqual(List<PrescriptionBusinessRelationRequest> rr, String prescriptionSn) {
        List<PrescriptionBusinessRelationResponse> rp = getPrescriptionBusinessRelationResponse(prescriptionSn);
        if (rr.size() != rp.size()) {
            return false;
        }
        Set<String> rrSet = rr.stream()
                .map(r -> r.getRelationBusinessCode() + "-" + r.getRelationNum())
                .collect(Collectors.toSet());
        Set<String> rpSet = rp.stream()
                .map(p -> p.getRelationBusinessCode() + "-" + p.getRelationNum())
                .collect(Collectors.toSet());
        return rrSet.equals(rpSet);
    }

    private Boolean addAuditFailInfo(PrescriptionRecom prescriptionRecom, PrescriptionRecomAuditResultExcelVO excelVO, Integer exportAuditStatus, List<OperationPrescriptionFailVO> failInfoList, Set<Long> preRecomIds) {

        if (ObjectUtil.isNull(prescriptionRecom)) {
            log.info("推荐处方不存在,id:{}", excelVO.getId());
            failInfoList.add(new OperationPrescriptionFailVO(excelVO.getId(), excelVO.getPrescriptionName(), PrescriptionRecomConstant.PRESCRIPTION_RECOM_ID_NOT_EXISTENCE));
            return Boolean.FALSE;
        }

        Long prescriptionRecomId = prescriptionRecom.getId();
        Integer auditStatus = prescriptionRecom.getAuditStatus();

        if (preRecomIds.contains(prescriptionRecomId)) {
            log.info("推荐处方数据重复,id:{}", prescriptionRecomId);
            failInfoList.add(new OperationPrescriptionFailVO(excelVO.getId(), excelVO.getPrescriptionName(), PrescriptionRecomConstant.PRESCRIPTION_RECOM_DATA_REPEAT));
            return Boolean.FALSE;
        }
        preRecomIds.add(prescriptionRecomId);

        if (StrUtil.isEmpty(excelVO.getAuditStatusDesc())) {
            log.info("推荐状态不能为空,id:{}", prescriptionRecomId);
            failInfoList.add(new OperationPrescriptionFailVO(excelVO.getId(), prescriptionRecom.getName(), PrescriptionRecomConstant.PRESCRIPTION_RECOM_AUDIT_STATUS_NOT_NULL));
            return Boolean.FALSE;
        }

        if (ObjectUtil.equals(exportAuditStatus, -1)) {
            log.info("推荐处方审核状态不正确,id:{}", prescriptionRecomId);
            failInfoList.add(new OperationPrescriptionFailVO(excelVO.getId(), prescriptionRecom.getName(), PrescriptionRecomConstant.PRESCRIPTION_RECOM_AUDIT_STATUS_NOT_CORRECT));
            return Boolean.FALSE;
        }

        if (StrUtil.isNotEmpty(excelVO.getRemark()) && excelVO.getRemark().length() > 200) {
            log.info("审核备注字数不能超过200,id:{}", prescriptionRecomId);
            failInfoList.add(new OperationPrescriptionFailVO(excelVO.getId(), prescriptionRecom.getName(), PrescriptionRecomConstant.PRESCRIPTION_RECOM_AUDIT_REMARK_EXTRA_LONG));
            return Boolean.FALSE;
        }

        if (ObjectUtil.equals(auditStatus, PrescriptionRecomStatusEnum.PASS.getVale())) {
            log.info("推荐处方已审核通过,id:{}", prescriptionRecomId);
            failInfoList.add(new OperationPrescriptionFailVO(excelVO.getId(), prescriptionRecom.getName(), PrescriptionRecomConstant.PRESCRIPTION_RECOM_ORIGINAL_AUDIT_PASS));
            return Boolean.FALSE;
        } else if (ObjectUtil.equals(auditStatus, PrescriptionRecomStatusEnum.REFUSE.getVale())) {
            log.info("推荐处方已审核不通过,id:{}", prescriptionRecomId);
            failInfoList.add(new OperationPrescriptionFailVO(excelVO.getId(), prescriptionRecom.getName(), PrescriptionRecomConstant.PRESCRIPTION_RECOM_ORIGINAL_AUDIT_REFUSE));
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    private Map<String, List<SkuCanStockResponse>> querySkuBaseDetailInfoBySkuCodes(List<PrescriptionRecomDetail> prescriptionRecomDetailList) {
        Map<String, List<SkuCanStockResponse>> result = new HashMap<>();

        if (CollUtil.isEmpty(prescriptionRecomDetailList)) {
            return result;
        }

        // 创建SKU请求列表
        List<QueryAgencySkuRequest> skuRequests = prescriptionRecomDetailList.stream().map(detail -> {
            QueryAgencySkuRequest skuRequest = new QueryAgencySkuRequest();
            skuRequest.setSkuId(detail.getMedicineId());
            skuRequest.setAgencyId(Long.valueOf(detail.getAgencyId()));
            skuRequest.setRecommendType(detail.getRecomType());
            return skuRequest;
        }).collect(Collectors.toList());

        List<SkuBaseDetailInfoResponse> responses = productRemotePlus.querySkuBaseDetailInfoBySkuCodes(skuRequests);
        if (CollUtil.isEmpty(responses)) {
            return result;
        }

        Map<String, Set<String>> skuCodeMap = responses.stream().collect(Collectors.groupingBy(
                SkuBaseDetailInfoResponse::getSkuCode,
                Collectors.collectingAndThen(
                        Collectors.toList(),
                        list -> list.stream().flatMap(response -> {
                            String skuCode = response.getSkuCode();
                            String oldSkuCode = response.getOldSkuCode();
                            Long agencyId = response.getAgencyId();
                            return Stream.of(skuCode + "_" + agencyId, oldSkuCode + "_" + agencyId);
                        }).collect(Collectors.toSet())
                )
        ));

        ArrayList<String> skuCodeList = ListUtil.toList(skuCodeMap.keySet());
        List<SkuCanStockResponse> stockResponses = stockManageRemoteApiPlus.getBySkuCodes(skuCodeList);
        Map<String, List<SkuCanStockResponse>> stockResponseMap = stockResponses.stream().collect(Collectors.groupingBy(SkuCanStockResponse::getSkuCode));

        skuCodeMap.forEach((skuCode, oldSkuCodes) -> oldSkuCodes.forEach(oldSkuCode -> result.put(oldSkuCode, stockResponseMap.getOrDefault(skuCode, Collections.emptyList()))));

        return result;
    }

    private void sendBatchLeTaoMsg(com.drstrong.health.user.vo.doctor.DoctorVO doctorVO, String prescriptionName, Map<Long, BsUserDoctorVO> doctorBindBdInfoMap, Long operatorId) {
        if (ObjectUtil.isNull(doctorVO)) {
            log.error("医生不存在");
            return;
        }
        Long doctorId = doctorVO.getId();
        if (MapUtil.isEmpty(doctorBindBdInfoMap)) {
            return;
        }
        try {
            List<String> erpIds = doctorBindBdInfoMap.values().stream().map(BsUserDoctorVO::getErpId).collect(Collectors.toList());
            Map<String, Long> letaoUserIdMap = userRemoteApiPlus.mapUserIdsByStaffList(erpIds);
            BsUserDoctorVO userDoctorVO = doctorBindBdInfoMap.get(doctorId);
            if (ObjectUtil.isNull(userDoctorVO)) {
                log.warn("发送乐桃消息医生未绑定BD,doctorId:{}", doctorId);
                return;
            }
            MessageSendBatchRequest sendBatchRequest = buildMessageSendBatchRequest(doctorVO, prescriptionName, letaoUserIdMap.get(userDoctorVO.getErpId()), Optional.ofNullable(operatorId).orElse(0L));
            letaoMessageRemoteApiPlus.sendBatch(sendBatchRequest);
        } catch (Exception e) {
            log.error("推送乐桃消息异常", e);
        }
    }

}
