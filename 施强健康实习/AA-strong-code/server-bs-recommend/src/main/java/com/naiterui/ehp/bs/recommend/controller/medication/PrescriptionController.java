package com.naiterui.ehp.bs.recommend.controller.medication;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PreOrSupMedicalRecordsRequest;
import com.drstrong.health.common.response.PreOrSupMedicalRecordsResponse;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.IRecomService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.util.UserUtils;
import com.naiterui.ehp.bs.recommend.vo.ConsultDetailVO;
import com.naiterui.ehp.bs.recommend.vo.DoctorRecomVO;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PatientPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 处方笺相关
 *
 * @Author wangchuan
 * @Date 2017年7月28日
 * @since V2.9.0
 */
@Api(tags = Tags.PRESCRIPTION)
@Controller
@RequestMapping(value = "prescription")
public class PrescriptionController {
    private static final Logger LOGGER = LoggerFactory.getLogger(PrescriptionController.class);

    @Autowired
    private IPrescriptionService prescriptionService;
    @Resource
    private IRecomService recomService;

    /**
     * 推药处方笺初始化
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     *
     * @return
     *
     * @throws BusinessException
     * @Description
     * @author wangchuan
     * @Date 2017年7月21日
     * @since V2.9.0
     */

    @RequestMapping("init")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "推药处方笺初始化", notes = "推荐用药时，处方笺页初始化", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    @ResponseBody
    public ResponseVO<PrescriptionVO> initPrescription( Long doctorId,  Long patientId) throws BusinessException {
        LOGGER.info("------prescription init param; doctorId={}, patientId={}", doctorId, patientId);
        if (doctorId == null || patientId == null) {
            LOGGER.info("推药处方笺初始化，医生ID或患者ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        PrescriptionVO prescription = prescriptionService.getPrescription(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescription);
    }

    /**
     * 线上处方详情-西药
     *
     * @param doctorId    医生ID
     * @param patientId   患者ID
     * @param recommendId 推荐单ID
     *
     * @return
     *
     * @throws BusinessException
     * @Description
     * @author wangchuan
     * @Date 2017年7月31日
     * @since V2.9.0
     */

    @RequestMapping("detail")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "获取处方笺详情", notes = "获取处方笺详情", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "recommendId", value = "推荐单ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "showExpire", value = "是否显示到期提示", dataType = "boolean", paramType = "query"),
            @ApiImplicitParam(name = "_v", value = "版本号", dataType = "String", paramType = "query") }
            )
    @ResponseBody
    public ResponseVO<PrescriptionDetailVO> getPrescriptionDetail( Long doctorId,  Long patientId,  Long recommendId,  Boolean showExpire,@RequestHeader String _v)
            throws BusinessException {
        LOGGER.info("------prescription detail param; doctorId={}, patientId={}, recommendId={}, showExpire={}, _v={}", doctorId, patientId, recommendId,
                showExpire,_v);
        if (doctorId == null || patientId == null || recommendId == null) {
            LOGGER.info("获取处方笺详情，参数错误");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        if (showExpire == null) {
            showExpire = false;
        }
        PrescriptionDetailVO prescription = prescriptionService.getPrescriptionDetailForDoctor(doctorId, patientId, recommendId, showExpire, _v);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescription);
    }

    /**
     * 患者端获取处方笺详情
     *
     * @param doctorId
     * @param patientId
     * @param recommendId
     *
     * @return
     *
     * @throws BusinessException
     */

