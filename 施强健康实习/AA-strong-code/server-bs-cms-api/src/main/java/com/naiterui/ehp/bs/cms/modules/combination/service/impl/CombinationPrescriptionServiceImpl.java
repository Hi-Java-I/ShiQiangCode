package com.naiterui.ehp.bs.cms.modules.combination.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.utils.CollectionUtils;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.PageVO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.request.combination.*;
import com.drstrong.health.common.request.prescription.PrescriptionOperationLogRequest;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.combination.*;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.MedicineDetailInfoDTO;
import com.drstrong.health.common.vo.recom.UsageDetailDTO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.stock.SkuCanStockDTO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.QuerySkuDetailByNameReq;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.ware.enums.SkuStatusEnum;
import com.drstrong.health.ware.enums.StockTypeEnum;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bs.cms.common.enums.AgencyEnum;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageUtil;
import com.naiterui.ehp.bs.cms.common.utils.QiWeiMessageUtil;
import com.naiterui.ehp.bs.cms.modules.combination.constants.BaseCombinationConstant;
import com.naiterui.ehp.bs.cms.modules.combination.feign.IRecommendFeignClient;
import com.naiterui.ehp.bs.cms.modules.combination.feign.plus.ProductBussinessPlus;
import com.naiterui.ehp.bs.cms.modules.combination.feign.plus.RecommendFeignPlus;
import com.naiterui.ehp.bs.cms.modules.combination.service.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.cms.modules.combination.utils.CustomerIdGenerator;
import com.naiterui.ehp.bs.cms.modules.combination.vo.CheckCombinationImportResponse;
import com.naiterui.ehp.bs.cms.modules.combination.vo.CheckCombinationImportVO;
import com.naiterui.ehp.bs.cms.modules.combination.vo.CombinationPrescriptionExcelVO;
import com.naiterui.ehp.bs.cms.modules.combination.vo.CombinationSkuInfoDTO;
import com.naiterui.ehp.bs.cms.modules.prescription.feign.IPrescriptionFeignClient;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2024/12/31 13:59
 * @ClassName: CombinationPrescriptionServiceImpl
 * @Description : 组合方ServiceImpl
 */
@Service
@Slf4j
public class CombinationPrescriptionServiceImpl implements ICombinationPrescriptionService {

    @Resource
    private RecommendFeignPlus recommendFeignPlus;

    @Resource
    private IRecommendFeignClient recommendFeignClient;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    private QiWeiMessageUtil qiWeiMessageUtil;

    @Resource
    private ProductBussinessPlus productBussinessPlus;

    @Resource
    private IPrescriptionFeignClient prescriptionFeignClient;

    @Value("${combination.prescription.max.upload.size:500}")
    private Integer maxUploadSize;

    @Value("${combination.upload.check.btn:true}")
    private Boolean checkBtn;

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    public void saveOrUpdateCombinationPrescription(SaveOrUpdateCombinationRequest request) {
        // 为了抛出对应的异常
        recommendFeignClient.saveOrUpdateCombinationPrescription(request);
    }

    @Override
    public PageResult<CombinationPrescriptionInfoVO> queryCombinationPage(QueryCombinationPrescriptionRequest request) {
        return recommendFeignPlus.queryCombinationPage(request);
    }

    @Override
    public BatchOperationPrescriptionResponse deleteCombinationPrescription(DelCombinationRequest request) {
        return recommendFeignPlus.deleteCombinationPrescription(request);
    }

    @Override
    public PageResult<PrescriptionOperationLogVO> queryCombinationOperationLogList(PrescriptionOperationLogRequest request) {
        return recommendFeignPlus.queryCombinationOperationLogList(request);
    }

    @Override
    public CombinationPrescriptionDetailVO queryCombinationPrescriptionDetail(Long combinationId) {
        return recommendFeignPlus.queryCombinationPrescriptionDetail(combinationId);
    }

    @Override
    public CombinationPrescriptionDetailVO queryCombinationOperationLogDetail(Long operationId) {
        return recommendFeignPlus.queryCombinationOperationLogDetail(operationId);
    }

    @Override
    public String calculateCombinationPrescriptionTotalPrice(CalculateCombinationTotalPriceRequest request) {
        return recommendFeignPlus.calculateCombinationPrescriptionTotalPrice(request);
    }

    @Override
    public CheckCombinationMedicationInfoVO checkCombinationMedication(List<CombinationMedicationVO> combinationMedicationList) {
        return recommendFeignPlus.checkCombinationMedication(combinationMedicationList);
    }

    @Override
    public BatchOperationPrescriptionResponse updateCombinationUseStateByIds(UpdateUseStateCombinationRequest request) {
        return recommendFeignPlus.updateCombinationUseStateByIds(request);
    }

    @Override
    public Boolean checkCombinationUseState(UpdateUseStateCombinationRequest request) {
        return recommendFeignPlus.checkCombinationUseState(request);
    }

