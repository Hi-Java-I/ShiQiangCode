package com.naiterui.ehp.bs.recommend.service.combination;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.combination.*;
import com.drstrong.health.common.request.prescription.PrescriptionOperationLogRequest;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.vo.combination.*;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionEntity;
import com.naiterui.ehp.bs.recommend.dto.CombinationPrescriptionInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.RepairCombinationDataDTO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2024/12/31 11:04
 * @ClassName: ICombinationPrescriptionService
 * @Description : 组合方主表Service
 */
public interface ICombinationPrescriptionService extends IService<CombinationPrescriptionEntity> {

    /**
     * 保存or修改组合方
     *
     * @param request
     */
    void saveOrUpdateCombinationPrescription(SaveOrUpdateCombinationRequest request);

    /**
     * 分页查询组合方
     *
     * @param request
     * @return
     */
    PageResult<CombinationPrescriptionInfoVO> queryCombinationPage(QueryCombinationPrescriptionRequest request);

    /**
     * 单次/批量删除组合方
     */
    BatchOperationPrescriptionResponse deleteCombinationPrescription(DelCombinationRequest request);

    /**
     * 组合方详情
     */
    CombinationPrescriptionDetailVO selectCombinationPrescriptionDetail(Long combinationId);

    /**
     * 分页查询组合方操作日志
     */
    PageResult<PrescriptionOperationLogVO> queryCombinationOperationLogList(PrescriptionOperationLogRequest request);

    /**
     * 组合方操作日志记录
     */
    void addCombinationOperationLog(Integer operateType, String businessId, String createdBy);

    /**
     * 组合方操作日志详情
     */
    CombinationPrescriptionDetailVO queryCombinationOperationLogDetail(Long operationId);

    /**
     * 查询推荐方和关联药品
     *
     * @param recomTemplateSnList
     * @return
     */
    List<CombinationPrescriptionInfoDTO> queryCombinationAndDetail(List<String> recomTemplateSnList);

    /**
     * 计算组合方药品总价
     */
    BigDecimal calculateCombinationPrescriptionTotalPrice(CalculateCombinationTotalPriceRequest request);

    /**
     * 校验组合方下药品情况
     */
    CheckCombinationMedicationInfoVO checkCombinationMedication(List<CombinationMedicationVO> combinationMedicationList);

    /**
     * 修改组合方使用状态
     */
    BatchOperationPrescriptionResponse updateCombinationUseStateByIds(UpdateUseStateCombinationRequest request);

    /**
     * 【医生端】开方推荐药品列表V2
     * @see ICombinationPrescriptionV2Service
     */
    @Deprecated
    List<PrescriptionRecommendedVO> recommendedListV2(PrescriptionRecommendedReq prescriptionRecommendedReq);

    /**
     * 【医生端】导入推荐处方列表V2
     */
    @Deprecated
    IPage<PrescriptionRecommendedVO> recommendedPageV2(PrescriptionRecommendedReq prescriptionRecommendedReq);

    /**
     * 查询所有的组合方详情Map
     */
    Map<Long, CombinationPrescriptionDetailVO> getAllCombinationPrescription();

    Map<String, CombinationPrescriptionDetailVO> getCombinationDetailByName(List<String> nameList);

    /**
     * 查询所有的诊断（包括中西）
     */
    Map<String, List<DiagnosisVO>> getAllDiagnosisByStr(List<String> keyList);

    /**
     * 查询code对应的sku信息或者协定方信息
     */
    Map<String, CheckPrescriptionOrSkuInfoVO> getMapToPrescriptionOrSkuInfoVO(List<String> codeList);

    /**
     * 查询code对应的sku信息或者协定方信息（效率快，参数少）
     */
    Map<String, CheckPrescriptionOrSkuInfoVO> getPrescriptionInfoOrSkuInfoMap(List<String> codeList);

    /**
     * 【CMS】排序预览
     */
    @Deprecated
    List<PrescriptionRecommendedVO> recommendedListToCMS(PrescriptionRecommendedReq prescriptionRecommendedReq);

    /**
     * 组合方详情
     *
     * @param combinationId
     * @return
     */
    CombinationPrescriptionDetailVO recommendedDetail(Long combinationId);

    /**
     * 推荐方详情【医生端】
     */
    @Deprecated
    CombinationRecommendDetailVO recommendedPrescriptionDetailV2(Integer businessType, String combinationSn, Boolean checkCombinationFlag, Long ucDoctorId);

    /**
     * 通过组合方编码查询组合方详情
     */
    CombinationPrescriptionDetailVO queryCombinationPrescriptionDetail(String combinationSn);

    /**
     * 根据组合方编码查询对应的组合方ID
     */
    List<Long> selectIdsByCombinationSnList(List<String> combinationSnList);

    /**
     * 批量导入
     */
    BatchOperationPrescriptionResponse importCombinationPrescriptionExcel(List<ImportCombinationVO> list);

    /**
     * 销售端组合方列表
     *
     * @param request
     * @return
     */
    PageResult<CombinationPrescriptionInfoVO> saleCombinationList(CombinationPrescriptionListReq request);

    PrescriptionRecommendedDetailVO recommendedPrescriptionDetailV3(String prescriptionSn);

    /**
     * 修改推荐方使用状态+生效/失效
     */
    void updateUseStateAndEfficiencyStatus(List<CombinationPrescriptionInfoVO> modifyStateList);

    void insertCombinationFromProtocolPrescriptionList(List<String> prescriptionSnList, Long operatorUcId, String operatorName);

    /**
     * 数据处理接口（填充协定方）
     */
    BatchOperationPrescriptionResponse repairCombinationPrescription(RepairCombinationDataDTO repairCombinationDataDTO);

    /**
     * 数据处理接口（维护推荐处方 -> 推荐方）
     */
    BatchOperationPrescriptionResponse repairCombinationPrescriptionRecommend(RepairCombinationDataDTO repairCombinationDataDTO);

    /**
     * 数据处理接口（健康用品、套餐）
     */
    BatchOperationPrescriptionResponse repairCombinationPrescriptionPackageOrHealth(RepairCombinationDataDTO repairCombinationDataDTO);

    /**
     * 查询推荐方（空中药房）
     */
    @Deprecated
    IPage<PrescriptionRecommendedVO> queryCombinationPageForAirPharmacy(PrescriptionRecommendedReq prescriptionRecommendedReq);

    /**
     * 搜索推荐方（空中药房）提供给外部
     *
     * @param prescriptionRecommendedReq
     * @return
     */
    @Deprecated
    IPage<PrescriptionRecommendedVO> searchCombinationPrescriptionPageByAirPharmacy(PrescriptionRecommendedReq prescriptionRecommendedReq);

    /**
     * 空中药房—判断当前搜索类型
     *
     * @param searchKey
     * @return
     */
    Integer getSearchTypeByKeyAndAirPharmacy(String searchKey);

    /**
     * 根据SN查询药品详情
     *
     * @param combinationSnList
     * @return
     */
    Map<String, List<CombinationMedicationVO>> getCombinationMedicationMap(List<String> combinationSnList);

    /**
     * 检验推荐方状态（推荐方上架且药品有库存+上架）
     *
     * @param combinationIdList
     * @return
     */
    Boolean checkCombinationStatus(List<Long> combinationIdList);
}