    @RequestMapping("/patient/detail")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "患者端获取处方笺详情", notes = "患者端获取处方笺详情", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "recommendId", value = "推荐单ID", required = true, dataType = "long", paramType = "query") })
    @ResponseBody
    public ResponseVO<PatientPrescriptionVO> getPtPrescriptionDetail(Long doctorId,  Long patientId,  Long recommendId)
            throws BusinessException {
        LOGGER.info("------patient prescription detail param; doctorId={}, patientId={}, recommendId={}", doctorId, patientId, recommendId);
        if (patientId == null || recommendId == null) {
            LOGGER.info("患者端获取处方笺详情，参数错误");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        PatientPrescriptionVO prescription = prescriptionService.getPrescriptionDetailForPatient(doctorId, patientId, recommendId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescription);
    }


    /**
     * 全部处方
     * @param pageParamVO
     * @return
     */
    @GetMapping("/patient/list")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "患者端获取我的处方列表", notes = "患者端获取我的处方列表",httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "page", value = "页码", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "num", value = "页记录数", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "queryType", value = "查询类型：0/未购买,1/已购买,2/已失效", required = true, dataType = "int", paramType = "query")})
    @ResponseBody
    public ResponseVO<PageVO<MedicationRecomVO>> getPtPrescriptionList(@RequestHeader String token, PageParamVO pageParamVO, Integer queryType){
        Long patientId = UserUtils.getUserId(token);
        LOGGER.info("------patient prescription list param; patientId={}, page={}, num={}, queryType={}",  patientId, pageParamVO.getPage(), pageParamVO.getNum(), queryType);
        PageVO<MedicationRecomVO> list = prescriptionService.getListByPatient(patientId, pageParamVO.getPage(), pageParamVO.getNum() ,queryType);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }


    /**
     * 待支付处方
     * @return
     */
    @GetMapping("/patient/toPay")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "患者端获取待支付处方列表", notes = "患者端获取待支付处方列表",httpMethod = "GET")
    @ResponseBody
    public ResponseVO<PageVO<MedicationRecomVO>> getToPayList(@RequestHeader String token){
        Long patientId = UserUtils.getUserId(token);
        LOGGER.info("------patient prescription list param; patientId={}", patientId);
        List<MedicationRecomVO> list = prescriptionService.getToPayList(patientId, 2);
        if (CollectionUtils.isNotEmpty(list)){
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, PageVO.newBuilder().totalCount(list.size()).pageSize(10).pageNo(1).result(list).build());
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, new PageVO());
    }

    /**
     * 未购买处方
     * @return
     */
     /**
    @Deprecated
    @GetMapping("/patient/noPay")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "患者端获取未购买处方列表（整合购物车）", notes = "患者端获取未购买处方列表（整合购物车）",httpMethod = "GET")
    @ResponseBody
    public ResponseVO<DoctorCartRecomVO> getNoPayList(@RequestHeader String token) throws BusinessException{
        Long patientId = UserUtils.getUserId(token);
        LOGGER.info("------patient prescription list param; patientId={}",  patientId);
        DoctorCartRecomVO doctorCartRecomVO = prescriptionService.getNoPayList(patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, doctorCartRecomVO);
    }*/


    /**
     * 未购买处方(移除购物车信息)
     * @return
     */
    @GetMapping("/patient/noPayRmCart")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "患者端获取未购买处方列表", notes = "患者端获取未购买处方列表",httpMethod = "GET")
    @ResponseBody
    public ResponseVO<PageVO<DoctorRecomVO>> getNoPayListRmCart(@RequestHeader String token, PageParamVO pageParamVO){
        Long patientId = UserUtils.getUserId(token);
        LOGGER.info("------patient prescription list param; patientId={}",  patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, prescriptionService.getNoPayListRmCart(patientId, pageParamVO.getPage(), pageParamVO.getNum()));
    }


    /**
     * 已购买处方
     * @return
     */
    @GetMapping("/patient/pay")
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "患者端获取已购买处方列表", notes = "患者端获取已购买处方列表",httpMethod = "GET")
    @ResponseBody
    public ResponseVO<PageVO<MedicationRecomVO>> getPayList(@RequestHeader String token, PageParamVO pageParamVO){
        Long patientId = UserUtils.getUserId(token);
        LOGGER.info("------已购处方列表 param; patientId={}, page={}, num={}",  patientId, pageParamVO.getPage(), pageParamVO.getNum());
        PageVO<MedicationRecomVO> list = prescriptionService.getPayList(patientId, pageParamVO.getPage(), pageParamVO.getNum());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }
    @PostMapping("/prescriptionsOrSupplementaryMedicalRecordsWhetherExist")
    @ApiOperation(value = "判断医患当天是否已经存在开方或补充诊疗记录", httpMethod = "POST")
    @ResponseBody
    public Result<PreOrSupMedicalRecordsResponse> prescriptionsOrSupplementaryMedicalRecordsWhetherExist(@RequestBody PreOrSupMedicalRecordsRequest request) {
        return Result.success(recomService.getPrescriptionsOrMedicalRecords(request));
    }

}
