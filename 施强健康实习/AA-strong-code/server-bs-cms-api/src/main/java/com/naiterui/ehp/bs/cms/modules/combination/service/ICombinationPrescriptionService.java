package com.naiterui.ehp.bs.cms.modules.combination.service;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.combination.*;
import com.drstrong.health.common.request.prescription.PrescriptionOperationLogRequest;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.vo.combination.CheckCombinationMedicationInfoVO;
import com.drstrong.health.common.vo.combination.CombinationMedicationVO;
import com.drstrong.health.common.vo.combination.CombinationPrescriptionInfoVO;
import com.drstrong.health.common.vo.prescription.CombinationPrescriptionDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionOperationLogVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.request.product.QuerySkuDetailByNameReq;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.combination.vo.CheckCombinationImportResponse;
import com.naiterui.ehp.bs.cms.modules.combination.vo.CheckCombinationImportVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/31 13:58
 * @ClassName: ICombinationPrescriptionService
 * @Description : 组合方Service
 */
public interface ICombinationPrescriptionService {

    /**
     * 保存、修改组合方
     */
    void saveOrUpdateCombinationPrescription(SaveOrUpdateCombinationRequest request);

    /**
     * 组合方分页查询
     */
    PageResult<CombinationPrescriptionInfoVO> queryCombinationPage(QueryCombinationPrescriptionRequest request);

    /**
     * 批量/单次删除组合方
     */
    BatchOperationPrescriptionResponse deleteCombinationPrescription(DelCombinationRequest request);

    /**
     * 组合方详情
     */
    CombinationPrescriptionDetailVO queryCombinationPrescriptionDetail(Long combinationId);

    /**
     * 组合方操作日志分页查询
     */
    PageResult<PrescriptionOperationLogVO> queryCombinationOperationLogList(PrescriptionOperationLogRequest request);

    /**
     * 组合方操作日志详情
     */
    CombinationPrescriptionDetailVO queryCombinationOperationLogDetail(Long operationId);

    /**
     * 计算组合方药品总价
     */
    String calculateCombinationPrescriptionTotalPrice(CalculateCombinationTotalPriceRequest request);

    /**
     * 校验组合方下药品情况
     */
    CheckCombinationMedicationInfoVO checkCombinationMedication(List<CombinationMedicationVO> combinationMedicationList);

    /**
     * 修改组合方使用状态
     */
    BatchOperationPrescriptionResponse updateCombinationUseStateByIds(UpdateUseStateCombinationRequest request);

    /**
     * 校验组合方使用状态（是否可以使用）
     */
    Boolean checkCombinationUseState(UpdateUseStateCombinationRequest request);

    /**
     * 校验组合方导入文件
     */
    CheckCombinationImportResponse checkCombinationImportExcel(MultipartFile file, Boolean checkExcelFlag) throws BusinessException, IOException;

    /**
     * 排序预览
     */
    List<PrescriptionRecommendedVO> combinationRecommendedList(PrescriptionRecommendedReq prescriptionRecommendedReq);

    /**
     * 推荐方库—获取组合方导入分页数据
     */
    PageResult<CheckCombinationImportVO> getCheckCombinationImportDataPageList(String taskId, Integer pageNo, Integer pageSize, Boolean importFlag);

    /**
     * 批量导入
     */
    BatchOperationPrescriptionResponse importCombinationPrescriptionExcel(String taskId) throws BusinessException;

    /**
     * 定时任务数据处理
     */
    void combinationDealData();

    /**
     * 分页查询异常组合方
     */
    PageResult<CombinationPrescriptionInfoVO> queryAbnormalCombinationPage(Integer pageNo, Integer pageSize);

    /**
     * 导出异常组合方
     */
    void exportAbnormalCombinationAlert(HttpServletRequest request, HttpServletResponse response) throws BusinessException;

    /**
     * 发送企业微信信息
     */
    void sendQiWeiAbnormalCombinationAlert();

    ResultVO<List<MedicineDetailInfoVO>> getMedicineDetailByName(QuerySkuDetailByNameReq querySkuDetailByNameReq);

    PageResult<PrescriptionVO> queryPrescription(QueryPrescriptionRequest request);

    BatchOperationPrescriptionResponse importProjectCombinationPrescriptionExcel(MultipartFile file) throws BusinessException, IOException;
}
