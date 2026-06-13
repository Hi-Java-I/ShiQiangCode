package com.naiterui.ehp.bs.patient.controller;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import org.slf4j.LoggerFactory;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IPatientCaseFileService;
import com.naiterui.ehp.bs.patient.utils.ParamsUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.vo.casefile.CaseImgVO;
import com.naiterui.ehp.bs.patient.vo.casefile.CaseListVO;

import io.swagger.annotations.ApiOperation;

/**
 * CMS 患者相关业务控制器
 * <P>
 * File name : CmcController.java
 * </P>
 * <P>
 * Author : NTR.Amber
 * </P>
 * <P>
 * Date : 2015年9月13日
 * </P>
 */
@RequestMapping("cms/patient")
@Controller
public class CmsController {

    private static final Logger LOGGER = LoggerFactory.getLogger(CmsController.class);

    @Autowired
    private IPatientCaseFileService patientCaseFileService;

    /**
     * 分页获取患者病历档案 PatientCaseController.getCaseFileList()<BR>
     * <P>
     * Author : Amber
     * </P>
     * <P>
     * Date : 2015年9月13日
     * </P>
     * @param patientId
     * @param pageParamVO
     * @return
     */
    @ResponseBody
    @RequestMapping("case/list")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getCaseFileList(Long patientId, PageParamVO pageParamVO) {
        try {
            // 参数错误，记录日志
            if (patientId == null) {
                LOGGER.error("---------- case list ERROR ; patientId is null : patientId is null,page {},num{}", pageParamVO.getPage(),
                             pageParamVO.getNum());
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            // 分页获取结果集
            PageVO<CaseListVO> caseList = this.patientCaseFileService.getCaseFileList(patientId, pageParamVO.getPage(), pageParamVO.getNum());
            // 响应成功日志
            LOGGER.info("---------- case list SUCCESS ; patientId {},page {},num {}", patientId, pageParamVO.getPage(), pageParamVO.getNum());
            return PublicService.returnValue(ExceptionCodes.SUCCESS, caseList);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("---------- case list ERROR ; patientId {},page {},num{}", patientId, pageParamVO.getPage(), pageParamVO.getNum(), e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping("case/imgs")
    public String getCaseImgs(String caseId, Integer type) {
        try {
            // 参数校验
            if (StringUtils.isBlank(caseId) || type == null) {
                LOGGER.error("---------- case imgs ERROR ; illegal param : caseId {}, type {}", caseId, type);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            List<CaseImgVO> imgs = this.patientCaseFileService.getCaseFileImgsByType(caseId, type);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, imgs);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("---------- case imgs ERROR ; caseId {},type {}", caseId, type, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * CmsController.deleteCaseImg()<BR>
     * <P>
     * Author : Amber
     * </P>
     * <P>
     * Date : 2015年9月15日
     * </P>
     * @param operator CMS 操作员
     * @param caseId 图片所属病历档案
     * @param type 图片类型 0：医嘱；1：处方单；2：检验单
     * @param imgs 删除目标id
     * @return
     */
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping(value = "case/delete", method = RequestMethod.POST)
    public String deleteCaseImg(String operator, String caseId, Integer type, String imgs) {
        try {
            // 参数校验
            if (StringUtils.isBlank(operator) || StringUtils.isBlank(caseId) || type == null) {
                LOGGER.error("---------- case delete ERROR ; illegal param : operator {}, caseId {}, type {}", operator, caseId, type);
                throw new BusinessException(ExceptionCodes.INVALID_REQUEST);
            }
            // 图片类型校验
            if (PatientConstant.CASE_IMG_TYPE_ADVICE != type && PatientConstant.CASE_IMG_TYPE_PRESCRIPTION != type
                    && PatientConstant.CASE_IMG_TYPE_CHECK != type) {
                LOGGER.error("---------- case delete ERROR ; illegal img type : operator {},caseId {},type {},imgs {}", operator, caseId, type, imgs);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
            // 参数转换
            List<CaseImgVO> imgsList = ParamsUtil.getJsonObjList(imgs, CaseImgVO.class);
            // 上传图片必填上传时间、传url
            for (CaseImgVO tempImg : imgsList) {
                if (null != tempImg && null == tempImg.getUploadTime()) {
                    LOGGER.error("---------- case delete ERROR ; illegal imgs uploadTime : operator {},caseId {},type {},imgs {}", operator, caseId,
                                 type, imgs);
                    throw new BusinessException(ExceptionCodes.CASE_IMG_UPLOADTIME_IS_NULL);
                }
                if (null != tempImg && StringUtils.isEmpty(tempImg.getImgUrl())) {
                    LOGGER.error("---------- case delete ERROR ; illegal imgs imgUrl : operator {},caseId {},type {},imgs {}", operator, caseId, type,
                                 imgs);
                    throw new BusinessException(ExceptionCodes.PARAM_ERROR);
                }
            }
            this.patientCaseFileService.updateCaseImgByCms(operator, caseId, type, imgsList);
            LOGGER.info("---------- case delete SUCCESS ; operator {}, caseId {}, type {}, imgs {}", operator, caseId, type, imgs);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, imgsList);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("---------- case delete ERROR ; operator {}, caseId {}, type {}, imgs {}", operator, caseId, type, imgs, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

}
