package com.naiterui.ehp.bs.cms.modules.recommend.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.prescription.PrescriptionRecomAuditDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryRecommendPrescriptionSortReq;
import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityReleationInfoVO;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecom;
import com.naiterui.ehp.bs.cms.modules.recommend.request.BatchInvalidRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.request.PrescriptionRecomLogicDeleteRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.*;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@DS(DsName.EHP)
public interface IPrescriptionRecomService extends IService<PrescriptionRecom> {

    PageVO<PrescriptionRecomVO> list(PageParamsVO pageParamsVO, PrescriptionRecomQueryVO queryVO);

    PrescriptionRecomChineseDetailVO chineseDetail(Long id) throws BusinessException;

    PrescriptionRecomDetailVO detail(Long id) throws BusinessException;

    List<PrescriptionBusinessRelationResponse> getPrescriptionBusinessRelationResponse(String businessSn);

    void addChinese(PrescriptionRecomAddChineseVO addChineseVO) throws BusinessException;

    PageVO<Diagnosis> searchDiagnosis(PageParamsVO pageParamsVO, SearchVO searchVO);

    PageVO<Diagnosis> searchDiagnosisNew(PageParamsVO pageParamsVO, SearchVO searchVO);

    void add(PrescriptionRecomAddVO addVO) throws BusinessException;

    PageVO<MedicineVO> medicineSearch(PageParamsVO pageParamsVO, SearchVO searchVO, Integer all, Integer agencyId,Integer dosageForm);

    void updateChinese(PrescriptionRecomEditChineseVO editChineseVO) throws BusinessException;

    void initPrescriptionSn();

    void update(PrescriptionRecomEditVO editVO) throws BusinessException;

    Boolean updateStatus(PrescriptionRecomUpdateStatusVO updateStatusVO) throws BusinessException;

    void medicineReplace(PrescriptionRecomWesternMedicineReplaceVO replaceVO) throws BusinessException;

    void del(Long id) throws BusinessException;

    void logicDelete(PrescriptionRecomLogicDeleteRequest logicDeleteRequest);

    void logicDeleteBatch(PrescriptionRecomLogicDeleteRequest logicDeleteRequest);

    List<String> enumList(Integer code);

    void exportList(PageParamsVO pageParamsVO, PrescriptionRecomQueryVO queryVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;

    void pollingPrescriptionRecom();

    void association(Long prescriptionRecomId, String associationId) throws BusinessException;

    BatchOperaPrescriptionRecomVO batchUpdateInvalid(BatchInvalidRequest request);

    void audit(PrescriptionRecomAuditDTO dto);

    void auditDataExport(PageParamsVO pageParamsVO, PrescriptionRecomQueryVO queryVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;

    BatchOperaPrescriptionRecomVO auditResultImport(MultipartFile file) throws BusinessException;

    void checkSelfRecommendDoctor(List<Long> doctorUcIds) throws BusinessException;

    List<ActivityReleationInfoVO> getActivityReleationInfo(String key, Integer agencyId);

    Integer getRecommendedPrescriptionSort(QueryRecommendPrescriptionSortReq queryRecommendPrescriptionSortReq) throws BusinessException;
}
