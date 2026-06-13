package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.dto.ExcellentCaseDeleteDTO;
import com.drstrong.health.assistant.model.dto.ExcellentCaseListDTO;
import com.drstrong.health.assistant.model.dto.ExcellentCaseUpdateDTO;
import com.drstrong.health.assistant.model.dto.ExcellentCaseUploadDTO;
import com.drstrong.health.assistant.model.response.ExcellentCaseVO;
import com.drstrong.health.assistant.model.response.excellentCase.CheckExcellentCaseUploadVO;
import com.drstrong.health.assistant.service.IWorkOrderExcellentCaseService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;

@Api(tags = "优秀案例")
@RestController
@RequestMapping("/workOrderExcellentCase")
public class WorkOrderExcellentCaseController {

    @Autowired
    private IWorkOrderExcellentCaseService workOrderExcellentCaseService;

    @PostMapping("/uploadAndCheck")
    @ApiOperation(value = "优秀案例上传解析校验接口")
    public Result<CheckExcellentCaseUploadVO> excellentCaseUploadAndCheck(@NotNull(message = "上传文件不能为null") MultipartFile file) {

        return Result.success(workOrderExcellentCaseService.excellentCaseUploadAndCheck(file));
    }

    @PostMapping("/save")
    @ApiOperation(value = "保存优秀案例-通过文件")
    public Result<CheckExcellentCaseUploadVO> excellentCaseSave(@NotNull(message = "上传文件不能为null") MultipartFile file) {

        return Result.success(workOrderExcellentCaseService.excellentCaseSave(file, null));
    }

    @PostMapping("/saveByList")
    @ApiOperation(value = "保存优秀案例-通过参数")
    public Result<CheckExcellentCaseUploadVO> excellentCaseSave(@RequestBody List<ExcellentCaseUploadDTO> uploadDTOS) {

        return Result.success(workOrderExcellentCaseService.excellentCaseSave(null, uploadDTOS));
    }

    @GetMapping("/detail")
    @ApiOperation(value = "查询优秀案例详情")
    public Result<ExcellentCaseVO> excellentCaseDetail(@RequestParam("excellentCaseId") Long excellentCaseId) {

        return Result.success(workOrderExcellentCaseService.excellentCaseDetail(excellentCaseId));
    }

    @PostMapping("/list")
    @ApiOperation(value = "优秀案例列表搜索")
    public Result<PageResult<ExcellentCaseVO>> excellentCaseList(@RequestBody ExcellentCaseListDTO excellentCaseListDTO) {

        return Result.success(workOrderExcellentCaseService.excellentCaseList(excellentCaseListDTO));
    }

    @PostMapping("/delete")
    @ApiOperation(value = "删除优秀案例")
    public Result<Long> excellentCaseDelete(@RequestBody @Valid ExcellentCaseDeleteDTO deleteDTO) {

        return Result.success(workOrderExcellentCaseService.excellentCaseDelete(deleteDTO));
    }

    @PostMapping("/update")
    @ApiOperation(value = "编辑优秀案例")
    public Result<Long> excellentCaseUpdate(@RequestBody @Valid ExcellentCaseUpdateDTO updateDTO) {

        return Result.success(workOrderExcellentCaseService.excellentCaseUpdate(updateDTO));
    }

    @PostMapping("/export")
    @ApiOperation(value = "优秀案例导出")
    public void excellentCaseExport(@RequestBody ExcellentCaseListDTO excellentCaseListDTO, HttpServletResponse response) throws IOException {

        workOrderExcellentCaseService.excellentCaseExport(excellentCaseListDTO, response);
    }

    @PostMapping("/exportTemplate")
    @ApiOperation(value = "优秀案例模版导出")
    public void excellentCaseTemplateExport(HttpServletResponse response) throws IOException {

        workOrderExcellentCaseService.excellentCaseTemplateExport(response);
    }
}
