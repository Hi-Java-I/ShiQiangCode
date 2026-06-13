package com.naiterui.ehp.bs.cms.modules.prescription.service;


import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.request.prescription.DeleteUnionUseDrugReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.request.prescription.UnionUseDrugReq;
import com.drstrong.health.common.vo.prescription.*;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public interface IPrescriptionService {

    /**
     * 协定方导出
     *
     * @param request
     * @param response
     */
    void protocolPrescriptionExport(QueryPrescriptionRequest request, HttpServletResponse response) throws IOException;

    /**
     * 保存、编辑协定方
     *
     * @param dto
     * @throws BusinessException
     */
    void saveOrUpdateProtocolPrescription(ProtocolPrescriptionDTO dto) throws BusinessException, com.naiterui.ehp.bs.cms.common.exception.BusinessException;

    /**
     * 处方详情
     *
     * @param prescriptionSn
     * @return
     */
    PrescriptionVO queryPrescriptionDetailInfo(String prescriptionSn, Boolean querySnapshotFlag);

    /**
     * 协定方保存联合用药
     *
     * @param req
     */
    UnionDrugOperationResultVO saveOrUpdateUnionUseDrug(UnionUseDrugReq req) throws BusinessException;

    /**
     * 联合用药详情
     *
     * @param unionUseDrugId
     */
    List<PrescriptionUnionDrugVO> unionUseDrugDetail(Long unionUseDrugId);

    /**
     * 批量删除联合用药
     *
     * @param prescriptionSns
     */
    void batchDelUnionUseDrug(List<String> prescriptionSns);

    void updateEffectiveRate(String prescriptionSn,Boolean insertFlag);

    /**
     * 联合用药列表
     * @param prescriptionSn
     * @return
     */
    PrescriptionUnionUseDrugVO unionUseDrugList(String prescriptionSn);

    void deleteUnionUseDrug(DeleteUnionUseDrugReq req);

    void protocolPrescriptionUnionUseDrugExport(QueryPrescriptionRequest request, HttpServletResponse response);
}
