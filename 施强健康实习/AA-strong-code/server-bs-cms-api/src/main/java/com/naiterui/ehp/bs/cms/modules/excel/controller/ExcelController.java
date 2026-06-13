package com.naiterui.ehp.bs.cms.modules.excel.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.cms.modules.excel.enums.ExcelBusinessEnum;
import com.naiterui.ehp.bs.cms.modules.excel.service.IExcelService;
import com.naiterui.ehp.bs.cms.modules.excel.vo.AsyncExcelInfoVO;
import com.naiterui.ehp.bs.cms.modules.excel.vo.AsyncExcelQueryVO;
import com.naiterui.ehp.bs.cms.modules.excel.vo.ExportTaskVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author yliu
 */
@RestController
@RequestMapping("/asyncExcel/")
@Slf4j
public class ExcelController {

    @Resource
    private IExcelService excelService;

    private static final String regex = "-(\\d+)";
    private static final Pattern pattern = Pattern.compile(regex);


    /**
     * 获取异步导出任务列表
     *
     * @param asyncExcelQueryVO
     * @return
     */
    @PostMapping("/getExcelTaskList")
    public Result<PageResult<AsyncExcelInfoVO>> getExcelTaskList(@RequestHeader("Token") String token,@RequestBody @Valid AsyncExcelQueryVO asyncExcelQueryVO) {
        log.info("getExcelTaskList token,{},request:{}", token, asyncExcelQueryVO);
        Matcher matcher = pattern.matcher(token);
        if (matcher.find()) {
            String userId = matcher.group(1);
            asyncExcelQueryVO.setCreatedId(Long.valueOf(userId));
        } else {
            return Result.failed("用户id获取失败");
        }
        PageResult<AsyncExcelInfoVO> excelTaskList = excelService.getExcelTaskList(asyncExcelQueryVO);
        return Result.success(excelTaskList);
    }


    /**
     * 提交异步导出任务
     *
     * @param exportTask
     * @return
     */
    @PostMapping("/submitAsyncExcelTask")
    @PreAuthorize("hasPermission(authenticated,'async:excel:submit:task')")
    public Result<String> submitAsyncExcelTask(@RequestBody @Valid ExportTaskVO exportTask) {
        log.info("submitAsyncExcelTask,request:{}",  exportTask);
        if (Objects.isNull(ExcelBusinessEnum.getBusinessNameByType(exportTask.getBusinessType()))) {
            return Result.failed("业务类型不存在");
        }
        exportTask.setCreateId(UserUtil.getUserId());
        excelService.submitAsyncExcelTask(exportTask);
        return Result.success("任务提交成功");
    }
}
