package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.WorkOrderExcellentCase;
import com.drstrong.health.assistant.model.domain.BdInfo;
import com.drstrong.health.assistant.model.dto.*;
import com.drstrong.health.assistant.model.response.ExcellentCaseRemoteVO;
import com.drstrong.health.assistant.model.response.ExcellentCaseVO;
import com.drstrong.health.assistant.model.response.excellentCase.CheckExcellentCaseUploadVO;
import com.drstrong.health.common.model.PageResult;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public interface IWorkOrderExcellentCaseService extends IService<WorkOrderExcellentCase> {

    CheckExcellentCaseUploadVO excellentCaseUploadAndCheck(MultipartFile file);

    CheckExcellentCaseUploadVO excellentCaseSave(MultipartFile file, List<ExcellentCaseUploadDTO> uploadDTOS);

    ExcellentCaseVO excellentCaseDetail(Long excellentCaseId);

    PageResult<ExcellentCaseVO> excellentCaseList(ExcellentCaseListDTO excellentCaseListDTO);

    Long excellentCaseDelete(ExcellentCaseDeleteDTO deleteDTO);

    Long excellentCaseUpdate(ExcellentCaseUpdateDTO updateDTO);

    List<ExcellentCaseVO> transToExcellentCaseVO(List<WorkOrderExcellentCase> excellentCases);

    BdInfo transToBdInfoVO(String bdInfo);

    void excellentCaseExport(ExcellentCaseListDTO excellentCaseListDTO, HttpServletResponse response) throws IOException;

    void excellentCaseTemplateExport(HttpServletResponse response) throws IOException;

    List<ExcellentCaseVO> excellentCaseListByWorkOrderIds(List<Long> workOrderIds);

    PageResult<ExcellentCaseVO> innerExcellentCasePage(ExcellentCaseListDTO excellentCaseListDTO);

    ExcellentCaseRemoteVO getExcellentCaseDetailRemote(Long excellentCaseId);

    void repairExcellentBdInfo(RepairExcellentCaseDTO repairExcellentCaseDTO);
}