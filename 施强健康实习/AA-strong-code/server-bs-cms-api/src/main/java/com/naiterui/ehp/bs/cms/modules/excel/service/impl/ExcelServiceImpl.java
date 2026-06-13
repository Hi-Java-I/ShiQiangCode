package com.naiterui.ehp.bs.cms.modules.excel.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.ExportTaskMqMsg;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bs.cms.modules.excel.dto.ExportInfoDTO;
import com.naiterui.ehp.bs.cms.modules.excel.enums.ExcelStatusEnum;
import com.naiterui.ehp.bs.cms.modules.excel.factory.ExportStrategyFactory;
import com.naiterui.ehp.bs.cms.modules.excel.service.ExportStrategy;
import com.naiterui.ehp.bs.cms.modules.excel.vo.ExportTaskVO;
import com.naiterui.ehp.bs.cms.modules.excel.enums.ExcelBusinessEnum;
import com.naiterui.ehp.bs.cms.modules.excel.mapper.ExcelMapper;
import com.naiterui.ehp.bs.cms.modules.excel.model.FileDownloadRecords;
import com.naiterui.ehp.bs.cms.modules.excel.service.IExcelService;
import com.naiterui.ehp.bs.cms.modules.excel.vo.AsyncExcelInfoVO;
import com.naiterui.ehp.bs.cms.modules.excel.vo.AsyncExcelQueryVO;
import com.naiterui.ehp.bs.cms.modules.file.service.FileService;
import com.naiterui.ehp.bs.cms.modules.handle.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author: liuyi
 * @CreateTime: 2024-08-30
 * @Description: 异步导出excel
 * @Version: 1.0
 */
@Service
@Slf4j
public class ExcelServiceImpl implements IExcelService {

    @Resource
    private ExcelMapper excelMapper;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Value("${health.cms.async.export.topic}")
    private String asyncExcelTopic;

    @Value("${health.cms.async.export.tag}")
    private String asyncExcelTag;

    @Value("${cms.excel.save.expire}")
    private Integer day;

    @Resource
    private ExportStrategyFactory factory;

    @Resource
    private FileService fileService;

    private static final String regex = "https?://[^/]+/(.+)";
    private static final Pattern pattern = Pattern.compile(regex);


    @Override
    public PageResult<AsyncExcelInfoVO> getExcelTaskList(AsyncExcelQueryVO asyncExcelQueryVO) {
        Page<FileDownloadRecords> page = new Page<>(asyncExcelQueryVO.getPageNo(), asyncExcelQueryVO.getPageSize());
        LambdaQueryWrapper<FileDownloadRecords> queryWrapper = new LambdaQueryWrapper<FileDownloadRecords>()
                .eq(FileDownloadRecords::getCreatedId, asyncExcelQueryVO.getCreatedId())
                .eq(FileDownloadRecords::getDelFlag, 0)
                .orderByDesc(FileDownloadRecords::getCreatedAt);
        Page<FileDownloadRecords> fileDownloadRecordsPage = excelMapper.selectPage(page, queryWrapper);
        List<AsyncExcelInfoVO> asyncExcelInfoVOList = BeanUtil.copyToList(fileDownloadRecordsPage.getRecords(), AsyncExcelInfoVO.class);
        return new PageResult<>(asyncExcelInfoVOList, (int) fileDownloadRecordsPage.getTotal(), asyncExcelQueryVO.getPageSize(), asyncExcelQueryVO.getPageNo());
    }


    @Override
    public void submitAsyncExcelTask(ExportTaskVO exportTask) {
        log.info("submitAsyncExcelTask 提交异步导出表格任务入参：{}", exportTask);
        //新建任务
        String fileName = ExcelBusinessEnum.getBusinessNameByType(exportTask.getBusinessType());
        DateTime date = DateUtil.date();
        fileName = fileName + "导出" + (DateUtil.month(date)+1) + "月" + DateUtil.dayOfMonth(date) + "日";
        FileDownloadRecords fileDownloadRecords = new FileDownloadRecords()
                .setCreatedId(exportTask.getCreateId())
                .setCreatedBy(exportTask.getCreateBy())
                .setBusinessSource(exportTask.getBusinessType())
                .setFileName(fileName)
                .setTaskId(IdUtil.simpleUUID())
                .setDelFlag(0)
                .setStatus(ExcelStatusEnum.IN_PROGRESS.getCode());
        excelMapper.insert(fileDownloadRecords);
        //提交消息
        ExportTaskMqMsg taskMqMsg = ExportTaskMqMsg.builder()
                .taskId(fileDownloadRecords.getTaskId())
                .businessType(exportTask.getBusinessType())
                .build();
        taskMqMsg.setContent(JSONUtil.toJsonStr(exportTask.getRequestParam()));
        log.info("ExportTaskMqMsg:{}", JSON.toJSONString(taskMqMsg));
        mqMessageHandler.sendMsg(asyncExcelTopic, asyncExcelTag, taskMqMsg);
    }

    @Override
    public void executeExportTask(ExportTaskMqMsg exportTaskMqMsg) {
        log.info("executeExportTask 执行异步导出表格任务入参：{}", exportTaskMqMsg);
        FileDownloadRecords fileDownloadRecords = excelMapper.selectOne(new LambdaQueryWrapper<FileDownloadRecords>().eq(FileDownloadRecords::getTaskId, exportTaskMqMsg.getTaskId())
                .eq(FileDownloadRecords::getDelFlag, 0));
        ExportStrategy strategy = factory.getStrategy(exportTaskMqMsg.getBusinessType());
        ExportInfoDTO exportInfoDTO = strategy.executeQueryAndConvert(exportTaskMqMsg.getContent());
        if (exportInfoDTO.getCode() != 0) {
            fileDownloadRecords.setErrorMessage(exportInfoDTO.getErrorMsg())
                    .setStatus(ExcelStatusEnum.FAILED.getCode());
        } else {
            fileDownloadRecords.setFileStoragePath(exportInfoDTO.getUrl())
                    .setStatus(ExcelStatusEnum.COMPLETED.getCode())
                    .setExpirationTime(DateUtil.offsetDay(DateUtil.date(), day));
        }
        excelMapper.updateById(fileDownloadRecords);
    }

    /**
     * 定期删除excel
     */
    @Override
    public void deleteExcel() {
        LambdaQueryWrapper<FileDownloadRecords> wrapper = new LambdaQueryWrapper<FileDownloadRecords>().eq(FileDownloadRecords::getDelFlag, 0)
                .eq(FileDownloadRecords::getStatus, 1)
                .lt(FileDownloadRecords::getExpirationTime, DateUtil.today());
        List<FileDownloadRecords> fileDownloadRecords = excelMapper.selectList(wrapper);
        if (CollUtil.isEmpty(fileDownloadRecords)) {
            return;
        }
        Set<Long> ids = Sets.newHashSetWithExpectedSize(8);
        fileDownloadRecords.forEach(item -> {
            ids.add(item.getId());
            String fileStoragePath = item.getFileStoragePath();
            Matcher matcher = pattern.matcher(fileStoragePath);
            if (matcher.find()) {
                String fileName = matcher.group(1);
                fileService.deleteFile(fileName);
            }
        });
        excelMapper.updateStatusByIds(ids);
    }
}
