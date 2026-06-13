package com.naiterui.ehp.bs.patient.controller;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import org.slf4j.LoggerFactory;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IPatientCaseFileService;
import com.naiterui.ehp.bs.patient.service.IPatientDoctorService;
import com.naiterui.ehp.bs.patient.vo.casefile.CaseDetailVO;
import com.naiterui.ehp.bs.patient.vo.casefile.CaseListVO;

import io.swagger.annotations.ApiOperation;

/**
 * 提供给医生服务的远程接口控制器
 * <P>File name : DoctorRemoteController.java </P>
 * <P>Author : NTR.Amber </P>
 * <P>Date : 2015年9月13日 </P>
 */
@RequestMapping("remote/doctor")
@Controller
public class DoctorRemoteController {

    private static final Logger LOGGER = LoggerFactory.getLogger(DoctorRemoteController.class);

    @Autowired
    private IPatientCaseFileService patientCaseFileService;

    @Autowired
    private IPatientDoctorService patientDoctorService;

    /**
     * 分页获取患者病历档案
     * PatientCaseController.getCaseFileList()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月13日 </P>
     * @param patientId
     * @param pageParamVO
     * @return
     */
    @RequestMapping("case/list")
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getCaseFileList(Long doctorId, Long patientId, PageParamVO pageParamVO) {
        try {
            // 参数错误，记录日志
            if (patientId == null || doctorId == null) {
                LOGGER.error("case list ERROR ; illegal param : doctorId {}, patientId {}, page {}, num{}", doctorId, patientId,
                             pageParamVO.getPage(), pageParamVO.getNum());
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            // 不存在私人医生关系，不允许查看患者病历档案
            if (!this.patientDoctorService.getPersonalRelation(patientId, doctorId)) {
                LOGGER.error("case list ERROR ; doctor and patient mismatching : doctorId {},patientId {},page {},num{}", doctorId, patientId,
                             pageParamVO.getPage(), pageParamVO.getNum());
                return PublicService.returnValue(ExceptionCodes.ILLEGAL_REQUEST);
            }
            // 分页获取结果集
            PageVO<CaseListVO> caseList = this.patientCaseFileService.getCaseFileList(patientId, pageParamVO.getPage(), pageParamVO.getNum());
            // 记录请求日志，日志级别info
            LOGGER.info("case list SUCCESS ; doctorId {}, patientId {}, page {},num {}", doctorId, patientId, pageParamVO.getPage(),
                        pageParamVO.getNum());
            return PublicService.returnValue(ExceptionCodes.SUCCESS, caseList);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("case list ERROR ; doctorId {}, patientId {}, page {}, num{}", doctorId, patientId, pageParamVO.getPage(),
                         pageParamVO.getNum(), e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 查看患者某病例档案详情。
     * DoctorRemoteController.getCaseFileDetail()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月13日 </P>
     * @param patientId
     * @param caseId
     * @return
     */
    @RequestMapping("case/detail")
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getCaseFileDetail(Long doctorId, Long patientId, String caseId) {
        try {
            // 参数异常
            if (patientId == null || doctorId == null || StringUtils.isBlank(caseId)) {
                LOGGER.error("case detail ERROR ; illegal param : patientId {}, doctorId {}, caseId {}", patientId, doctorId, caseId);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }

            // 不存在私人医生关系，不允许查看患者病历档案
            if (!this.patientDoctorService.getPersonalRelation(patientId, doctorId)) {
                LOGGER.error("case detail ERROR ;  doctor and patient mismatching : doctorId {}, patientId {}", doctorId, patientId);
                throw new BusinessException(ExceptionCodes.ILLEGAL_REQUEST);
            }
            CaseDetailVO caseDetailVO = this.patientCaseFileService.getCaseDetail(patientId, caseId);
            // 成功获取患者病例信息，日志级别info
            LOGGER.info("case detail SUCCESS ; patientId {}, doctorId {}, caseId {}", patientId, doctorId, caseId);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, caseDetailVO);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("case detail ERROR ; patientId {}, doctorId {}, caseId {}", patientId, doctorId, caseId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }
}