    @Override
    public CheckCombinationImportResponse checkCombinationImportExcel(MultipartFile file, Boolean checkExcelFlag) throws BusinessException, IOException {
        CheckCombinationImportResponse checkCombinationImportResponse = new CheckCombinationImportResponse();
        // 文件校验
        List<CombinationPrescriptionExcelVO> list;
        // 读取(校验表头)，再加一个空字符串，免得到时候多加了一个表头，只是清楚内容，没有删除，导致存在一个空字符串而导入不进去
        if (checkExcelFlag) {
            boolean b = checkExcelHeaders(file, BaseCombinationConstant.combinationExportText);
            if (!b) {
                // 自定义异常抛出
                throw new BusinessException("字段名称不正确or顺序不正确，上传失败");
            }
        }
        try {
            list = EasyExcel.read(file.getInputStream()).head(CombinationPrescriptionExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException("请按模板填写", e);
        }
        List<CheckCombinationImportVO> reList = new ArrayList<>();
        if (list.isEmpty()) {
            throw new BusinessException("至少上传1条数据");
        }
        if (list.size() > maxUploadSize) {
            throw new BusinessException("最多只能上传" + maxUploadSize + "条数据");
        }
        log.info("推荐方库—推荐方上传的Excel文件解析数据为 list.size:{}", list.size());
        Long operationUserId = UserUtils.getUser().getId();

        List<String> nameList = list.stream().map(CombinationPrescriptionExcelVO::getCombinationPrescriptionName).distinct().collect(Collectors.toList());

        Map<String, CombinationPrescriptionDetailVO> detailNameMap = recommendFeignPlus.getCombinationDetailByName(nameList);
        Map<Long, CombinationPrescriptionDetailVO> detailVOMap = detailNameMap.values().stream().collect(Collectors.toMap(CombinationPrescriptionDetailVO::getCombinationId, c -> c, (v1, v2) -> v1));
        // 根据关键字获取诊断Map
        Map<String, List<DiagnosisVO>> diagnosisVOMap = getDiagnosisVOMapByKey(list);
        // 获取协定方/商品明细
        Map<String, CheckPrescriptionOrSkuInfoVO> checkPrescriptionOrSkuInfoVOMap = getCheckPrescriptionOrSkuInfoVOMap(list);

        Map<Long, Long> idCountMap = list.stream()
                .map(CombinationPrescriptionExcelVO::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        Map<String, Long> nameCountMap = list.stream()
                .map(CombinationPrescriptionExcelVO::getCombinationPrescriptionName)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        for (CombinationPrescriptionExcelVO combinationPrescriptionExcelVO : list) {
            CheckCombinationImportVO vo = new CheckCombinationImportVO();
            populateBasicInfo(vo, combinationPrescriptionExcelVO, operationUserId);

            CombinationPrescriptionDetailVO detailVO = detailNameMap.get(combinationPrescriptionExcelVO.getCombinationPrescriptionName());

            boolean insertOrUpdateFlag = Boolean.FALSE;
            if (judgeCombinationIdExist(vo.getId())) {
                if (ObjectUtil.isEmpty(detailVO)) {
                    detailVO = detailVOMap.get(combinationPrescriptionExcelVO.getId());
                }
                if (ObjectUtil.isEmpty(detailVO)) {
                    vo.setCheckType(BaseCombinationConstant.CHECK_TYPE_FAIL);
                    vo.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_ID_NOT_EXIST);
                    reList.add(vo);
                    continue;
                }
                // 如果组合方 ID 存在，则认为是修改
                if (judgeCombinationStatus(vo, detailVO)) {
                    vo.setCheckType(BaseCombinationConstant.CHECK_TYPE_SUCCESS);
                    vo.setCheckResult(BaseCombinationConstant.CHECK_TYPE_SUCCESS_UPDATE);
                    insertOrUpdateFlag = Boolean.TRUE;
                } else {
                    // 推荐方 非 不使用状态（直接返回）
                    vo.setCheckType(BaseCombinationConstant.CHECK_TYPE_FAIL);
                    reList.add(vo);
                    continue;
                }
            } else {
                // 如果组合方 ID 不存在，则认为是新增
                vo.setCheckType(BaseCombinationConstant.CHECK_TYPE_SUCCESS);
                vo.setCheckResult(BaseCombinationConstant.CHECK_TYPE_SUCCESS_INSERT);
            }

            List<String> westernDiagnosisList = new ArrayList<>();
            List<String> chineseDiagnosisList = new ArrayList<>();
            if (StrUtil.isNotEmpty(vo.getWesternDiagnosisList())) {
                westernDiagnosisList = Arrays.stream(vo.getWesternDiagnosisList().split("//")).collect(Collectors.toList());
            }
            if (StrUtil.isNotEmpty(vo.getChineseDiagnosisList())) {
                chineseDiagnosisList = Arrays.stream(vo.getChineseDiagnosisList().split("//")).collect(Collectors.toList());
            }
            Map<String, Long> westernDiagnosisCountMap = westernDiagnosisList.stream()
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
            Map<String, Long> chineseDiagnosisCountMap = chineseDiagnosisList.stream()
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
            boolean validationPassed = performOtherValidations(vo, detailVO, diagnosisVOMap, combinationPrescriptionExcelVO, idCountMap, nameCountMap, westernDiagnosisList, chineseDiagnosisList, westernDiagnosisCountMap, chineseDiagnosisCountMap, insertOrUpdateFlag);

            // 如果非 SKU 校验失败，则跳过 SKU 校验
            if (!validationPassed) {
                vo.setCheckType(BaseCombinationConstant.CHECK_TYPE_FAIL);
                reList.add(vo);
                continue;
            }

            Boolean continueFlag = Boolean.TRUE;
            Boolean prescriptionExistFlag = Boolean.FALSE; // 是否有协定方
            List<String> allSkuCode = combinationPrescriptionExcelVO.getAllSkuCode();
            for (String skuCode : allSkuCode) {
                Integer code = ProductTypeEnum.getCodeByMark(skuCode);
                if (ObjectUtil.equals(code, ProductTypeEnum.AGREEMENT_COMBINATION.getCode())) {
                    prescriptionExistFlag = Boolean.TRUE;
                    break;
                }
            }
            if (prescriptionExistFlag) {
                // 有协定方，做中医证型的校验
                continueFlag = judgeChineseDiagnosisExist(vo, vo.getChineseDiagnosisList());
            }

            // SKU 校验最后执行
            if (continueFlag) {
                List<String> skuValidationErrors = validateSKUs(combinationPrescriptionExcelVO, checkPrescriptionOrSkuInfoVOMap, vo);
                if (!skuValidationErrors.isEmpty()) {
                    vo.setCheckType(BaseCombinationConstant.CHECK_TYPE_FAIL);
                    vo.setCheckResult(String.join(", ", skuValidationErrors));
                    reList.add(vo);
                    continue;
                }
            }

            reList.add(vo);
        }

        // 最终结果判断
        if (CollectionUtil.isNotEmpty(reList)) {
            boolean hasSuccess = reList.stream()
                    .map(CheckCombinationImportVO::getCheckType)
                    .anyMatch(checkType -> ObjectUtil.equals(checkType, BaseCombinationConstant.CHECK_TYPE_SUCCESS));
            if (hasSuccess) {
                // 如果有一个符合校验规则，就能导入
                checkCombinationImportResponse.setFinalResult(Boolean.TRUE);
            }
        }
        log.info("推荐方库—推荐方上传的Excel文件校验数据结果为 reList.size:{}", reList.size());
        String taskId = CustomerIdGenerator.getId().toString();
        // 将这个list存到redis里面去，过期时间30min
        String redisKey = RedisKeyGenerator.getCombinationImportKey(taskId);
        Boolean isSet = redisTemplate.opsForValue().setIfAbsent(redisKey, JSONUtil.toJsonStr(reList));
        if (Boolean.TRUE.equals(isSet)) {
            // 设置过期时间，单位为 30 分钟
            redisTemplate.expire(redisKey, 30, TimeUnit.MINUTES);
        } else {
            log.warn("推荐方库—推荐方上传的Excel文件校验数据生成的redisKey重复, taskId:{}", taskId);
            throw new BusinessException("推荐方库—推荐方上传的Excel文件校验数据生成的redisKey重复，请重新上传");
        }
        checkCombinationImportResponse.setTaskId(taskId);
        return checkCombinationImportResponse;
    }

    /**
     * 检查Excel文件表头信息
     */
    public static boolean checkExcelHeaders(MultipartFile file, List<String> dataList) throws IOException {
        InputStream inputStream = null;
        try {
            byte[] byteArr = file.getBytes();
            inputStream = new ByteArrayInputStream(byteArr);
            Workbook workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            // 获取 excel 第一行数据（表头）
            Row row = sheet.getRow(0);
            // 存放表头信息
            List<String> headerList = new ArrayList<>();
            // 算下有多少列
            int colCount = sheet.getRow(0).getLastCellNum();
            for (int j = 0; j < colCount; j++) {
                Cell cell = row.getCell(j);
                String cellValue = cell.getStringCellValue().trim();
                if (StrUtil.isNotEmpty(cellValue) && ObjectUtil.notEqual(cellValue, dataList.get(j))) {
                    return false;
                }
                headerList.add(cellValue);
            }
            return headerList.size() == dataList.size() - 1;
        } catch (Exception e) {
            log.info("CMS推荐方批量导入检查Excel文件表头信息, e:", e);
            return false;
        } finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
    }

    private Map<String, CheckPrescriptionOrSkuInfoVO> getCheckPrescriptionOrSkuInfoVOMap(List<CombinationPrescriptionExcelVO> list) {
        // 获取所有的skuCode
        List<String> codeList = list.stream()
                .map(CombinationPrescriptionExcelVO::getAllSkuCode)
                .flatMap(Collection::stream)
                .distinct()
                .collect(Collectors.toList());
        return recommendFeignPlus.getMapToPrescriptionOrSkuInfoVO(codeList);
    }

    private Map<String, List<DiagnosisVO>> getDiagnosisVOMapByKey(List<CombinationPrescriptionExcelVO> list) {
        // 获取所有的key
        Set<String> totalDiagnosisSet = new HashSet<>(); // 使用Set自动去重
        for (CombinationPrescriptionExcelVO item : list) {
            if (StrUtil.isNotEmpty(item.getWesternDiagnosisList())) {
                Collections.addAll(totalDiagnosisSet, item.getWesternDiagnosisList().split("//"));
            }
            if (StrUtil.isNotEmpty(item.getChineseDiagnosisList())) {
                Collections.addAll(totalDiagnosisSet, item.getChineseDiagnosisList().split("//"));
            }
        }
        // 过滤空值并转为List
        List<String> totalDiagnosisList = totalDiagnosisSet.stream()
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toList());
        return recommendFeignPlus.getAllDiagnosisByStr(totalDiagnosisList);
    }

    /**
     * 填充基本信息
     */
    private void populateBasicInfo(CheckCombinationImportVO vo, CombinationPrescriptionExcelVO source, Long operationUserId) {
        vo.setId(source.getId());
        vo.setSort(source.getSort());
        vo.setWesternDiagnosisList(source.getWesternDiagnosisList());
        vo.setChineseDiagnosisList(source.getChineseDiagnosisList());
        vo.setCombinationPrescriptionName(source.getCombinationPrescriptionName());
        vo.setSingleTreatmentDays(source.getSingleTreatmentDays());
        vo.setRecommendedTreatments(source.getRecommendedTreatments());
        vo.setAgencyName(source.getAgencyName());
        vo.setSkuCode1(source.getSkuCode1());
        vo.setSkuName1(source.getSkuName1());
        vo.setSkuCount1(source.getSkuCount1());
        vo.setSkuCode2(source.getSkuCode2());
        vo.setSkuName2(source.getSkuName2());
        vo.setSkuCount2(source.getSkuCount2());
        vo.setSkuCode3(source.getSkuCode3());
        vo.setSkuName3(source.getSkuName3());
        vo.setSkuCount3(source.getSkuCount3());
        vo.setSkuCode4(source.getSkuCode4());
        vo.setSkuName4(source.getSkuName4());
        vo.setSkuCount4(source.getSkuCount4());
        vo.setSkuCode5(source.getSkuCode5());
        vo.setSkuName5(source.getSkuName5());
        vo.setSkuCount5(source.getSkuCount5());
        vo.setSkuCode6(source.getSkuCode6());
        vo.setSkuName6(source.getSkuName6());
        vo.setSkuCount6(source.getSkuCount6());
        vo.setProjectIds(source.getProjectIds());
        vo.setUcDoctorIds(source.getUcDoctorIds());
        vo.setRelationCombinationSnList(source.getRelationCombinationSnList());
        vo.setOperationId(operationUserId);
    }

