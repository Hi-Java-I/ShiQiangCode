package com.naiterui.ehp.bs.emr.controller.doctor;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import io.swagger.annotations.*;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.naiterui.ehp.bp.bo.emr.params.DrCaseParams;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.emr.exception.ExceptionCodes;
import com.naiterui.ehp.bs.emr.service.IDrCaseService;
import com.naiterui.ehp.bs.emr.vo.CaseInitVO;
import com.naiterui.ehp.bs.emr.vo.RecordRecomExplainVO;
import com.naiterui.ehp.bs.emr.vo.SaveCaseVO;

@Validated
@RestController
@RequestMapping("case")
@Api(tags = " DrCaseApi", description = "医生病历相关")
public class DrCaseController {

    public static final Logger LOGGER = LoggerFactory.getLogger(DrCaseController.class);

    @Autowired
    private IDrCaseService drCaseService;

    /**
     * 填写病历页初始化信息
     * DrCaseController.initCase()
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年5月28日
     * @since 1.0.0
     */
    @ApiOperation(value = "填写病历页初始化信息", notes = "填写病历页初始化信息")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "Long", paramType = "query") })
    @PostMapping("initCase")
    public ResponseVO<CaseInitVO> initCase(@NotNull(message = "医生ID不能为null") Long doctorId,
                                           @NotNull(message = "患者ID不能为null") Long patientId) throws BusinessException {
        LOGGER.info("填写病历传参数,doctorId:{},patientId:{}", doctorId, patientId);
        CaseInitVO vo = this.drCaseService.initCase(doctorId, patientId);
        return PublicService.returnResponseVO(vo);
    }

    /**
     * 填写病历页多图上传
     * DrCaseController.uploadCaseImg()
     *
     * @param file
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年5月28日
     * @since 1.0.0
     */
    @ApiOperation(value = "填写病历页多图上传", notes = "填写病历页多图上传")
    @ApiImplicitParams({ @ApiImplicitParam(name = "file", value = "多图", required = true, dataType = "file", paramType = "add"),
            @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "add") })
    @PostMapping("uploadCaseImg")
    public ResponseVO<List<String>> uploadCaseImg(@NotNull(message = "医生ID不能为null") Long doctorId,
                                                  @NotNull(message = "上传文件不能为null") MultipartFile... file) throws BusinessException {
        LOGGER.info("填写病历图片上传,doctorId:{}", doctorId);
        if (file.length == 0) {
            LOGGER.error("图片上传文件为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        } else if (file.length > 6) {
            LOGGER.error("图片上传大于6张");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        List<String> list = this.drCaseService.uploadFiles(doctorId, file);
        return PublicService.returnResponseVO(list);
    }

    /**
     * 保存病历
     * DrCaseController.saveDrCase()
     *
     * @param params
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年5月28日
     * @since 1.0.0
     */
    @ApiOperation(value = "保存病历", notes = "保存病历")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "add"),
            @ApiImplicitParam(name = "send", value = "是否发送病历(true是)", dataType = "boolean", paramType = "add"),
            @ApiImplicitParam(name = "chineseMedicine", value = "是否中医（1是 0否）", dataType = "int", paramType = "add"),
    })
    @PostMapping("saveDrCase")
    public ResponseVO<SaveCaseVO> saveDrCase(@Valid DrCaseParams params, Boolean send, Integer chineseMedicine) throws BusinessException {
        LOGGER.info("保存病历 请求参数：params = {}, send = {}", params, send);
        List<String> diagnosisList = params.getDiagnosisList();
        if (CollectionUtils.isEmpty(diagnosisList)){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        SaveCaseVO vo = this.drCaseService.saveDrMedicalRecord(params, send, chineseMedicine);
        return PublicService.returnResponseVO(vo);
    }

    /**
     * v2.1.8保存病历
     * DrCaseController.saveDrCase()
     *
     * @param params
     *
     * @return
     *
     * @Author lichaopi
     * @Date 2018年5月28日
     * @since 1.0.0
     */
    @ApiOperation(value = "新保存病历", notes = "新保存病历")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "add"),
            @ApiImplicitParam(name = "send", value = "是否发送病历(true是)", dataType = "boolean", paramType = "add"),
            @ApiImplicitParam(name = "chineseMedicine", value = "是否中医（1是 0否）", dataType = "int", paramType = "add"),
            @ApiImplicitParam(name = "groupId", value = "群聊id", dataType = "int", paramType = "query")
    })
    @PostMapping("saveDrCase/new")
    public ResponseVO<SaveCaseVO> newSaveDrCase(@Valid DrCaseParams params, Boolean send, Integer chineseMedicine,Long groupId) throws BusinessException {
        LOGGER.info("保存病历 请求参数：params = {}, send = {}", params, send);
        List<String> diagnosisList = params.getDiagnosisList();
        if (CollectionUtils.isEmpty(diagnosisList)){
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        SaveCaseVO vo = this.drCaseService.newSaveDrMedicalRecord(params, send, chineseMedicine,groupId);
        return PublicService.returnResponseVO(vo);
    }

    /**
     * 病历处方说明页信息
     * DrCaseController.explain()
     *
     * @return
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月25日
     * @since 1.0.0
     */
    @ApiOperation(value = "病历处方说明", notes = "病历处方说明")
    @ApiImplicitParams({ @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "add") })
    @PostMapping("explain")
    public ResponseVO<RecordRecomExplainVO> explain() {
        RecordRecomExplainVO recordRecomExplainVO = new RecordRecomExplainVO();
        recordRecomExplainVO.setText(ConfigUtil.getString("record.recom.text"));
        recordRecomExplainVO.setImgUrl(ConfigUtil.getString("record.recom.imgUrl"));
        return PublicService.returnResponseVO(recordRecomExplainVO);
    }

}
