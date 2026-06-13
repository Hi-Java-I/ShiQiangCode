package com.naiterui.ehp.bs.emr.controller.checklist;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.emr.dto.ChecklistDTO;
import com.naiterui.ehp.bs.emr.dto.ChecklistListDTO;
import com.naiterui.ehp.bs.emr.dto.UploadChecklistDTO;
import com.naiterui.ehp.bs.emr.service.IChecklistService;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistCommonVO;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistListVO;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistRemindUploadParam;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.HealthArchivesParam;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 检查单主表 前端控制器
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@RestController
@RequestMapping("/checklist")
@Slf4j
@Api(tags = "检查单 API")
public class ChecklistController {



    @Autowired
    private IChecklistService checklistService;

    /**
     *  检查单录入初始化
     *
     * @param
     *
     * @return
     *
     * @Author cf
     * @since 1.0.0
     */
    @ApiOperation(value = "医助检查单 详情 ")
    @GetMapping("/checklistItemInit")
    @ApiImplicitParams({ @ApiImplicitParam(name = "checklistId", value = "检查单记录Id", required = true, dataType = "string", paramType = "query")})
    public ResponseVO<ChecklistVO> checklistItemInit(Long checklistId) {
        ChecklistVO checklistVO = checklistService.checklistItemInit(checklistId);
        return PublicService.returnResponseVO(checklistVO);
    }



    @ApiOperation(value = "医助检查表单 轮播图")
    @ApiImplicitParams({ @ApiImplicitParam(name = "checklistId", value = "检查单记录Id", required = true, dataType = "string", paramType = "query")})
    @GetMapping("/banner")
    public ResponseVO<List<String>> banner(Long checklistId) {
        log.info("检查记录Id:{}",checklistId);
        List<String> list = checklistService.banner(checklistId, null);
        return PublicService.returnResponseVO(list);
    }


    /**
     * 检查单详情
     * @param checklistId
     * @return
     */
    @ApiOperation(value = "医生检查单详情")
    @ApiImplicitParams({ @ApiImplicitParam(name = "checklistId", value = "检查单记录Id", required = true, dataType = "string", paramType = "query")})
    @GetMapping("/checklistDetail")
    public CommonResponse<ChecklistVO> checklistDetail(@RequestParam("checklistId") Long checklistId) {
        log.info("检查单详情，检查记录Id:{}",checklistId);
        ChecklistVO checklistVO = checklistService.checklistDetail(checklistId,false);
        return CommonResponse.success(checklistVO);
    }


    /**
     *  检查单录入
     *
     * @param checklistDTO
     *
     * @return
     *
     * @Author cf
     * @since 1.0.0
     */
    @ApiOperation(value = "检查表单 录入",httpMethod = "POST")
    @PostMapping("/checklistItemFill")
    public ResponseVO<Void> checklistItemFill(@RequestBody ChecklistDTO checklistDTO) throws BusinessException {
        log.info("检查表单录入参数,checklistDTO:{}", checklistDTO);
        checklistService.checklistItemFill(checklistDTO);
        return PublicService.returnResponseVO();
    }