    /**
     * 校验除了sku的所有规则
     */
    private Boolean performOtherValidations(CheckCombinationImportVO vo, CombinationPrescriptionDetailVO detailVO,
                                            Map<String, List<DiagnosisVO>> diagnosisVOMap, CombinationPrescriptionExcelVO excelVO,
                                            Map<Long, Long> idCountMap, Map<String, Long> nameCountMap,
                                            List<String> westernDiagnosisList, List<String> chineseDiagnosisList,
                                            Map<String, Long> westernDiagnosisCountMap, Map<String, Long> chineseDiagnosisCountMap, Boolean insertOrUpdateFlag) {
        if (insertOrUpdateFlag) {
            if (!judgeCombinationId(vo, detailVO, excelVO.getId(), idCountMap)) {
                return Boolean.FALSE;
            }
        }
        if (!judgeDiagnosis(vo, diagnosisVOMap, westernDiagnosisList, westernDiagnosisCountMap)) {
            return Boolean.FALSE;
        }
        if (!judgeChineseDiagnosis(vo, diagnosisVOMap, chineseDiagnosisList, chineseDiagnosisCountMap)) {
            return Boolean.FALSE;
        }
        if (!judgeCombinationPrescriptionName(vo, detailVO, excelVO.getCombinationPrescriptionName(), nameCountMap, insertOrUpdateFlag)) {
            return Boolean.FALSE;
        }
        if (!judgeSort(vo, excelVO.getSort())) {
            return Boolean.FALSE;
        }
        if (!judgeSingleTreatmentDays(vo, excelVO.getSingleTreatmentDays())) {
            return Boolean.FALSE;
        }
        if (!judgeRecommendedTreatments(vo, excelVO.getRecommendedTreatments())) {
            return Boolean.FALSE;
        }
        if (!judgeAgencyName(vo, excelVO.getAgencyName())) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    // SKU 校验逻辑（最后执行）
    private List<String> validateSKUs(CombinationPrescriptionExcelVO combinationPrescriptionExcelVO, Map<String, CheckPrescriptionOrSkuInfoVO> map, CheckCombinationImportVO vo) {
        List<String> errors = new ArrayList<>();
        Set<String> skuSet = new HashSet<>();  // 用于存储已检查的 SKU
        validateSingleSKU(errors, skuSet, combinationPrescriptionExcelVO.getSkuCode1(), combinationPrescriptionExcelVO.getSkuName1(), combinationPrescriptionExcelVO.getSkuCount1(), 1, map.get(combinationPrescriptionExcelVO.getSkuCode1()), vo);
        validateSingleSKU(errors, skuSet, combinationPrescriptionExcelVO.getSkuCode2(), combinationPrescriptionExcelVO.getSkuName2(), combinationPrescriptionExcelVO.getSkuCount2(), 2, map.get(combinationPrescriptionExcelVO.getSkuCode2()), vo);
        validateSingleSKU(errors, skuSet, combinationPrescriptionExcelVO.getSkuCode3(), combinationPrescriptionExcelVO.getSkuName3(), combinationPrescriptionExcelVO.getSkuCount3(), 3, map.get(combinationPrescriptionExcelVO.getSkuCode3()), vo);
        validateSingleSKU(errors, skuSet, combinationPrescriptionExcelVO.getSkuCode4(), combinationPrescriptionExcelVO.getSkuName4(), combinationPrescriptionExcelVO.getSkuCount4(), 4, map.get(combinationPrescriptionExcelVO.getSkuCode4()), vo);
        validateSingleSKU(errors, skuSet, combinationPrescriptionExcelVO.getSkuCode5(), combinationPrescriptionExcelVO.getSkuName5(), combinationPrescriptionExcelVO.getSkuCount5(), 5, map.get(combinationPrescriptionExcelVO.getSkuCode5()), vo);
        validateSingleSKU(errors, skuSet, combinationPrescriptionExcelVO.getSkuCode6(), combinationPrescriptionExcelVO.getSkuName6(), combinationPrescriptionExcelVO.getSkuCount6(), 6, map.get(combinationPrescriptionExcelVO.getSkuCode6()), vo);
        if (StrUtil.isNotEmpty(combinationPrescriptionExcelVO.getSkuCode7())) {
            errors.add(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_HAVE_MAX);
        }
        return errors;
    }

    /**
     * 判断SKU信息是否符合规则
     */
    private void validateSingleSKU(List<String> errors, Set<String> skuSet, String skuCode, String skuName, Integer skuCount, int index, CheckPrescriptionOrSkuInfoVO checkPrescriptionOrSkuInfoVO, CheckCombinationImportVO vo) {
        if (StrUtil.isEmpty(skuCode) && ObjectUtil.isEmpty(skuCount)) {
            // 说明没有，不去校验
            return;
        }
        // 检查是否重复
        if (skuSet.contains(skuCode)) {
            errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_DUPLICATE, "产品" + index));
            return;
        }
        // 将当前 SKU 添加到集合中，后续会检查是否重复
        skuSet.add(skuCode);
        if (StrUtil.isEmpty(skuCode)) {
            errors.add((String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_IS_NOT_NULL, "产品" + index)));
            return;
        }
        if (ObjectUtil.isEmpty(skuCount)) {
            errors.add((String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_COUNT_IS_NULL, "产品" + index)));
            return;
        }
        if (ObjectUtil.isEmpty(checkPrescriptionOrSkuInfoVO)) {
            errors.add((String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_IS_NOT_EXIST, "产品" + index)));
            return;
        }
        // 如果有协定方类型，中医证型必填
        // 判断一下是否是该互联网医院（该药品是不是该互联网医院下的）
        AgencyEnum agencyEnum = AgencyEnum.getByContent(vo.getAgencyName());
        if (ObjectUtil.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), checkPrescriptionOrSkuInfoVO.getSkuType())) {
            PrescriptionVO prescriptionVO = checkPrescriptionOrSkuInfoVO.getPrescriptionVO();
            if (ObjectUtil.isEmpty(prescriptionVO)) {
                errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_IS_NOT_EXIST, "产品" + index));
            }
            // 肯定会存在
            if (ObjectUtil.notEqual(prescriptionVO.getAgencyId(), agencyEnum.getCode())) {
                // 该药品不是该互联网医院下
                errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_NOT_EXIST_AGENCY, "产品" + index));
            }
            if (ObjectUtil.equals(PrescriptionUseStateEnum.NOT_USED.getCode(), prescriptionVO.getUseState())
                    || ObjectUtil.equals(PrescriptionEfficientStatusEnum.INVALID.getValue(), prescriptionVO.getEfficientStatus())
                    || ObjectUtil.notEqual(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue(), prescriptionVO.getAuditStatus())) {
                // 不使用状态
                errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_PRESCRIPTION_STATUS, "产品" + index));
            }
            // 用法用量
            if (ObjectUtil.isEmpty(prescriptionVO.getUsageDosage())) {
                errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_USAGE_DOSAGE_IS_NOT_EXIST, "产品" + index));
            }
            if (StrUtil.isNotEmpty(skuName) && StrUtil.isNotEmpty(prescriptionVO.getPrescriptionName())) {
                // 校验名字
                if (!StrUtil.equals(skuName.trim(), prescriptionVO.getPrescriptionName().trim())) {
                    errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_CODE_AND_NAME_IS_NOT_MATCH, "产品" + index));
                }
            }
            if (skuCount > BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_COUNT_MAX) {
                errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_COUNT_MAX_STR, "产品" + index));
            }
        } else if (ObjectUtil.equals(ProductTypeEnum.MEDICINE.getCode(), checkPrescriptionOrSkuInfoVO.getSkuType()) ||
                ObjectUtil.equals(ProductTypeEnum.CHINESE_PATENT.getCode(), checkPrescriptionOrSkuInfoVO.getSkuType()) ||
                ObjectUtil.equals(ProductTypeEnum.HEALTH.getCode(), checkPrescriptionOrSkuInfoVO.getSkuType())) {
            MedicineDetailInfoDTO skuInfoVO = checkPrescriptionOrSkuInfoVO.getSkuInfoVO();
            if (ObjectUtil.isEmpty(skuInfoVO)) {
                errors.add(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_IS_NOT_EXIST);
            }
            // 肯定会存在
            if (ObjectUtil.notEqual(skuInfoVO.getAgencyId(), Long.valueOf(agencyEnum.getCode()))) {
                // 该药品不是该互联网医院下
                errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_NOT_EXIST_AGENCY, "产品" + index));
            }
            if (ObjectUtil.notEqual(SkuStatusEnum.SKU_UP.getCode(), skuInfoVO.getSkuStatus())) {
                errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_IS_OFF, "产品" + index));
            }
            if (ObjectUtil.isEmpty(skuInfoVO.getSkuCanStockDTOList())) {
                errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_IS_NOT_WARE, "产品" + index));
            } else {
                boolean stockCountFlag = skuInfoVO.getSkuCanStockDTOList().stream()
                        .allMatch(sku -> sku.getAvailableQuantity() < skuCount);
                if (stockCountFlag) {
                    errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_IS_NOT_ENOUGH, "产品" + index));
                }
            }
            // 用法用量
            if (ObjectUtil.isEmpty(skuInfoVO.getUsageDetailVO()) && ObjectUtil.notEqual(ProductTypeEnum.HEALTH.getCode(), checkPrescriptionOrSkuInfoVO.getSkuType())) {
                errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_USAGE_DOSAGE_IS_NOT_EXIST, "产品" + index));
            }
            if (StrUtil.isNotEmpty(skuName) && StrUtil.isNotEmpty(skuInfoVO.getSkuName())) {
                // 校验名字
                if (!StrUtil.equals(skuName.trim(), skuInfoVO.getSkuName().trim())) {
                    errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_CODE_AND_NAME_IS_NOT_MATCH, "产品" + index));
                }
            }
            if (skuCount > BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_COUNT_MAX) {
                errors.add(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_COUNT_MAX_STR, "产品" + index));
            }
        }

        if (index > BaseCombinationConstant.MEDICATION_MAX_SIZE) {
            errors.add(BaseCombinationConstant.CHECK_TYPE_FAIL_SKU_HAVE_MAX);
        }
    }

    /**
     * 判断组合方ID是否符合规则
     * @return TRUE符合规则，FALSE不符合规则
     */
    private Boolean judgeCombinationIdExist(Long combinationId) {
        if (ObjectUtil.isEmpty(combinationId)) {
            // 没有组合方ID，直接通过
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    private Boolean judgeCombinationId(CheckCombinationImportVO checkCombinationImportVO, CombinationPrescriptionDetailVO combinationPrescriptionDetailVO, Long combinationId, Map<Long, Long> idCountMap) {
        // 有组合方ID，判断是否存在 | 重复
        if (ObjectUtil.isEmpty(combinationPrescriptionDetailVO)) {
            // 说明没有组合方（不存在error）
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_ID_NOT_EXIST);
            return Boolean.FALSE;
        }
        Long count = idCountMap.getOrDefault(combinationId, 0L);
        if (count > 1) {
            // 重复（excel里面的ID重复）
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_ID_REPEAT);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * 判断西医诊断是否符合规则(每一个诊断都要判断)
     */
    private Boolean judgeDiagnosis(CheckCombinationImportVO checkCombinationImportVO, Map<String, List<DiagnosisVO>> diagnosisVOMap, List<String> westernDiagnosisList, Map<String, Long> westernDiagnosisCountMap) {
        if (CollectionUtil.isEmpty(westernDiagnosisList)) {
            // 诊断为空
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_DIAGNOSIS_IS_NULL);
            return Boolean.FALSE;
        }
        if (ObjectUtil.isEmpty(diagnosisVOMap)) {
            // 诊断库为空
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_DIAGNOSIS_SQL_IS_NULL);
            return Boolean.FALSE;
        }
        if (westernDiagnosisList.size() > BaseCombinationConstant.DIAGNOSIS_MAX_SIZE) {
            checkCombinationImportVO.setCheckResult(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_DIAGNOSIS_GREATER_MAX, BaseCombinationConstant.DIAGNOSIS_MAX_SIZE));
            return Boolean.FALSE;
        }
        Map<String, List<DiagnosisVO>> filteredMap = diagnosisVOMap.entrySet().stream()
                .map(entry -> new AbstractMap.SimpleEntry<>(
                        entry.getKey(),
                        Optional.ofNullable(entry.getValue())
                                .orElse(Collections.emptyList())
                                .stream()
                                .filter(vo -> vo != null && Objects.equals(vo.getDiagnosisType(), BaseCombinationConstant.DIAGNOSIS))
                                .collect(Collectors.toList())
                ))
                .filter(entry -> !entry.getValue().isEmpty())  // 过滤掉空的List
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
        // 诊断不在诊断库中
        Set<String> westernDiagnosisSet = new HashSet<>(westernDiagnosisList);
        for (String westernDiagnosis : westernDiagnosisSet) {
            if (!filteredMap.containsKey(westernDiagnosis)) {
                checkCombinationImportVO.setCheckResult(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_DIAGNOSIS_NOT_EXIST, westernDiagnosis));
                return Boolean.FALSE;
            }
            Long count = westernDiagnosisCountMap.getOrDefault(westernDiagnosis, 0L);
            if (count > 1) {
                // 多个
                checkCombinationImportVO.setCheckResult(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_DIAGNOSIS_REPEAT, westernDiagnosis));
                return Boolean.FALSE;
            }
        }
        return Boolean.TRUE;
    }

    /**
     * 判断中医证型是否符合规则
     */
    private Boolean judgeChineseDiagnosis(CheckCombinationImportVO checkCombinationImportVO, Map<String, List<DiagnosisVO>> diagnosisVOMap, List<String> chineseDiagnosisList, Map<String, Long> chineseDiagnosisCountMap) {
        if (CollectionUtil.isNotEmpty(chineseDiagnosisList)) {
            // 数量超过10个
            if (chineseDiagnosisList.size() > BaseCombinationConstant.CHINESE_DIAGNOSIS_MAX_SIZE) {
                checkCombinationImportVO.setCheckResult(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_CHINESE_DIAGNOSIS_GREATER_MAX, BaseCombinationConstant.CHINESE_DIAGNOSIS_MAX_SIZE));
                return Boolean.FALSE;
            }
            // 证型不在证型库中
            if (CollectionUtil.isEmpty(diagnosisVOMap)) {
                checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_CHINESE_DIAGNOSIS_SQL_IS_NULL);
                return Boolean.FALSE;
            } else {
                Set<String> chineseDiagnosisSet = new HashSet<>(chineseDiagnosisList);
                Map<String, List<DiagnosisVO>> filteredMap = diagnosisVOMap.entrySet().stream()
                        .map(entry -> new AbstractMap.SimpleEntry<>(
                                entry.getKey(),
                                Optional.ofNullable(entry.getValue())
                                        .orElse(Collections.emptyList())
                                        .stream()
                                        .filter(vo -> vo != null && Objects.equals(vo.getDiagnosisType(), BaseCombinationConstant.CHINESE_DIAGNOSIS))
                                        .collect(Collectors.toList())
                        ))
                        .filter(entry -> !entry.getValue().isEmpty())  // 过滤掉空的List
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                Map.Entry::getValue
                        ));
                for (String chineseDiagnosis : chineseDiagnosisSet) {
                    if (!filteredMap.containsKey(chineseDiagnosis)) {
                        checkCombinationImportVO.setCheckResult(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_CHINESE_DIAGNOSIS_NOT_EXIST, chineseDiagnosis));
                        return Boolean.FALSE;
                    }
                    Long count = chineseDiagnosisCountMap.getOrDefault(chineseDiagnosis, 0L);
                    if (count > 1) {
                        // 多个
                        checkCombinationImportVO.setCheckResult(String.format(BaseCombinationConstant.CHECK_TYPE_FAIL_CHINESE_DIAGNOSIS_REPEAT, chineseDiagnosis));
                        return Boolean.FALSE;
                    }
                }
            }
        }
        return Boolean.TRUE;
    }

    private Boolean judgeChineseDiagnosisExist(CheckCombinationImportVO checkCombinationImportVO, String chineseDiagnosis) {
        if (StrUtil.isEmpty(chineseDiagnosis)) {
            // 诊断为空
            checkCombinationImportVO.setCheckType(BaseCombinationConstant.CHECK_TYPE_FAIL);
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_CHINESE_DIAGNOSIS_IS_NULL);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * 判断推荐方名称是否符合规则
     */
    private Boolean judgeCombinationPrescriptionName(CheckCombinationImportVO checkCombinationImportVO, CombinationPrescriptionDetailVO combinationPrescriptionDetailVO, String combinationPrescriptionName, Map<String, Long> nameCountMap, Boolean insertOrUpdateFlag) {
        if (StrUtil.isEmpty(combinationPrescriptionName)) {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_COMBINATION_NAME_IS_NOT_EMPTY);
            return Boolean.FALSE;
        }
        if (combinationPrescriptionName.length() > BaseCombinationConstant.NAME_MAX_SIZE) {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_COMBINATION_NAME_GREATER_MAX);
            return Boolean.FALSE;
        }
        Long count = nameCountMap.getOrDefault(combinationPrescriptionName, 0L);
        if (count > 1) {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_COMBINATION_NAME_REPEAT);
            return Boolean.FALSE;
        }
        // 修改的情况下，不需要去判断库中的名称重复
        if (insertOrUpdateFlag) {
            return Boolean.TRUE;
        }
        if (ObjectUtil.isNotEmpty(combinationPrescriptionDetailVO) && StrUtil.isNotEmpty(combinationPrescriptionDetailVO.getCombinationPrescriptionName()) && StrUtil.equals(combinationPrescriptionDetailVO.getCombinationPrescriptionName().trim(), combinationPrescriptionName.trim())) {
            // 名称重复(库中)
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_COMBINATION_NAME_REPEAT);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * 判断排序值是否符合规则
     */
    private Boolean judgeSort(CheckCombinationImportVO checkCombinationImportVO, Integer sort) {
        if (ObjectUtil.isEmpty(sort)) {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_SORT_IS_NOT_NULL);
            return Boolean.FALSE;
        }
        if (sort < BaseCombinationConstant.SORT_MIN_SIZE || sort > BaseCombinationConstant.SORT_MAX_SIZE) {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_SORT_IN_SECTION);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * 判断单疗程天数是否符合规则
     */
    private Boolean judgeSingleTreatmentDays(CheckCombinationImportVO checkCombinationImportVO, String singleTreatmentDays) {
        if (StrUtil.isEmpty(singleTreatmentDays)) {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_SINGLE_TREATMENT_DAYS_IS_NOT_NULL);
            return Boolean.FALSE;
        }
        Integer i = extractNumberFromString(singleTreatmentDays);
        if (ObjectUtil.isEmpty(i)) {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_SINGLE_TREATMENT_DAYS_ERROR);
            return Boolean.FALSE;
        }
        if (i < BaseCombinationConstant.SINGLE_TREATMENT_DAYS_MIN_SIZE || i > BaseCombinationConstant.SINGLE_TREATMENT_DAYS_MAX_SIZE) {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_SINGLE_TREATMENT_DAYS_IN_SECTION);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * 判断推荐疗程数是否符合规则
     */
    private Boolean judgeRecommendedTreatments(CheckCombinationImportVO checkCombinationImportVO, String recommendedTreatments) {
        if (StrUtil.isEmpty(recommendedTreatments)) {
            // 说明不需要校验
            return Boolean.TRUE;
        }
        String regex = "^([+-]?\\d+)(~([+-]?\\d+))?$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(recommendedTreatments);
        if (!matcher.matches()) {
            // 说明有误
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_ERROR);
            return Boolean.FALSE;
        }
        String[] list = recommendedTreatments.split("~");
        if (list.length == 2) {
            if (ObjectUtil.isEmpty(list[0])) {
                checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_START_IS_NOT_NULL);
                return Boolean.FALSE;
            }
            int recommendedMinTreatments = Integer.parseInt(list[0]);
            int recommendedMaxTreatments = Integer.parseInt(list[1]);
            if (recommendedMinTreatments < BaseCombinationConstant.RECOMMENDED_TREATMENT_DAYS_MIN_SIZE || recommendedMinTreatments > BaseCombinationConstant.RECOMMENDED_TREATMENT_DAYS_MAX_SIZE) {
                checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_IN_SECTION);
                return Boolean.FALSE;
            }
            // 推荐最大疗程数
            if (ObjectUtil.isNotEmpty(recommendedMaxTreatments)) {
                if (recommendedMaxTreatments < BaseCombinationConstant.RECOMMENDED_TREATMENT_DAYS_MIN_SIZE || recommendedMaxTreatments > BaseCombinationConstant.RECOMMENDED_TREATMENT_DAYS_MAX_SIZE) {
                    checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_IN_SECTION);
                    return Boolean.FALSE;
                }
                if (recommendedMaxTreatments < recommendedMinTreatments) {
                    checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_END_BIG_START);
                    return Boolean.FALSE;
                }
            }
        } else if (list.length == 1) {
            if (ObjectUtil.isEmpty(list[0])) {
                checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_START_IS_NOT_NULL);
                return Boolean.FALSE;
            }
            int recommendedMinTreatments = Integer.parseInt(list[0]);
            if (recommendedMinTreatments < BaseCombinationConstant.RECOMMENDED_TREATMENT_DAYS_MIN_SIZE || recommendedMinTreatments > BaseCombinationConstant.RECOMMENDED_TREATMENT_DAYS_MAX_SIZE) {
                checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_IN_SECTION);
                return Boolean.FALSE;
            }
        } else {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_RECOMMENDED_TREATMENT_ERROR);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    private Integer extractNumberFromString(String singleTreatmentDays) {
        if (singleTreatmentDays == null || singleTreatmentDays.isEmpty()) {
            return null;
        }
        // 使用正则表达式提取数字
        Pattern pattern = Pattern.compile("-?\\d+");
        Matcher matcher = pattern.matcher(singleTreatmentDays);
        if (matcher.find()) {
            // 返回匹配到的数字，并转换为整数
            return Integer.parseInt(matcher.group());
        }
        // 如果未找到数字，返回null
        return null;
    }

    /**
     * 判断互联网医院名称是否符合规则
     */
    private Boolean judgeAgencyName(CheckCombinationImportVO checkCombinationImportVO, String agencyName) {
        if (StrUtil.isEmpty(agencyName)) {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_AGENCY_NAME_IS_NOT_NULL);
            return Boolean.FALSE;
        }
        AgencyEnum agencyEnum = AgencyEnum.getByContent(agencyName);
        if (ObjectUtil.isEmpty(agencyEnum)) {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_AGENCY_NAME_ERROR);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    /**
     * 判断推荐方是否是不使用状态
     */
    private Boolean judgeCombinationStatus(CheckCombinationImportVO checkCombinationImportVO, CombinationPrescriptionDetailVO combinationPrescriptionDetailVO) {
        if (checkBtn && ObjectUtil.notEqual(PrescriptionUseStateEnum.NOT_USED.getCode(), combinationPrescriptionDetailVO.getUseState())) {
            checkCombinationImportVO.setCheckResult(BaseCombinationConstant.CHECK_TYPE_FAIL_USE_STATE_IS_NOT_USED);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public List<PrescriptionRecommendedVO> combinationRecommendedList(PrescriptionRecommendedReq prescriptionRecommendedReq) {
        return recommendFeignPlus.combinationRecommendedList(prescriptionRecommendedReq);
    }

    @Override
    public PageResult<CheckCombinationImportVO> getCheckCombinationImportDataPageList(String taskId, Integer pageNo, Integer pageSize, Boolean importFlag) {
        // 读取对应的缓存数据，进行分页处理
        if (StrUtil.isEmpty(taskId)) {
            log.warn("taskId入参为空");
            return new PageResult<>();
        }
        String redisKey = RedisKeyGenerator.getCombinationImportKey(taskId);
        String jsonStr = redisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isEmpty(jsonStr)) {
            log.warn("Redis 没有找到对应的值，taskId:{}", taskId);
            return new PageResult<>();
        } else {
            List<CheckCombinationImportVO> list = JSONUtil.toList(jsonStr, CheckCombinationImportVO.class);
            List<String> nameList = list.stream().map(CheckCombinationImportVO::getCombinationPrescriptionName).distinct().collect(Collectors.toList());
            Map<String, CombinationPrescriptionDetailVO> detailNameMap = recommendFeignPlus.getCombinationDetailByName(nameList);
            for (CheckCombinationImportVO checkCombinationImportVO : list) {
                List<CombinationSkuInfoDTO> allSkuInfo = getAllSkuInfo(checkCombinationImportVO);
                checkCombinationImportVO.setCombinationSkuInfoDTOList(allSkuInfo);
                // 判断一下导入结果(看名称有没有就可以了)
                if (importFlag) {
                    CombinationPrescriptionDetailVO combinationPrescriptionDetailVO = detailNameMap.get(checkCombinationImportVO.getCombinationPrescriptionName());
                    if (ObjectUtil.isNotEmpty(combinationPrescriptionDetailVO) && ObjectUtil.equals(BaseCombinationConstant.CHECK_TYPE_SUCCESS, checkCombinationImportVO.getCheckType())) {
                        // 导入成功
                        checkCombinationImportVO.setImportResultType(BaseCombinationConstant.IMPORT_TYPE_SUCCESS);
                        checkCombinationImportVO.setImportResult(BaseCombinationConstant.IMPORT_SUCCESS_STR);
                    } else if (ObjectUtil.isEmpty(combinationPrescriptionDetailVO)
                            && ObjectUtil.equals(BaseCombinationConstant.CHECK_TYPE_SUCCESS, checkCombinationImportVO.getCheckType())) {
                        // 为空，但是校验通过。说明进行导入了，即导入失败
                        checkCombinationImportVO.setImportResultType(BaseCombinationConstant.IMPORT_TYPE_FAIL);
                        checkCombinationImportVO.setImportResult(BaseCombinationConstant.IMPORT_FAIL_STR);
                    } else {
                        checkCombinationImportVO.setImportResultType(BaseCombinationConstant.IMPORT_TYPE_DEFAULT);
                        checkCombinationImportVO.setImportResult(BaseCombinationConstant.IMPORT_DEFAULT_STR);
                    }
                }
                resetSkuDataShow(checkCombinationImportVO);
            }
            // 转换分页
            int start = (pageNo - 1) * pageSize; // 计算开始索引
            int end = Math.min(start + pageSize, list.size()); // 计算结束索引
            List<CheckCombinationImportVO> paginatedList = list.subList(start, end);
            return new PageResult<>(paginatedList, list.size(), pageSize, pageNo);
        }
    }

    private void resetSkuDataShow(CheckCombinationImportVO vo) {
        vo.setSkuCode1(null);
        vo.setSkuName1(null);
        vo.setSkuCount1(null);
        vo.setSkuCode2(null);
        vo.setSkuName2(null);
        vo.setSkuCount2(null);
        vo.setSkuCode3(null);
        vo.setSkuName3(null);
        vo.setSkuCount3(null);
        vo.setSkuCode4(null);
        vo.setSkuName4(null);
        vo.setSkuCount4(null);
        vo.setSkuCode5(null);
        vo.setSkuName5(null);
        vo.setSkuCount5(null);
        vo.setSkuCode6(null);
        vo.setSkuName6(null);
        vo.setSkuCount6(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchOperationPrescriptionResponse importCombinationPrescriptionExcel(String taskId) throws BusinessException {
        // 读取对应的缓存数据，进行分页处理
        if (StrUtil.isEmpty(taskId)) {
            log.warn("taskId入参为空");
            throw new BusinessException(BaseExceptionCodes.FAILED, "taskId入参为空");
        }
        String redisKey = RedisKeyGenerator.getCombinationImportKey(taskId);
        String jsonStr = redisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isEmpty(jsonStr)) {
            log.warn("Redis 没有找到对应的值，taskId:{}", taskId);
            throw new BusinessException(BaseExceptionCodes.FAILED, "Redis 没有找到对应的值");
        } else {
            // 组装成新的
            List<ImportCombinationVO> resultList = new ArrayList<>();
            List<CheckCombinationImportVO> list = JSONUtil.toList(jsonStr, CheckCombinationImportVO.class);
            if (CollectionUtil.isEmpty(list)) {
                log.warn("Redis 查询出来的数据有误（无法解析成对应数据），taskId:{}", taskId);
                throw new BusinessException(BaseExceptionCodes.FAILED, "Redis 查询出来的数据有误");
            }
            List<String> codeList = list.stream().flatMap(item -> item.getAllSkuCode().stream()).distinct().collect(Collectors.toList());
            Map<String, CheckPrescriptionOrSkuInfoVO> map = recommendFeignPlus.getMapToPrescriptionOrSkuInfoVO(codeList);
            if (ObjectUtil.isEmpty(map)) {
                log.warn("查询出来的skuCode解析出的药品信息为空，taskId:{}, codeList:{}", taskId, codeList);
                throw new BusinessException(BaseExceptionCodes.FAILED, "查询出来的skuCode有误，导致解析出的药品信息为空");
            }
            for (CheckCombinationImportVO checkCombinationImportVO : list) {
                // 正常校验通过才能插入
                if (ObjectUtil.equals(BaseCombinationConstant.CHECK_TYPE_SUCCESS, checkCombinationImportVO.getCheckType())) {
                    List<CombinationSkuInfoDTO> allSkuInfo = getAllSkuInfo(checkCombinationImportVO);
                    List<CombinationMedicationVO> voList = new ArrayList<>();
                    for (CombinationSkuInfoDTO combinationSkuInfoDTO : allSkuInfo) {
                        if (StrUtil.isEmpty(combinationSkuInfoDTO.getSkuCode()) || ObjectUtil.isEmpty(combinationSkuInfoDTO.getSkuCount())) {
                            continue;
                        }
                        CombinationMedicationVO vo = new CombinationMedicationVO();
                        CheckPrescriptionOrSkuInfoVO checkPrescriptionOrSkuInfoVO = map.get(combinationSkuInfoDTO.getSkuCode());
                        if (ObjectUtil.isNotEmpty(checkPrescriptionOrSkuInfoVO)) {
                            Integer skuType = checkPrescriptionOrSkuInfoVO.getSkuType();
                            vo.setMedicationType(skuType);
                            vo.setMedicationCode(combinationSkuInfoDTO.getSkuCode());
                            vo.setMedicationName(combinationSkuInfoDTO.getSkuName());
                            vo.setMedicationNum(combinationSkuInfoDTO.getSkuCount());
                            // 用法用量
                            if (ObjectUtil.equals(skuType, ProductTypeEnum.AGREEMENT_COMBINATION.getCode())) {
                                // 协定方
                                PrescriptionVO prescriptionVO = checkPrescriptionOrSkuInfoVO.getPrescriptionVO();
                                if (ObjectUtil.isNotEmpty(prescriptionVO)) {
                                    vo.setUsageDosage(prescriptionVO.getUsageDosage());
                                }
                            } else if (ObjectUtil.equals(skuType, ProductTypeEnum.MEDICINE.getCode()) || ObjectUtil.equals(skuType, ProductTypeEnum.CHINESE_PATENT.getCode())) {
                                // 中西药
                                MedicineDetailInfoDTO skuInfoVO = checkPrescriptionOrSkuInfoVO.getSkuInfoVO();
                                if (ObjectUtil.isNotEmpty(skuInfoVO)) {
                                    vo.setMedicineUsageDetail(BeanUtil.copyProperties(skuInfoVO.getUsageDetailVO(), UsageDetailDTO.class));
                                    vo.setUsageInfo(skuInfoVO.getUsageInfo());
                                }
                            }
                        }
                        voList.add(vo);
                    }
                    ImportCombinationVO importCombinationVO = new ImportCombinationVO();
                    importCombinationVO.setId(checkCombinationImportVO.getId());
                    importCombinationVO.setSort(checkCombinationImportVO.getSort());
                    importCombinationVO.setWesternDiagnosisList(checkCombinationImportVO.getWesternDiagnosisList());
                    importCombinationVO.setChineseDiagnosisList(checkCombinationImportVO.getChineseDiagnosisList());
                    importCombinationVO.setCombinationPrescriptionName(checkCombinationImportVO.getCombinationPrescriptionName());
                    importCombinationVO.setSingleTreatmentDays(String.valueOf(extractNumberFromString(checkCombinationImportVO.getSingleTreatmentDays())));
                    importCombinationVO.setRecommendedTreatments(checkCombinationImportVO.getRecommendedTreatments());
                    importCombinationVO.setAgencyName(checkCombinationImportVO.getAgencyName());
                    importCombinationVO.setCombinationMedicationVOList(voList);
                    importCombinationVO.setOperationId(checkCombinationImportVO.getOperationId());
                    importCombinationVO.setOperatorUcName(UserUtils.getUser().getUsername());
                    importCombinationVO.setProjectIds(checkCombinationImportVO.getProjectIds());
                    importCombinationVO.setUcDoctorIds(checkCombinationImportVO.getUcDoctorIds());
                    importCombinationVO.setRelationCombinationSnList(checkCombinationImportVO.getRelationCombinationSnList());
                    resultList.add(importCombinationVO);
                }
            }
            return recommendFeignPlus.importCombinationPrescriptionExcel(resultList);
        }
    }

    public List<CombinationSkuInfoDTO> getAllSkuInfo(CheckCombinationImportVO checkCombinationImportVO) {
        List<CombinationSkuInfoDTO> list = new ArrayList<>();
        list.add(new CombinationSkuInfoDTO(checkCombinationImportVO.getSkuCode1(), checkCombinationImportVO.getSkuName1(), checkCombinationImportVO.getSkuCount1()));
        list.add(new CombinationSkuInfoDTO(checkCombinationImportVO.getSkuCode2(), checkCombinationImportVO.getSkuName2(), checkCombinationImportVO.getSkuCount2()));
        list.add(new CombinationSkuInfoDTO(checkCombinationImportVO.getSkuCode3(), checkCombinationImportVO.getSkuName3(), checkCombinationImportVO.getSkuCount3()));
        list.add(new CombinationSkuInfoDTO(checkCombinationImportVO.getSkuCode4(), checkCombinationImportVO.getSkuName4(), checkCombinationImportVO.getSkuCount4()));
        list.add(new CombinationSkuInfoDTO(checkCombinationImportVO.getSkuCode5(), checkCombinationImportVO.getSkuName5(), checkCombinationImportVO.getSkuCount5()));
        list.add(new CombinationSkuInfoDTO(checkCombinationImportVO.getSkuCode6(), checkCombinationImportVO.getSkuName6(), checkCombinationImportVO.getSkuCount6()));
        return list;
    }

    /**
     * 1、修改状态
     * 有效状态定义：系统在每天凌晨批量跑数据，若达到条件，则变更推荐方状态；
     * 推荐方中所有药品、健康用品、协定方在上架/使用/有库存的情况下，推荐方由系统变更为有效状态，且原来是系统自动变更为不使用状态时，则系统自动变更为使用状态；
     * 推荐方中所有的药品、健康用品、协定方在下架/不使用/无库存的情况下，推荐方由系统变更为无效状态且变更为不使用状态；
     *
     * 2、保存异常数据
     * 系统在每天凌晨批量跑数据，若达到以下条件，则记录到推荐方状态异常的列表中；
     * 推荐方中其中有一个药品、健康用品、协定方在下架/不使用/无库存
     */
    @Override
    public void combinationDealData() {
        // 查询出所有的数据
        List<CombinationPrescriptionInfoVO> list = new ArrayList<>();
        // 每批获取的数据量（根据实际情况调整）
        int batchSize = 1000;
        int currentPage = 1;
        while (true) {
            QueryCombinationPrescriptionRequest request = new QueryCombinationPrescriptionRequest();
            // 设置分页参数
            request.setPageSize(batchSize);
            request.setPageNo(currentPage);
            // 执行分页查询
            PageResult<CombinationPrescriptionInfoVO> pageResult = recommendFeignPlus.queryCombinationPage(request);
            // 检查返回结果有效性
            if (pageResult == null || CollectionUtils.isEmpty(pageResult.getList())) {
                break;
            }
            // 将当前页数据加入总集合
            list.addAll(pageResult.getList());
            // 判断是否已经到达最后一页
            if (pageResult.getList().size() < batchSize) {
                break;
            }
            // 页码递增
            currentPage++;
        }
        List<String> codes = list.stream()
                .flatMap(combinationPrescriptionInfoVO -> combinationPrescriptionInfoVO.getCombinationMedicationList().stream())
                .map(CombinationMedicationVO::getMedicationCode)
                .collect(Collectors.toList());
        Map<String, CheckPrescriptionOrSkuInfoVO> map = recommendFeignPlus.getMapToPrescriptionOrSkuInfoVO(codes);

        // 用于保存异常状态的推荐方列表
        List<CombinationPrescriptionInfoVO> abnormalStatusList = new ArrayList<>();
        // 需要修改状态的推荐方列表
        List<CombinationPrescriptionInfoVO> modifyStateList = new ArrayList<>();

        for (CombinationPrescriptionInfoVO combinationPrescriptionInfoVO : list) {
            boolean allValid = Boolean.TRUE;    // 标记是否所有产品都有效（默认都是有效，如果有一个是下架/不使用/无库存，为FALSE）
            boolean allInvalid = Boolean.TRUE;  // 标记是否所有产品都无效（默认都是无效，如果有一个是上架/使用/有库存，为FALSE）

            // 遍历组合方中的每一个药品/健康用品/协定方，检查它们的状态
            for (CombinationMedicationVO medication : combinationPrescriptionInfoVO.getCombinationMedicationList()) {
                CheckPrescriptionOrSkuInfoVO checkPrescriptionOrSkuInfoVO = map.get(medication.getMedicationCode());
                if (ObjectUtil.isEmpty(checkPrescriptionOrSkuInfoVO)) {
                    // 数据查不到
                    log.warn("药品数据查询不到, skuCode:{}", medication.getMedicationCode());
                    allValid = Boolean.FALSE;
                    continue;
                }
                if (ObjectUtil.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), checkPrescriptionOrSkuInfoVO.getSkuType())) {
                    // 协定方
                    PrescriptionVO prescriptionVO = checkPrescriptionOrSkuInfoVO.getPrescriptionVO();
                    if (ObjectUtil.isEmpty(prescriptionVO)) {
                        log.warn("协定方数据查询不到, skuCode:{}", medication.getMedicationCode());
                        allValid = Boolean.FALSE;
                        continue;
                    }
                    if (allInvalid && ObjectUtil.equals(PrescriptionUseStateEnum.USED.getCode(), prescriptionVO.getUseState())
                            && ObjectUtil.equals(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue(), prescriptionVO.getEfficientStatus())) {
                        // 使用
                        allInvalid = Boolean.FALSE;
                    }
                    if (allValid && ObjectUtil.equals(PrescriptionUseStateEnum.NOT_USED.getCode(), prescriptionVO.getUseState())) {
                        // 不使用
                        allValid = Boolean.FALSE;
                    }
                }
                if (ObjectUtil.equals(ProductTypeEnum.MEDICINE.getCode(), checkPrescriptionOrSkuInfoVO.getSkuType())
                        || ObjectUtil.equals(ProductTypeEnum.CHINESE_PATENT.getCode(), checkPrescriptionOrSkuInfoVO.getSkuType())
                        || ObjectUtil.equals(ProductTypeEnum.HEALTH.getCode(), checkPrescriptionOrSkuInfoVO.getSkuType())) {
                    MedicineDetailInfoDTO skuInfoVO = checkPrescriptionOrSkuInfoVO.getSkuInfoVO();
                    if (ObjectUtil.isEmpty(skuInfoVO)) {
                        log.warn("SKU数据查询不到, skuCode:{}", medication.getMedicationCode());
                        allValid = Boolean.FALSE;
                        continue;
                    }
                    if (allInvalid && ObjectUtil.equals(SkuStatusEnum.SKU_UP.getCode(), skuInfoVO.getSkuStatus())
                            && CollectionUtil.isNotEmpty(skuInfoVO.getSkuCanStockDTOList())
                            && skuInfoVO.getSkuCanStockDTOList().stream().anyMatch(s -> s.getAvailableQuantity() > medication.getMedicationNum())) {
                        // 上架 + 有库存 + 库存够
                        allInvalid = Boolean.FALSE;
                    }
                    if (allValid && ObjectUtil.notEqual(SkuStatusEnum.SKU_UP.getCode(), skuInfoVO.getSkuStatus())
                            || CollectionUtil.isEmpty(skuInfoVO.getSkuCanStockDTOList())
                            || (CollectionUtil.isNotEmpty(skuInfoVO.getSkuCanStockDTOList()) && skuInfoVO.getSkuCanStockDTOList().stream().allMatch(s -> s.getAvailableQuantity() < medication.getMedicationNum()))) {
                        // 下架 || 无库存 || 库存不足
                        allValid = Boolean.FALSE;
                    }
                }
            }

            if (allInvalid) {
                // 如果所有产品无效，更新推荐方的状态为无效和未使用（自动）
                combinationPrescriptionInfoVO.setEfficientStatus(PrescriptionEfficientStatusEnum.INVALID.getValue());  // 无效
                combinationPrescriptionInfoVO.setUseState(PrescriptionUseStateEnum.NOT_USED_AUTOMATIC.getCode());  // 未使用（自动）
                modifyStateList.add(combinationPrescriptionInfoVO);
            } else if (allValid) {
                // 如果所有产品有效，更新推荐方的状态为有效，并且如果之前是自动不使用，改为自动使用
                combinationPrescriptionInfoVO.setEfficientStatus(PrescriptionEfficientStatusEnum.EFFECTIVE.getValue());  // 有效
                if (ObjectUtil.equals(combinationPrescriptionInfoVO.getUseState(), PrescriptionUseStateEnum.NOT_USED_AUTOMATIC.getCode())) {  // 如果原本是自动不使用
                    combinationPrescriptionInfoVO.setUseState(PrescriptionUseStateEnum.USED_AUTOMATIC.getCode());  // 改为自动使用
                }
                modifyStateList.add(combinationPrescriptionInfoVO);
            }

            if (!allValid) {
                // 如果存在无效产品，将该推荐方加入异常状态列表
                abnormalStatusList.add(combinationPrescriptionInfoVO);
            }
        }
        // 如果有任何异常状态的推荐方，保存它们
        dealAbnormalStatusList(abnormalStatusList);
        dealModifyStateList(modifyStateList);
    }

    private void dealModifyStateList(List<CombinationPrescriptionInfoVO> modifyStateList) {
        if (!modifyStateList.isEmpty()) {
            // 修改 useState / efficiencyStatus
            recommendFeignClient.updateUseStateAndEfficiencyStatus(modifyStateList);
        }
    }

    private void dealAbnormalStatusList(List<CombinationPrescriptionInfoVO> abnormalStatusList) {
        if (!abnormalStatusList.isEmpty()) {
            // 存到Redis里面去（按照日期）
            String currentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            String redisKey = RedisKeyGenerator.getCombinationAbnormalStatusKey(currentDate);
            // 无论Key是否存在都进行覆盖，并重新设置数据过期时间为1天
            redisTemplate.opsForValue().set(redisKey, JSONUtil.toJsonStr(abnormalStatusList), 1, TimeUnit.DAYS);
            log.info("异常状态列表已更新至Redis，Key: {}", redisKey);
        }
    }

    @Override
    public PageResult<CombinationPrescriptionInfoVO> queryAbnormalCombinationPage(Integer pageNo, Integer pageSize) {
        String currentDate = LocalDate.now().toString();
        String redisKey = RedisKeyGenerator.getCombinationAbnormalStatusKey(currentDate);
        String jsonStr = redisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isEmpty(jsonStr)) {
            log.warn("Redis 没有找到对应的值，currentDate:{}", currentDate);
            return new PageResult<>();
        } else {
            List<CombinationPrescriptionInfoVO> list = JSONUtil.toList(jsonStr, CombinationPrescriptionInfoVO.class);
            Page<CombinationPrescriptionInfoVO> page = PageUtil.newPage(list, PageVO.newBuilder().pageNo(pageNo).pageSize(pageSize).build());
            List<CombinationPrescriptionInfoVO> records = page.getRecords();
            return new PageResult<>(records, (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
        }
    }

    @Override
    public void exportAbnormalCombinationAlert(HttpServletRequest request, HttpServletResponse response) throws BusinessException {
        String currentDate = LocalDate.now().toString();
        String redisKey = RedisKeyGenerator.getCombinationAbnormalStatusKey(currentDate);
        String jsonStr = redisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isEmpty(jsonStr)) {
            log.warn("缓存中没有找到对应的值，currentDate:{}", currentDate);
            throw new BusinessException(BaseExceptionCodes.FAILED, "异常数据为空，不进行导出");
        } else {
            List<CombinationPrescriptionInfoVO> list = JSONUtil.toList(jsonStr, CombinationPrescriptionInfoVO.class);
            Page<CombinationPrescriptionInfoVO> page = PageUtil.newPage(list, PageVO.newBuilder().pageNo(1).pageSize(-1).build());
            List<CombinationPrescriptionInfoVO> records = page.getRecords();
            if (CollectionUtil.isEmpty(records)) {
                log.warn("从缓存读取的异常数据为空，list:{}", list);
                throw new BusinessException(BaseExceptionCodes.FAILED, "异常数据为空，不进行导出");
            }
            List<List<String>> headerRow1 = getHeaderRow1(records);
            List<List<String>> content = getContent(records);
            try {
                //获取浏览器
                String agent = request.getHeader("User-Agent");
                log.info("浏览器->{}", agent);
                response.setContentType("application/octet-stream");
                response.setCharacterEncoding("utf-8");
                //可以防止中文乱码
                String fileName = URLEncoder.encode("推荐方异常导出明细", "UTF-8");
                response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
                EasyExcel.write(response.getOutputStream())
                        .head(headerRow1)
                        .sheet("推荐方异常导出明细")
                        .doWrite(content);
            } catch (Exception e) {
                log.error("推荐方异常导出明细数据excel导出异常", e);
            }
        }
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
            } else {
                row.add(String.valueOf(combinationPrescriptionInfoVO.getRecommendedMinTreatments()));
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

    @Override
    public void sendQiWeiAbnormalCombinationAlert() {
        String date = LocalDate.now().toString();
        String currentDate = LocalDate.now().toString();
        String redisKey = RedisKeyGenerator.getCombinationAbnormalStatusKey(currentDate);
        String jsonStr = redisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isEmpty(jsonStr)) {
            log.warn("缓存中没有找到对应的值，currentDate:{}", currentDate);
        } else {
            List<CombinationPrescriptionInfoVO> list = JSONUtil.toList(jsonStr, CombinationPrescriptionInfoVO.class);
            Page<CombinationPrescriptionInfoVO> page = PageUtil.newPage(list, PageVO.newBuilder().pageNo(1).pageSize(-1).build());
            List<CombinationPrescriptionInfoVO> records = page.getRecords();
            if (CollectionUtil.isNotEmpty(records)) {
                qiWeiMessageUtil.sendAbnormalCombinationAlert(records.size(), date);
            }
        }
    }

    @Override
    public ResultVO<List<MedicineDetailInfoVO>> getMedicineDetailByName(QuerySkuDetailByNameReq querySkuDetailByNameReq) {
        List<MedicineDetailInfoVO> medicineDetail = productBussinessPlus.getMedicineDetailByName(querySkuDetailByNameReq);
        if (CollUtil.isEmpty(medicineDetail)) {
            return ResultVO.success(medicineDetail);
        }
        medicineDetail = medicineDetail.stream()
                .filter(medicineDetailInfoVO -> {
                    List<SkuCanStockDTO> stockList = medicineDetailInfoVO.getSkuCanStockDTOList();
                    // 库存为空
                    if (CollectionUtils.isEmpty(stockList)) {
                        return false;
                    }
                    // (数量 > 0)，有一条符合即可
                    return stockList.stream().anyMatch(stock -> (stock.getAvailableQuantity() != null
                                    && stock.getAvailableQuantity() > 0)
                    );
                })
                .collect(Collectors.toList());
        List<String> skuCodes = medicineDetail.stream().map(MedicineDetailInfoVO::getSkuCode).collect(Collectors.toList());
        List<EffectiveRateVO> effectiveRateVOS = recommendFeignPlus.queryMedicineEffectiveRate(skuCodes);
        Map<String, List<EffectiveRateVO>> effectiveMap = effectiveRateVOS.stream().collect(Collectors.groupingBy(EffectiveRateVO::getBusinessCode));
        medicineDetail.forEach(m -> {
            List<EffectiveRateVO> effectiveRateVOList = effectiveMap.get(m.getSkuCode());
            if (CollUtil.isNotEmpty(effectiveRateVOList)) {
                m.setEffectiveRateVO(effectiveRateVOList.get(0));
            }
        });
        return ResultVO.success(medicineDetail);
    }

    @Override
    public PageResult<PrescriptionVO> queryPrescription(QueryPrescriptionRequest request) {
        // 前端控制查询个数
        PageResult<PrescriptionVO> prescriptionVOPageResult = prescriptionFeignClient.queryPage(request);
        List<String> prescriptionSns = prescriptionVOPageResult.getList().stream().map(PrescriptionVO::getPrescriptionSn).collect(Collectors.toList());
        List<EffectiveRateVO> effectiveRateVOS = recommendFeignPlus.queryMedicineEffectiveRate(prescriptionSns);
        Map<String, List<EffectiveRateVO>> effectiveMap = effectiveRateVOS.stream().collect(Collectors.groupingBy(EffectiveRateVO::getBusinessCode));
        prescriptionVOPageResult.getList().forEach(p -> {
            List<EffectiveRateVO> effectiveRateVOList = effectiveMap.get(p.getPrescriptionSn());
            if (CollUtil.isNotEmpty(effectiveRateVOList)) {
                p.setEffectiveRateVO(effectiveRateVOList.get(0));
            }
        });
        return prescriptionVOPageResult;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BatchOperationPrescriptionResponse importProjectCombinationPrescriptionExcel(MultipartFile file) throws BusinessException, IOException {
        CheckCombinationImportResponse checkCombinationImportResponse = checkCombinationImportExcel(file, Boolean.FALSE);
        if (ObjectUtil.isNull(checkCombinationImportResponse)) {
            return null;
        }
        String taskId = checkCombinationImportResponse.getTaskId();
        if (checkCombinationImportResponse.getFinalResult()) {
            return importCombinationPrescriptionExcel(taskId);
        }
        return null;
    }
}
