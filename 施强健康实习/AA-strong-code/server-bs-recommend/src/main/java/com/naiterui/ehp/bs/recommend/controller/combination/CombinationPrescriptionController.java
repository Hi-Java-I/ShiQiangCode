package com.naiterui.ehp.bs.recommend.controller.combination;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.AIAgentMsgClickEventEnum;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ImAdminEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.im.PrescriptionWaitBuyAiAgentMessage;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.prescription.CombinationPrescriptionDetailVO;
import com.drstrong.health.common.vo.prescription.CombinationRecommendDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.imapi.domain.dto.CmdMessageDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.dto.prescription.RepairCombinationDataDTO;
import com.naiterui.ehp.bs.recommend.remote.plus.ImRemotePlus;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionCategoryService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionV2Service;
import com.naiterui.ehp.bs.recommend.util.CombinationUtil;
import com.naiterui.ehp.bs.recommend.util.PageUtil;
import com.naiterui.ehp.bs.recommend.vo.combination.CombinationPrescriptionCategoryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/1/13 10:01
 * @ClassName: CombinationPrescriptionController
 * @Description : 组合方Controller
 */
@Api(tags = "组合方主体相关controller")
@RestController
@RequestMapping("/combination/main")
@Slf4j
public class CombinationPrescriptionController {

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private ICombinationPrescriptionCategoryService combinationPrescriptionCategoryService;

    @Resource
    private CombinationUtil combinationUtil;

    @Resource
    private ICombinationPrescriptionV2Service combinationPrescriptionV2Service;

    @Resource
    private ImRemotePlus imRemotePlus;

    @ApiOperation("【医生端】开方推荐药品列表V2")
    @PostMapping("/recommended/list/v2")
    public Result<List<PrescriptionRecommendedVO>> recommendedListV2(@RequestBody @Valid PrescriptionRecommendedReq prescriptionRecommendedReq) {
        combinationUtil.checkCombinationReqToDoctor(prescriptionRecommendedReq);
        return Result.success(combinationPrescriptionV2Service.combinationRecommendedList(prescriptionRecommendedReq));
    }

    @ApiOperation("【BD端】开方推荐药品列表V2")
    @PostMapping("/recommended/list/BD/v2")
    public Result<List<PrescriptionRecommendedVO>> recommendedListV2ForBd(@RequestBody @Valid PrescriptionRecommendedReq prescriptionRecommendedReq) {
        prescriptionRecommendedReq.setCurrentRoleId(AccountTypeEnum.DOCTOR.getValue());
        return Result.success(combinationPrescriptionV2Service.combinationRecommendedList(prescriptionRecommendedReq));
    }

    @ApiOperation("【医生端】导入推荐处方列表V2")
    @PostMapping("/recommended/page/v2")
    public Result<PageResult<PrescriptionRecommendedVO>> recommendedPageV2(@RequestBody @Valid PrescriptionRecommendedReq prescriptionRecommendedReq) {
        combinationUtil.checkCombinationReqToDoctor(prescriptionRecommendedReq);
        return Result.success(PageUtil.newPageResult(combinationPrescriptionV2Service.combinationRecommendedPage(prescriptionRecommendedReq)));
    }

    @ApiOperation("【BD端】导入推荐处方列表V2")
    @PostMapping("/recommended/page/BD/v2")
    public Result<PageResult<PrescriptionRecommendedVO>> recommendedPageV2ForBd(@RequestBody @Valid PrescriptionRecommendedReq prescriptionRecommendedReq) {
        prescriptionRecommendedReq.setCurrentRoleId(AccountTypeEnum.DOCTOR.getValue());
        return Result.success(PageUtil.newPageResult(combinationPrescriptionV2Service.combinationRecommendedPage(prescriptionRecommendedReq)));
    }