    /**
     *  根据患者id 及处方Id获取检查单列表
     *
     * @param recommendNo
     *
     * @return
     *
     * @Author cf
     * @since 1.0.0
     */
    @ApiOperation(value = "医生端处方Id获取检查单列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "recommendNo", value = "处方笺", required = true, dataType = "string", paramType = "query")})
    @GetMapping("/checklistByRecommendId")
    public ResponseVO<List<ChecklistVO>> checklistByRecommendId(@RequestParam String  recommendNo) {
        log.info("根据患者id 及处方笺获取检查单列表,recommendNo:{}", recommendNo);
        List<ChecklistVO> list=checklistService.checklistByRecommendNo(recommendNo, 3);
        return PublicService.returnResponseVO(list);
    }

    @ApiOperation(value = "销售端根据处方no获取检查单列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "recommendNo", value = "处方笺", required = true, dataType = "string", paramType = "query")})
    @GetMapping("/standard/checklistByRecommendId")
    public Result<List<ChecklistVO>> getChecklistByRecommendId(@RequestParam String  recommendNo) {
        log.info("根据处方笺获取检查单列表standard,recommendNo:{}", recommendNo);
        List<ChecklistVO> list = checklistService.checklistByRecommendNo(recommendNo, 3);
        return Result.success(list);
    }

    /**
     *  医助检查单列表
     *
     * @param checklistListDTO
     * @return
     *
     * @Author cf
     * @since 1.0.0
     */
    @ApiOperation(value = "医助代办检查单列表")
    @PostMapping("/checklistList")
    public ResponseVO<PageResult<ChecklistListVO>> checklistList(@RequestBody ChecklistListDTO checklistListDTO) throws BusinessException {
        log.info("医助检查单列表,checklistListDTO:{}",checklistListDTO);
        PageResult<ChecklistListVO> list=checklistService.checklistList(checklistListDTO);
        return PublicService.returnResponseVO(list);
    }

    /**
     * new
     * 检查单分页列表
     *
     * @author zws
     */
    @ApiOperation(value = "检查单分页列表")
    @PostMapping("/page/list")
    public CommonResponse<PageResult<ChecklistCommonVO>> getChecklistPage(@RequestBody HealthArchivesParam param) {
        log.info("检查单分页列表,HealthArchivesParam:{}", param);
        return CommonResponse.success(checklistService.getChecklistPage(param));
    }

    /**
     * 给患者发送上传检查单提醒
     *
     * @param serialNumber
     * @return {@link CommonResponse <Long>}
     * @author cf
     * @date 2021/12/10 16:22
     */
    @PostMapping("/sendChecklistMessage")
    @ApiOperation(value = "发送检查单入口", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "serialNumber", value = "处方笺", required = false, dataType = "string", paramType = "form"),
            @ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "string", paramType = "form")

    })
    public ResponseVO<Long> sendChecklistMessage(@RequestParam(value = "serialNumber",required = false)String serialNumber,
                                                 @RequestParam(value = "groupId",required = false)Long groupId,
                                                 @RequestParam(value = "ucDoctorId",required = false)Long ucDoctorId,
                                                 @RequestParam(value = "ucDoctorName",required = false)String ucDoctorName,
                                                 @RequestParam(value = "ucPatientName",required = false)String ucPatientName,
                                                 @RequestParam(value = "ucPatientId",required = false)Long ucPatientId
    ) throws BusinessException {
        log.info("serialNumber:{},groupId:{},ucDoctorName:{},ucPatientName:{},ucPatientId:{}",serialNumber,groupId,ucDoctorName,ucPatientName,ucPatientId);
        Long checklistId = checklistService.sendChecklistMessage(serialNumber, groupId,ucDoctorName,ucPatientName,ucPatientId,ucDoctorId);
        return  PublicService.returnResponseVO(checklistId) ;
    }

    /**
     * 线上上传检查单
     *
     * @param checklistId
     * @param urls
     * @return {@link CommonResponse <Long>}
     * @author cf
     * @date 2021/12/10 16:22
     */
    @PostMapping("/onlineUploadChecklistFile")
    @ApiOperation(value = "线上上传检查单", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "检查单记录id", value = "checklistId", required = true, dataType = "string", paramType = "form"),
            @ApiImplicitParam(name = "urls", value = "文件地址，多个,分隔", required = true, dataType = "string", paramType = "form"),
            @ApiImplicitParam(name = "type", value = "上传人类型  1 患者 2 医生", required = true, dataType = "string", paramType = "form"),
            @ApiImplicitParam(name = "groupId", value = "群聊id", required = true, dataType = "string", paramType = "form"),
            @ApiImplicitParam(name = "groupType", value = "群聊类型,私聊群为2", required = false, dataType = "Integer", paramType = "form")})
    public ResponseVO<Void> onlineUploadChecklistFile(@RequestParam(value = "checklistId",required = false) Long checklistId,
                                                    @RequestParam(value = "urls",required = false) String urls,
                                                          @RequestParam(value = "type",required = false) Integer type,
                                                                  @RequestParam(value = "groupId",required = false) Long groupId,
                                                      @RequestParam(value = "groupType",required = false) Integer groupType
    ) throws BusinessException {
        log.info("开始上传线上检查单 checklistId:{}, urls:{}, type:{}, groupId:{}, groupType:{}", checklistId, urls, type, groupId, groupType);
        checklistService.onlineUploadChecklistFile(checklistId,urls,type,groupId,groupType);
        return PublicService.returnResponseVO();
    }

    /**
     * 检查单提醒发送后上传
     */
    @PostMapping("/remind/after/upload")
    @ApiOperation(value = "检查单提醒发送后上传", httpMethod = "POST")
    public ResponseVO<Void> checklistRemindAfterUpload(@Validated @RequestBody ChecklistRemindUploadParam checklistRemindUploadParam) {
        log.info("检查单提醒发送后上传 checklistRemindUploadParam:{}", checklistRemindUploadParam);
        checklistService.checklistRemindAfterUpload(checklistRemindUploadParam);
        return PublicService.returnResponseVO();
    }

    /**
     * 上传检查单
     * @param dto
     * @return
     * @throws BusinessException
     */
    @PostMapping("/uploadChecklistFile")
    @ApiOperation(value = "上传检查单", httpMethod = "POST")
    public CommonResponse<Void> bdUploadChecklistFile(@RequestBody UploadChecklistDTO dto) throws BusinessException {
        log.info("bd上传检查单 urls:{}, groupId:{}", dto.getUrls(),  dto.getGroupId());
        checklistService.uploadChecklistFile(dto);
        return CommonResponse.success();
    }

    /**
     * 检查单上传邀请消息
     * @param dto
     * @return
     * @throws BusinessException
     */
    @PostMapping("/checklistUploadInviteMessage")
    @ApiOperation(value = "检查单上传邀请消息", httpMethod = "POST")
    public CommonResponse<Void> checklistUploadInviteMessage(@RequestBody @Valid UploadChecklistDTO dto) throws BusinessException {
        checklistService.checklistUploadInviteMessage(dto);
        return CommonResponse.success();
    }

}
