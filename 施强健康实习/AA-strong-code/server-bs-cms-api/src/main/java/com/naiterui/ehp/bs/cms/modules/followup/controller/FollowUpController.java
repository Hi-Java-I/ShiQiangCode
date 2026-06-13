package com.naiterui.ehp.bs.cms.modules.followup.controller;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.followup.FollowUpPlanCommonDetailVO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.FollowUpPlansCmsDTO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanDetailVO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanRecomDetailVO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlansSimpleVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.file.service.FileService;
import com.naiterui.ehp.bs.cms.modules.followup.controller.dto.PictureChecklistSendDTO;
import com.naiterui.ehp.bs.cms.modules.followup.controller.dto.PictureSurveySendDTO;
import com.naiterui.ehp.bs.cms.modules.followup.service.IChecklistService;
import com.naiterui.ehp.bs.cms.modules.survey.service.ISurveyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * <p>
 * 内部接口
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-29
 */
@Api(tags = "随访相关")
@RestController
@RequestMapping("/followup")
@Slf4j
public class FollowUpController {

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private ISurveyService surveyService;

    @Autowired
    private IChecklistService checklistService;

    @Autowired
    private FileService fileService;

    /**
     * CMS-随访计划详情接口
     * 全病程5.3后可删除
     * @param followupPlanId
     * @return
     */
    @GetMapping("/detail/cms")
    @ApiOperation(value = "CMS-随访计划详情接口", httpMethod = "GET")
    public CommonResponse<FollowUpPlanDetailVO> cmsFollowUpPlanDetail(@RequestParam("followupPlanId") Long followupPlanId) {

        return followupServiceApi.cmsFollowUpPlanDetail(followupPlanId);
    }

    /**
     * CMS-随访计划详情接口（新）
     * 全病程5.3新增，代替原详情接口
     * @param followupPlanId
     * @return
     */
    @GetMapping("/detail/cms-new")
    @ApiOperation(value = "CMS-随访计划详情接口（新）", httpMethod = "GET")
    public CommonResponse<FollowUpPlanCommonDetailVO> cmsFollowUpPlanDetailNew(@RequestParam("followupPlanId") Long followupPlanId, @RequestParam(value = "planType", required = false, defaultValue = "0") Integer planType) {
        return followupServiceApi.cmsFollowUpPlanDetailNew(followupPlanId, planType);
    }

    /**
     * CMS-临观活动处方详情接口
     *
     * @param serialNumber
     * @return
     */
    @GetMapping("/recom/detail/cms")
    @ApiOperation(value = "CMS-随访计划详情接口", httpMethod = "GET")
    public CommonResponse<FollowUpPlanRecomDetailVO> cmsFollowUpPlanRecomDetail(@RequestParam("serialNumber") String serialNumber) {

        return followupServiceApi.cmsFollowUpPlanRecomDetail(serialNumber);
    }

    /**
     * CMS随访列表接口
     *
     * @param followUpPlansCmsDTO
     * @return
     */
    @PostMapping("/list/cms")
    @ApiOperation(value = "CMS-随访列表接口", httpMethod = "POST")
    public CommonResponse<PageResult<FollowUpPlansSimpleVO>> cmsFollowUpPlanList(@RequestBody FollowUpPlansCmsDTO followUpPlansCmsDTO) {

        return followupServiceApi.cmsFollowUpPlanList(followUpPlansCmsDTO);
    }

    /**
     * CMS随访列表接口（新）
     * 全病程5.3新增，代替原详情接口
     * @param followUpPlansCmsDTO
     * @return
     */
    @PostMapping("/list/cms-new")
    @ApiOperation(value = "CMS-随访列表接口", httpMethod = "POST")
    public CommonResponse<PageResult<FollowUpPlansSimpleVO>> cmsFollowUpPlanListNew(@RequestBody FollowUpPlansCmsDTO followUpPlansCmsDTO) {
        return followupServiceApi.cmsFollowUpPlanListNew(followUpPlansCmsDTO);
    }

    @PostMapping("/upload/batch")
    public ResponseEntity<List<String>> uploadWithFiles(@RequestParam("type") Integer type, @RequestParam("file") MultipartFile[] file, @RequestParam("ucPatientId") String ucPatientId) throws BusinessException {
        List<String> urlStringList = fileService.uploadWithFilesAndParam(type, file, ucPatientId, null);
        return ResponseEntity.ok(urlStringList);
    }

    /**
     * cms随访计划图片量表上传
     */
    @PostMapping("/picture/survey/saveOrUpdate")
    public Result<Void> saveOrUpdatePictureSurvey(@RequestBody PictureSurveySendDTO dto) throws BusinessException {
        log.info("cms随访计划图片量表上传:{}", dto);
        surveyService.saveOrUpdatePictureSurvey(dto);
        return Result.success();
    }

    /**
     * cms随访计划图片量表上传
     */
    @PostMapping("/picture/chickList/save")
    public Result<Void> saveOrUpdatePictureChickList(@RequestBody PictureChecklistSendDTO dto) throws BusinessException {
        log.info("cms随访计划检查单图片上传:id{}-adPlanId:{}", dto.getId(), dto.getAdPlanId());
        checklistService.savePictureChecklist(dto);
        return Result.success();
    }

}
