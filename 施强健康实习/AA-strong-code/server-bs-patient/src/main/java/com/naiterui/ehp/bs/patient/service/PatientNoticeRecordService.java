package com.naiterui.ehp.bs.patient.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.PatientNoticeRecordCommonRequest;
import com.drstrong.health.common.request.PatientNoticeRecordListRequest;
import com.drstrong.health.common.response.PatientNoticeRecordResponse;
import com.naiterui.ehp.bs.patient.domain.PatientNoticeRecord;

import java.util.List;

/**
 * 患者通知记录Service接口
 */
public interface PatientNoticeRecordService extends IService<PatientNoticeRecord> {

    PageResult<PatientNoticeRecordResponse> listPatientNoticeRecord(PatientNoticeRecordListRequest request);

    List<PatientNoticeRecordResponse> listScrollPatientNoticeRecord(Long ucUserId);

    PatientNoticeRecordResponse detailPatientNoticeRecord(Long patientNoticeRecordId);

    Integer readPatientNoticeRecord(PatientNoticeRecordCommonRequest request);

    Integer readAllPatientNoticeRecord(PatientNoticeRecordCommonRequest request);

    /**
     * 通用查询
     *
     * @param request
     * @return
     */
    List<PatientNoticeRecord> commonListPatientNoticeRecord(PatientNoticeRecordListRequest request);

    /**
     * 通用分页查询
     *
     * @param request
     * @return
     */
    Page<PatientNoticeRecord> commonPagePatientNoticeRecord(PatientNoticeRecordListRequest request);

    /**
     * 转换为响应对象
     *
     * @param result
     * @return
     */
    List<PatientNoticeRecordResponse> transEntityToResponse(List<PatientNoticeRecord> result);

    /**
     * 通用查询数量
     *
     * @param patientNoticeRecordListRequest
     * @return
     */
    Integer commonCountPatientNoticeRecord(PatientNoticeRecordListRequest patientNoticeRecordListRequest);

}