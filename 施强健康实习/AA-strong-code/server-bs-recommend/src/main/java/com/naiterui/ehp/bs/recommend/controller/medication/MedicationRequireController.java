package com.naiterui.ehp.bs.recommend.controller.medication;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.prescription.UnitePrescriptionDetailVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IMedicationRequireService;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.vo.require.DrRequireDetailVO;
import com.naiterui.ehp.bs.recommend.vo.require.DrRequireVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 患者购药请求控制层
 *
 * @author guoyongxiang
 * @since 2.3.0
 */
@Api(tags = Tags.REQUIRE)
@RestController
@RequestMapping("medication/require/")
public class MedicationRequireController {
    private static final Logger LOGGER = LoggerFactory.getLogger(MedicationRequireController.class);

    @Autowired
    private IMedicationRequireService medicationRequireService;
    @Autowired
    private IPrescriptionService prescriptionService;

    @RequestMapping("dr/list")
    @ApiOperation(value = "医生端求药列表", notes = "", httpMethod = "POST", tags = { Tags.REQUIRE_APPLY + Tags.APP})
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "status", value = "状态：1：待处理， 2：已处理， 99：全部", required = true, dataType = "int", paramType = "query")})
    @ResponseBody
    public ResponseVO<PageVO<DrRequireVO>> drList(Long doctorId, Integer status, PageParamVO pageParamVO) throws BusinessException {
        PageVO<DrRequireVO> page = medicationRequireService.getDrRequireList(doctorId, status, pageParamVO);
        return PublicService.returnResponseVO(page);
    }

    @RequestMapping("dr/suspend")
    @ApiOperation(value = "暂停用药", notes = "医生端操作暂停用药", httpMethod = "POST", tags = { Tags.REQUIRE_APPLY + Tags.APP})
    @ApiImplicitParams({@ApiImplicitParam(name = "requireId", value = "求药id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "remark", value = "暂停用药备注", required = true, dataType = "string", paramType = "query")})
    @ResponseBody
    public ResponseVO<Void> suspend(Long requireId, String remark,Long doctorId) throws BusinessException {
        medicationRequireService.requireSuspend(requireId, remark,doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    @RequestMapping("patient/again")
    @ApiOperation(value = "患者端申请再次购买", notes = "患者端失效和已购买处方再次求药接口", httpMethod = "POST", tags = { Tags.REQUIRE_APPLY + Tags.WX})
    @ApiImplicitParams({ @ApiImplicitParam(name = "recommendId", value = "原推荐单ID", required = true, dataType = "long", paramType = "query")})
    public ResponseVO<Void> againRequire(Long patientId, Long recommendId) throws BusinessException {
        if (patientId == null || recommendId == null) {
            LOGGER.error("againRequire ERROR ; illegal param : patientId={},recommendId={}", patientId, recommendId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        try {
            medicationRequireService.addAgainRequire(patientId, recommendId);
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
        } catch (BusinessException e) {
            throw new BusinessException(e.getCode());
        }
    }

    /**
     * 已作废，最新的请使用 com.naiterui.ehp.bs.recommend.controller.medication.MedicationRequireController#getPreRecomInfo(java.lang.Long)
     */
    @Deprecated
    @GetMapping("dr/get-pre-recom-info")
    @ApiOperation(value = "医生处理患者续方申请时，获取上一个处方的信息", notes = "", httpMethod = "GET", tags = { Tags.REQUIRE_APPLY + Tags.APP})
    @ApiImplicitParams({@ApiImplicitParam(name = "requireId", value = "续方申请id", required = true, dataType = "long", paramType = "query")})
    @ResponseBody
    public Result<DrRequireDetailVO> getPreRecommendInfoByRequireId(@RequestParam Long requireId) throws BusinessException {
        return medicationRequireService.getPreRecommendInfoByRequireId(requireId);
    }

    /**
     * 续方申请详情 - 获取续方对应的处方信息，兼容联合处方
     *
     * @author liuqiuyi
     * @date 2024/9/18 15:00
     */
    @GetMapping("/v2/get-pre-recom-info")
    @ResponseBody
    public Result<UnitePrescriptionDetailVO> getPreRecomInfo(@RequestParam Long requireId) {
        UnitePrescriptionDetailVO unitePrescriptionDetailVO = medicationRequireService.getPreRecomInfo(requireId);
        return Result.success(unitePrescriptionDetailVO);
    }


    /**
     * 迁移未处理的续方申请到续方待办
     *
     * @param key
     * @return {@link Result}<{@link Void}>
     * @throws BusinessException
     */
    @GetMapping("initXufangBacklogData")
    @ResponseBody
    public Result<Void> initXufangBacklogData(@RequestParam String key) throws BusinessException {
        if (!"B1PUcsJNkgSVfojG".equals(key)) {
            return Result.failed("no way");
        }
        return medicationRequireService.initXufangBacklogData();
    }

}
