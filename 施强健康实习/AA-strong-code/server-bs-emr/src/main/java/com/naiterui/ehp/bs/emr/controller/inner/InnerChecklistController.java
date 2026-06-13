package com.naiterui.ehp.bs.emr.controller.inner;

import com.drstrong.health.common.dto.checklist.ChecklistClinicalDTO;
import com.drstrong.health.common.dto.checklist.SendChecklistDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.checklist.ChecklistSimpleVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.emr.dto.PictureChecklistSendDTO;
import com.naiterui.ehp.bs.emr.service.IChecklistService;
import com.naiterui.ehp.bs.emr.vo.checklist.ChecklistVO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


@Slf4j
@Validated
@RestController
@RequestMapping("/inner/checklist")
public class InnerChecklistController {

    @Resource
    private IChecklistService checklistService;

    /**
     * 线下上传检查单
     *
     * @param checklistClinicalDTO
     * @return {@link CommonResponse <Long>}
     * @author cf
     * @date 2021/12/10 16:22
     */
    @PostMapping("/offlineUploadChecklistFile")
    @ApiOperation(value = "线下上传检查单", httpMethod = "POST")
    public ResponseVO<Boolean> offlineUploadChecklistFile(@RequestBody ChecklistClinicalDTO checklistClinicalDTO) {
        log.info("线下上传检查单内部接口:{}", checklistClinicalDTO);
        return PublicService.returnResponseVO(checklistService.offlineUploadChecklistFile(checklistClinicalDTO));
    }

    @PostMapping("/offline/upload")
    @ApiOperation(value = "线下上传检查单", httpMethod = "POST")
    public ResponseVO<ChecklistClinicalDTO> offlineUploadChecklistFileWithGet(@RequestBody ChecklistClinicalDTO checklistClinicalDTO) {
        log.info("线下上传检查单内部接口:{}", checklistClinicalDTO);
        return PublicService.returnResponseVO(checklistService.offlineUploadChecklistFileWithGet(checklistClinicalDTO));
    }

    /**
     * 获取处方检查单信息
     *
     * @param serialNumber
     * @return {@link CommonResponse <Long>}
     * @author cf
     * @date 2021/12/10 16:22
     */
    @GetMapping("/getPresChecklist")
    @ApiOperation(value = "获取处方检查单信息", httpMethod = "GET")
    public ResponseVO<List<ChecklistSimpleVO>> getCheckListInfoByPresSerialNumber(@RequestParam("serialNumber") String serialNumber) {
        return PublicService.returnResponseVO(checklistService.getCheckListInfoByPresSerialNumber(serialNumber));
    }

    /**
     * 获取处方检查单信息
     *
     * @param serialNumber
     * @return {@link CommonResponse <Long>}
     * @author cf
     * @date 2021/12/10 16:22
     */
    @GetMapping("/getPresChecklistBySerialNumbers")
    @ApiOperation(value = "批量获取处方检查单信息", httpMethod = "GET")
    public ResponseVO<List<ChecklistSimpleVO>> getCheckListInfoByPresSerialNumber(@RequestParam("serialNumber") List <String> serialNumber) {
        return PublicService.returnResponseVO(checklistService.getCheckListInfoByPresSerialNumbers(serialNumber));
    }

    /**
     * 获取处方检查单信息
     *
     * @param patientId
     * @param beginTime
     * @param endTime
     * @return {@link CommonResponse <Long>}
     * @author cf
     * @date 2023/4/19
     */
    @GetMapping("/getAllCheckListInfoBetween")
    @ApiOperation(value = "批量获取处方检查单信息 时间判断", httpMethod = "GET")
    public ResponseVO<List<ChecklistSimpleVO>> getAllCheckListInfoBetween(@RequestParam("patientId")Long patientId,
                                                                          @RequestParam(value = "beginTime",required = false)Long beginTime,
                                                                          @RequestParam(value = "endTime" ,required = false)Long endTime) {
        return PublicService.returnResponseVO(checklistService.getAllCheckListInfoBetween(patientId, beginTime, endTime));
    }