    @ApiOperation("【销售端】组合方详情")
    @GetMapping("/recommended/detail")
    public Result<CombinationPrescriptionDetailVO> recommendedDetail(@RequestParam("combinationId") Long combinationId) {
        return Result.success(combinationPrescriptionService.recommendedDetail(combinationId));
    }

    @ApiOperation("【医生端】获取推荐药品详情(协定方/推荐处方/活动套餐/健康药品/单药品)v2")
    @GetMapping("/recommendedPrescriptionDetail/v2")
    public Result<CombinationRecommendDetailVO> recommendedPrescriptionDetailV2(@RequestParam("businessType") Integer businessType,
                                                                                @RequestParam("combinationSn") String combinationSn,
                                                                                @RequestParam(value = "checkCombinationFlag", required = false, defaultValue = "false") Boolean checkCombinationFlag) {
        return Result.success(combinationPrescriptionV2Service.combinationRecommendedDetail(businessType, combinationSn, checkCombinationFlag, UserUtil.getUserId()));
    }

    @ApiOperation("【BD端】获取推荐药品详情(协定方/推荐处方/活动套餐/健康药品/单药品)v2")
    @GetMapping("/recommendedPrescriptionDetail/BD/v2")
    public Result<CombinationRecommendDetailVO> recommendedPrescriptionDetailForBdV2(@RequestParam("businessType") Integer businessType,
                                                                                     @RequestParam("combinationSn") String combinationSn,
                                                                                     @RequestParam(value = "checkCombinationFlag", required = false, defaultValue = "false") Boolean checkCombinationFlag,
                                                                                     @RequestParam("ucDoctorId") Long ucDoctorId) {
        return Result.success(combinationPrescriptionV2Service.combinationRecommendedDetail(businessType, combinationSn, checkCombinationFlag, ucDoctorId));
    }

    @ApiOperation("【销售端】组合方详情")
    @GetMapping("/recommendedPrescriptionDetail/v3")
    public Result<PrescriptionRecommendedDetailVO> recommendedPrescriptionDetailV3(@RequestParam("prescriptionSn") String prescriptionSn){
        return Result.success(combinationPrescriptionService.recommendedPrescriptionDetailV3( prescriptionSn));
    }

    @Deprecated
    @ApiOperation("协定方 -> 推荐方数据处理接口（一次性修复接口）")
    @PostMapping("/repairCombinationPrescription")
    public Result<BatchOperationPrescriptionResponse> repairCombinationPrescription(@RequestBody RepairCombinationDataDTO repairCombinationDataDTO) {
        return Result.success(combinationPrescriptionService.repairCombinationPrescription(repairCombinationDataDTO));
    }

    @Deprecated
    @ApiOperation("套餐、健康用品 -> 推荐方数据处理接口（一次性修复接口）")
    @PostMapping("/repairCombinationPrescriptionPackageOrHealth")
    public Result<BatchOperationPrescriptionResponse> repairCombinationPrescriptionPackageOrHealth(@RequestBody RepairCombinationDataDTO repairCombinationDataDTO) {
        return Result.success(combinationPrescriptionService.repairCombinationPrescriptionPackageOrHealth(repairCombinationDataDTO));
    }

    @Deprecated
    @ApiOperation("推荐处方->推荐方数据处理接口（一次性修复接口）")
    @PostMapping("/repairCombinationPrescriptionRecommend")
    public Result<BatchOperationPrescriptionResponse> repairCombinationPrescriptionRecommend(@RequestBody RepairCombinationDataDTO repairCombinationDataDTO) {
        return Result.success(combinationPrescriptionService.repairCombinationPrescriptionRecommend(repairCombinationDataDTO));
    }

    @ApiOperation("空中药房—推荐方分类列表")
    @GetMapping("/air-pharmacy/combination-prescription-category/list")
    public Result<List<CombinationPrescriptionCategoryVO>> queryCombinationPrescriptionCategoryList(@RequestParam(required = false) Long ucDoctorId) {
        if (ObjectUtil.isNull(ucDoctorId)) {
            // 兼容BD端
            ucDoctorId = UserUtil.getUserId();
        }
        return Result.success(combinationPrescriptionCategoryService.queryCombinationPrescriptionCategoryList(ucDoctorId));
    }

