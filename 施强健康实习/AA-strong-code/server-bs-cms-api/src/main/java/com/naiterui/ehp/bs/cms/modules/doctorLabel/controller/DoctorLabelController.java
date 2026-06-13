package com.naiterui.ehp.bs.cms.modules.doctorLabel.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.enums.LabelEnum;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.entity.DlDoctorLabelImportEntity;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.request.*;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.service.DoctorLabelService;
import com.naiterui.ehp.bs.cms.modules.doctorLabel.vo.*;
import com.naiterui.ehp.bs.cms.modules.represent.vo.RepresentBindDoctorVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * @author liping
 * @since 2022/1/11
 */
@Slf4j
@Api(tags = "医生标签相关接口")
@RestController
@RequestMapping("doctor/label")
public class DoctorLabelController {

    @Autowired
    private DoctorLabelService doctorLabelService;

    @ApiOperation("系统标签/自定义标签分页查询接口")
    @GetMapping("/queryLabelPage")
    public ResponseEntity<PageVO<LabelVO>> queryLabelPage(QueryLabelPageRequest request) {
        PageVO<LabelVO> pageVO = doctorLabelService.queryLabelPage(request);
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("查询标签信息接口")
    @GetMapping("/queryLabel")
    public ResponseEntity<LabelDefInfoVO> queryLabel(LabelBaseRequest request) {
        LabelDefInfoVO labelInfo = doctorLabelService.queryLabel(request);
        return ResponseEntity.ok(labelInfo);
    }

    @ApiOperation("新增自定义标签接口")
    @PostMapping("/addLabel")
    @PreAuthorize("hasPermission(authenticated,'label:save')")
    public ResponseEntity<Void> addLabel(@RequestBody LabelAddRequest request) throws BusinessException {
        doctorLabelService.addLabel(request);
        return ResponseEntity.ok();
    }

    @ApiOperation("编辑系统标签/自定义标签接口")
    @PostMapping("/editLabel")
    @PreAuthorize("hasPermission(authenticated,'label:save')")
    public ResponseEntity<Void> editLabel(@RequestBody LabelEditRequest request) throws BusinessException {
        doctorLabelService.editLabel(request);
        return ResponseEntity.ok();
    }

    @ApiOperation("删除系统标签/自定义标签接口")
    @PostMapping("/delLabel")
    @PreAuthorize("hasPermission(authenticated,'label:delete')")
    public ResponseEntity<Void> delLabel(LabelBaseRequest request) throws BusinessException {
        doctorLabelService.delLabel(request);
        return ResponseEntity.ok();
    }

    @ApiOperation("标签详情信息接口")
    @GetMapping("/labelDetail")
    public ResponseEntity<LabelVO> labelDetail(LabelBaseRequest request) {
        LabelVO labelDetail = doctorLabelService.labelDetail(request);
        return ResponseEntity.ok(labelDetail);
    }

    @ApiOperation("标签详情-医生列表分页查询接口")
    @PostMapping("/queryDoctorLabelPage")
    public ResponseEntity<PageVO<DoctorInfoVO>> queryDoctorLabelPage(@RequestBody QueryDoctorLabelPageRequest request) {
        PageVO<DoctorInfoVO> pageVO = doctorLabelService.queryDoctorLabelPage(request);
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("系统标签/自定义标签更新记录查询接口")
    @GetMapping("/queryDoctorLabelHistoryPage")
    public ResponseEntity<PageVO<LabelRecordVO>> queryDoctorLabelHistoryPage(QueryDoctorLabelHistoryRequest request) {
        PageVO<LabelRecordVO> labelRecordList = doctorLabelService.queryDoctorLabelHistoryPage(request);
        return ResponseEntity.ok(labelRecordList);
    }

    @ApiOperation("自定义标签批量新增医生接口")
    @PostMapping("/batchAddDoctor")
    @PreAuthorize("hasPermission(authenticated,'doctorlabel:add')")
    public ResponseEntity<Void> batchAddDoctor(@RequestBody DoctorLabelRequest request) {
        doctorLabelService.batchAddDoctor(request);
        return ResponseEntity.ok();
    }

    @ApiOperation("自定义标签根据id搜索医生接口")
    @GetMapping("/queryDoctorById")
    public ResponseEntity<DoctorInfoVO> queryDoctorById(QueryDoctorRequest request) {
        DoctorInfoVO doctor = doctorLabelService.queryDoctorById(request);
        return ResponseEntity.ok(doctor);
    }

    @ApiOperation("自定义标签批量删除医生接口")
    @PostMapping("/batchDelDoctor")
    @PreAuthorize("hasPermission(authenticated,'doctorlabel:delete')")
    public ResponseEntity<Void> batchDelDoctor(@RequestBody DoctorLabelRequest request) {
        doctorLabelService.batchDelDoctor(request);
        return ResponseEntity.ok();
    }

    @ApiOperation("尾部/腰部/头部/名医医生标签数据")
    @PostMapping("/startLabelSalesMonth")
    public ResponseEntity<Void> startLabelSalesMonth(String param) {
        LabelJobRequest labelJobRequest = new LabelJobRequest();
        labelJobRequest.setLabelType(LabelEnum.LabelTypeEnum.MONTH.getLabelType());
        labelJobRequest.setStatDateTime(getLocalDate(param));
        labelJobRequest.setTableNameType(LabelEnum.LabelTableTypeEnum.DL_DOCTOR_SALES.getTableNameType());
        labelJobRequest.setLabelName("尾部/腰部/头部/名医医生标签");
        doctorLabelService.startProcessLabel(labelJobRequest);
        return ResponseEntity.ok();
    }

    @ApiOperation("跑方率高医生")
    @PostMapping("/startLabelConRateMonth")
    public ResponseEntity<Void> startLabelConRateMonth(String param) {
        LabelJobRequest labelJobRequest = new LabelJobRequest();
        labelJobRequest.setLabelType(LabelEnum.LabelTypeEnum.MONTH.getLabelType());
        labelJobRequest.setStatDateTime(getLocalDate(param));
        labelJobRequest.setTableNameType(LabelEnum.LabelTableTypeEnum.DL_DOCTOR_CON_RATE.getTableNameType());
        labelJobRequest.setLabelName(LabelEnum.DoctorLabelEnum.CONVERSION.getMsg());
        doctorLabelService.startProcessLabel(labelJobRequest);
        return ResponseEntity.ok();
    }

    @ApiOperation("不活跃医生")
    @PostMapping("/startLabelInactiveDay")
    public ResponseEntity<Void> startLabelInactiveDay(String param) {
        LabelJobRequest request = new LabelJobRequest();
        request.setLabelType(LabelEnum.LabelTypeEnum.TODAY.getLabelType());
        request.setStatDateTime(getLocalDate(param));
        request.setTableNameType(LabelEnum.LabelTableTypeEnum.DL_INACTIVE_DOCTOR.getTableNameType());
        request.setLabelName(LabelEnum.DoctorLabelEnum.INACTIVE.getMsg());
        doctorLabelService.startProcessLabel(request);
        return ResponseEntity.ok();
    }

    @ApiOperation("需召回医生")
    @PostMapping("/startLabelRecallDay")
    public ResponseEntity<Void> startLabelRecallDay(String param) {
        LabelJobRequest request = new LabelJobRequest();
        request.setLabelType(LabelEnum.LabelTypeEnum.TODAY.getLabelType());
        request.setStatDateTime(getLocalDate(param));
        request.setTableNameType(LabelEnum.LabelTableTypeEnum.DL_NEED_RECALL_DOCTOR.getTableNameType());
        request.setLabelName(LabelEnum.DoctorLabelEnum.RECALL.getMsg());
        doctorLabelService.startProcessLabel(request);
        return ResponseEntity.ok();
    }

    @ApiOperation("枪手医生")
    @PostMapping("/startLabelGunnerMonth")
    public ResponseEntity<Void> startLabelGunnerMonth(String param) {
        LabelJobRequest request = new LabelJobRequest();
        request.setLabelType(LabelEnum.LabelTypeEnum.MONTH.getLabelType());
        request.setStatDateTime(getLocalDate(param));
        request.setTableNameType(LabelEnum.LabelTableTypeEnum.DL_DOCTOR_UNIT_PRICE.getTableNameType());
        request.setLabelName(LabelEnum.DoctorLabelEnum.GUNNER.getMsg());
        doctorLabelService.startProcessLabel(request);
        return ResponseEntity.ok();
    }

    private LocalDateTime getLocalDate(String dateString) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = null;
        try {
            date = simpleDateFormat.parse(dateString);
        } catch (ParseException e) {
            log.error("日期类型转换异常，dateString={}", dateString);
            throw new RuntimeException("日期类型转换异常，dateString={}" + dateString);
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }


    @PostMapping("/checkLabelExcel")
    @ApiOperation("校验导入文件")
    public ResponseEntity<List<LabelImportVO>> checkLabelExcel(@NotNull(message = "上传文件不能为null") MultipartFile file, @NotEmpty(message = "labelId不能为null") String labelId) throws BusinessException {
        return ResponseEntity.ok(doctorLabelService.checkLabelExcel(file, labelId));
    }

    @PostMapping("/importLabelResult")
    @ApiOperation("导入文件记录")
    public ResponseEntity<List<DlDoctorLabelImportEntity>> importLabelResult(@NotEmpty(message = "excelBatchId不能为null") String excelBatchId, @NotEmpty(message = "labelId不能为null") String labelId) {
        return ResponseEntity.ok(doctorLabelService.importLabelResult(excelBatchId, labelId));
    }

}