    /**
     * 检查单上传状态
     *
     * @param  serialNumber
     * @return
     */
    @GetMapping("/getCheckListIfUpload")
    public ResponseVO<Integer> getCheckListIfUpload(@RequestParam("serialNumber") String serialNumber) {
        return PublicService.returnResponseVO(checklistService.getCheckListIfUpload(serialNumber));
    }
    /**
     * 检查单上传未填写数据
     *
     * @param  checkId
     * @return
     */
    @GetMapping("/getCheckInfo")
    public ResponseVO<Boolean> getCheckInfo(@RequestParam("checkId") Long checkId) {
        return PublicService.returnResponseVO(checklistService.getCheckInfo(checkId));
    }
    /**
     * 获取检查单、表单数量控制按钮状态
     *
     * @param recomIds
     * @param recommendType
     * @return
     */
    @GetMapping("/getCheckListCount")
    public ResponseVO<List<ChecklistVO>> getCheckListCount(@RequestParam("recomIds") List<Long> recomIds, @RequestParam("recommendType") Integer recommendType) {
        return PublicService.returnResponseVO(checklistService.getChecklistCount(recomIds, recommendType));
    }


    @GetMapping("/remove")
    public ResponseVO<Void> removeChecklistInfo(@RequestParam("presOfflineId") Long presOfflineId) throws BusinessException {
        log.info("清除线下处方关联的检查单 presOfflineId：{}", presOfflineId);
        checklistService.removeCheckList(presOfflineId);
        return PublicService.returnResponseVO();
    }

    /**
     * 给患者发送上传检查单提醒
     */
    @PostMapping("/sendChecklistMessage/admin")
    @ApiOperation(value = "发送检查单入口", httpMethod = "POST")
    public Result<Long> sendChecklistMessageByAdmin(@RequestParam(value = "serialNumber", required = false) String serialNumber,
                                                    @RequestParam(value = "groupId", required = false) Long groupId,
                                                    @RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                                    @RequestParam(value = "ucDoctorName", required = false) String ucDoctorName,
                                                    @RequestParam(value = "ucPatientName", required = false) String ucPatientName,
                                                    @RequestParam(value = "ucPatientId", required = false) Long ucPatientId
    ) throws BusinessException {
        log.info("serialNumber:{},groupId:{},ucDoctorName:{},ucPatientName:{},ucPatientId:{}", serialNumber, groupId, ucDoctorName, ucPatientName, ucPatientId);
        Long checklistId = checklistService.sendChecklistMessageByAdmin(serialNumber, groupId, ucDoctorName, ucPatientName, ucPatientId, ucDoctorId);
        return Result.success(checklistId);
    }

    @PostMapping("/checklist/send")
    @ApiOperation(value = "发送检查单", httpMethod = "POST")
    public Result<Long> checklistSend(@RequestBody SendChecklistDTO dto) throws BusinessException {
        log.info("发送检查单 /inner/checklist/checklist/send SendChecklistDTO:{}", dto);
        Long checklistId = checklistService.checklistSend(dto);
        return Result.success(checklistId);
    }

    /**
     * 检查单详情
     * @param checklistId
     * @return
     */
    @ApiOperation(value = "医生检查单详情")
    @ApiImplicitParams({ @ApiImplicitParam(name = "checklistId", value = "检查单记录Id", required = true, dataType = "string", paramType = "query")})
    @GetMapping("/checklistDetail")
    public ResponseVO<ChecklistVO> checklistDetail(@RequestParam("checklistId") Long checklistId) {
        log.info("检查单详情，检查记录Id:{}",checklistId);
        ChecklistVO checklistVO = checklistService.checklistDetail(checklistId,false);
        return PublicService.returnResponseVO(checklistVO);
    }

    /**
     * cms增加检查单图片
     */
    @PostMapping("cms/save/picture")
    @ApiOperation(value = "cms增加检查单图片", httpMethod = "POST")
    public CommonResponse<Void> saveChecklistPicture(@RequestBody PictureChecklistSendDTO checklistSendDTO) throws BusinessException {
        checklistService.saveChecklistPicture(checklistSendDTO);
        return CommonResponse.success();
    }

    /**
     * 上传病情咨询检查单
     */
    @PostMapping("/upload/medicalConsultation")
    @ApiOperation(value = "上传病情咨询检查单", httpMethod = "POST")
    public Result<ChecklistSimpleVO> uploadMedicalConsultationChecklist(@RequestBody ChecklistClinicalDTO dto) {
        return Result.success(checklistService.uploadMedicalConsultationChecklist(dto));
    }
}