    @ApiOperation("空中药房—推荐方列表")
    @PostMapping("/air-pharmacy/combination-prescription/page")
    public Result<PageResult<PrescriptionRecommendedVO>> queryCombinationPageForAirPharmacy(@RequestBody PrescriptionRecommendedReq prescriptionRecommendedReq) {
        if (ObjectUtil.isNull(prescriptionRecommendedReq)) {
            return Result.success(PageUtil.newPageResult(PageUtil.newPage(Lists.newArrayList(), prescriptionRecommendedReq)));
        }
        combinationUtil.checkCombinationReqToDoctor(prescriptionRecommendedReq);
        return Result.success(PageUtil.newPageResult(combinationPrescriptionV2Service.queryCombinationPageForAirPharmacy(prescriptionRecommendedReq)));
    }

    @ApiOperation("空中药房—推荐方列表")
    @PostMapping("/testAiMsg")
    public Result<Void> testAiMsg(@RequestBody PrescriptionRecommendedReq prescriptionRecommendedReq) throws InterruptedException {
        CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
        cmdMessageDTO.setChatType("chatgroups");
        cmdMessageDTO.setTo("287611006550020");
        cmdMessageDTO.setAction(MsgTypeEnum.AI_GENERATING_IN_PROGRESS_NOTICE.getBusinessType());
        cmdMessageDTO.setData( new HashMap<>());
        MsgVO cmsMSg = imRemotePlus.sendCmdMessage(cmdMessageDTO);
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        PrescriptionWaitBuyAiAgentMessage aiAgentMessage = new PrescriptionWaitBuyAiAgentMessage();
        aiAgentMessage.setUcPatientId(8764833L);
        aiAgentMessage.setUcDoctorId(8764833L);
        aiAgentMessage.setTextContent("余女士，我理解您此刻的心情，可以讲一下您的顾虑或者担忧吗?当前的处方可以有效缓解您的症状，为了您的健康，建议您即时购买、按时服用。如果您有一些问题想要与人电话沟通，可以点击转人工」，我们将安排人工医助与您对接。");
        PrescriptionWaitBuyAiAgentMessage.ClickEvent build1 = PrescriptionWaitBuyAiAgentMessage.ClickEvent.builder().eventName(AIAgentMsgClickEventEnum.BUY_NOW.getEventName())
                .type(AIAgentMsgClickEventEnum.BUY_NOW.getType()).value(AIAgentMsgClickEventEnum.BUY_NOW.getValue()).build();
        PrescriptionWaitBuyAiAgentMessage.ClickEvent build2 = PrescriptionWaitBuyAiAgentMessage.ClickEvent.builder().eventName(AIAgentMsgClickEventEnum.CONVERT_ARTIFICIAL.getEventName())
                .type(AIAgentMsgClickEventEnum.CONVERT_ARTIFICIAL.getType()).value(AIAgentMsgClickEventEnum.CONVERT_ARTIFICIAL.getValue()).build();
        List<PrescriptionWaitBuyAiAgentMessage.ClickEvent> toPatientEvents = new ArrayList<>();
        toPatientEvents.add(build1);
        toPatientEvents.add(build2);
        aiAgentMessage.setToPatientEvents(toPatientEvents);
        Map<String, Object> dataMap = BeanUtil.beanToMap(aiAgentMessage, false, false);
        MsgVO msgVO = imRemotePlus.sendCustomMessageToGroupWithGroupIdByAIAssistant(ImAdminEnum.AI_ASSISTANT.getValue(),"287611006550020", MsgTypeEnum.AI_AGENT_PRESCRIPTION_WAIT_BUY.getBusinessType().toString(), dataMap);
        System.out.println(cmsMSg);
        return Result.success();
    }
}
