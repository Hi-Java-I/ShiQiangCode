/**
 * 
 */
package com.naiterui.ehp.bs.patient.controller;

import java.io.IOException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IPatientFamilyService;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.family.FamilyInitVO;
import com.naiterui.ehp.bs.patient.vo.family.FamilyLiteVO;
import com.naiterui.ehp.bs.patient.vo.family.FamilyVO;
import com.naiterui.ehp.bs.patient.vo.family.param.FamilyParamVO;
import com.naiterui.ehp.bs.patient.vo.family.param.RelationFamilyParamVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

/**
 * 患者家庭成员controller

 * @since 2.18
 */
@Api("家庭成员相关接口API")
@RequestMapping("/patient/family")
@Controller
public class PatientFamilyController {
    private static final Logger LOGGER = LoggerFactory.getLogger(PatientFamilyController.class);
    @Autowired
    private IPatientFamilyService patientFamilyService;

    /**
     * 获取家庭成员列表
     * PatientFamilyController.list()

     * @Date 2018年5月28日
     * @since 2.18
     * @param patientId
     * @return
     * @throws BusinessException
     */
    @ResponseBody
    @RequestMapping("list")
    @ApiOperation(value = "获取患者家庭成员列表", notes = "获取患者家庭成员列表", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<List<FamilyLiteVO>> list(Long patientId) throws BusinessException {
        if (patientId == null || patientId < 0) {
            LOGGER.error("获取家庭成员列表参数错误 : patientId: {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        List<FamilyLiteVO> familyList = patientFamilyService.getFamilyListByPatientId(patientId);
        if (familyList == null || familyList.size() == 0) {
            FamilyVO seftInfo = patientFamilyService.saveAndGetSelfInfo(patientId);
            if (seftInfo != null) {
                FamilyLiteVO liteVO = new FamilyLiteVO();
                BeanUtils.copyProperties(seftInfo, liteVO);
                familyList.add(liteVO);
            }
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, familyList);
    }

    /**
     * 獲取家庭成員信息
     * PatientFamilyController.detail()

     * @Date 2018年5月28日
     * @since 2.16
     * @param patientId
     * @param familyId
     * @return
     * @throws BusinessException
     */
    @ResponseBody
    @RequestMapping("detail")
    @ApiOperation(value = "获取家庭成員詳情", notes = "获取家庭成員詳情", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "familyId", value = "家庭成員ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<FamilyVO> detail(Long patientId, Long familyId) throws BusinessException {
        if (patientId == null || patientId < 0 || familyId == null) {
            LOGGER.error("获取家庭成员详情参数错误 : patientId: {},familyId:{}", patientId, familyId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        FamilyVO vo1 = patientFamilyService.getFamilyById(familyId, patientId);

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vo1);
    }

    /**
     * 初始化家庭成员信息
     * PatientFamilyController.init()

     * @Date 2018年5月28日
     * @since 2.18
     * @param patientId
     * @return
     * @throws BusinessException
     */
    @ResponseBody
    @RequestMapping("init")
    @ApiOperation(value = "家庭成員初始化", notes = "家庭成員初始化", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "操作类型:0-添加患者病例；1-找医生", dataType = "long", paramType = "query") })
    public ResponseVO<FamilyInitVO> init(Long patientId, Integer type) throws BusinessException {
        if (patientId == null || patientId < 0) {
            LOGGER.error("家庭成员初始化参数错误 : patientId: {}", patientId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        FamilyVO selfInfo = null;
        if (type != null && PatientConstant.FAMILY_INIT_TYPE_CONSULTROOM == type) {
            selfInfo = patientFamilyService.getSelfOrBaseInfo(patientId);
        } else {
            selfInfo = patientFamilyService.saveAndGetSelfInfo(patientId);
        }
        FamilyInitVO initVO = new FamilyInitVO();
        if (selfInfo != null) {
            initVO.setHasSelf(true);
            initVO.setSelfInfo(selfInfo);
        } else {
            initVO.setHasSelf(false);
            initVO.setSelfInfo(new FamilyVO());
        }

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, initVO);
    }

    /**
     * 添加家庭成員
     * PatientFamilyController.insert()

     * @Date 2018年5月28日
     * @since 2.18
     * @param patientId
     * @param familyVO
     * @param opt
     * @param draft
     * @return
     * @throws BusinessException
     */
    @ResponseBody
    @RequestMapping("insert")
    @ApiOperation(value = "新增家庭成員", notes = "新增家庭成員", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<Void> insert(Long patientId, String paramVO) throws BusinessException {
        if (patientId == null || patientId < 0 || StringUtils.isEmpty(paramVO)) {
            LOGGER.error("新增家庭成員参数错误 : patientId: {},paramVO: {}", patientId, paramVO);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        FamilyParamVO param = null;
        try {
            param = JacksonMapper.toObj(paramVO, FamilyParamVO.class);
        } catch (IOException e) {
            LOGGER.error("参数转换错误", paramVO, e);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        patientFamilyService.insertFamily(patientId, param);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ResponseBody
    @RequestMapping("relation/insert")
    @ApiOperation(value = "新增关联家庭成員", notes = "新增关联家庭成員", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<Void> insertRelation(Long patientId, String paramVO) throws BusinessException {
        if (patientId == null || patientId < 0 || paramVO == null) {
            LOGGER.error("新增关联家庭成員参数错误 : patientId: {},paramVO: {}", patientId, paramVO);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        RelationFamilyParamVO param = null;
        try {
            param = JacksonMapper.toObj(paramVO, RelationFamilyParamVO.class);
        } catch (IOException e) {
            LOGGER.error("参数转换错误", paramVO, e);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        patientFamilyService.insertRalatedFamily(patientId, param);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 更新家庭成员
     * PatientFamilyController.update()

     * @Date 2018年5月28日
     * @since 2.16
     * @param patientId
     * @param paramVO
     * @return
     * @throws BusinessException
     */
    @ResponseBody
    @RequestMapping("update")
    @ApiOperation(value = "更新家庭成員", notes = "更新家庭成員", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "familyId", value = "家庭成員ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<Void> update(Long patientId, Long familyId, String paramVO) throws BusinessException {
        if (patientId == null || patientId < 0 || familyId == null || paramVO == null) {
            LOGGER.error("修改家庭成員参数错误 : patientId: {},familyId : {},paramVO: {}", patientId, familyId, paramVO);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        FamilyParamVO param = null;
        try {
            param = JacksonMapper.toObj(paramVO, FamilyParamVO.class);
        } catch (IOException e) {
            LOGGER.error("参数转换错误", paramVO, e);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        patientFamilyService.updateFamily(patientId, familyId, param);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }
}
