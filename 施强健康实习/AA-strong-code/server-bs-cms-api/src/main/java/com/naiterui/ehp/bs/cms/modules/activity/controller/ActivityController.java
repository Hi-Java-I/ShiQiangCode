package com.naiterui.ehp.bs.cms.modules.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityDataDTO;
import com.naiterui.ehp.bs.cms.modules.activity.dto.ActivityInfoDTO;
import com.naiterui.ehp.bs.cms.modules.activity.feign.IEmrFeignClient;
import com.naiterui.ehp.bs.cms.modules.activity.service.ActivityTemplateService;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityDataVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ActivityInfoVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.ChecklistVO;
import com.naiterui.ehp.bs.cms.modules.activity.vo.PrescriptionViewDataVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperDailyVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;


/**
 * 活动模板
 */
@Api(value = "活动", tags = {"活动相关接口"})
@RestController
@RequestMapping(value = "/recom/activity")
@Slf4j
public class ActivityController {

    @Autowired
    private ActivityTemplateService activityTemplateService;

    @Autowired
    private IEmrFeignClient emrFeignClient;

    @GetMapping("/getActivityInfoPage")
    @ApiOperation("活动模板详情-活动列表")
    @PreAuthorize("hasPermission(authenticated,'activity:list')")
    public ResponseEntity<PageResult<ActivityInfoVO>> getActivityInfoPage(ActivityInfoDTO activityInfoDTO) {
        return ResponseEntity.ok(activityTemplateService.getActivityInfoPage(activityInfoDTO));
    }


    @GetMapping("/checklistDetail")
    @ApiOperation("根据处方笺 获取检查单列表")
    public ResponseEntity<List<ChecklistVO>> checklistDetail(@RequestParam("serialNumber") String serialNumber) {
        log.info("serialNumber", serialNumber);
        List<ChecklistVO> checklistVOS = new ArrayList<>(10);
        List<ChecklistVO> checklist = emrFeignClient.checklistByRecommendId(serialNumber);
        if (CollectionUtils.isNotEmpty(checklist)) {
            //循环次数应该不会太多
            for (ChecklistVO datum : checklist) {
                ChecklistVO checklistVO = emrFeignClient.checklistDetail(datum.getId());
                if(checklistVO.getChecklistStatus() !=null && checklistVO.getChecklistStatus()==0){
                    continue;
                }
                checklistVOS.add(checklistVO);
            }
            checklistVOS = checklistVOS.stream().sorted(Comparator.comparing(ChecklistVO::getUploadTime).reversed()).collect(Collectors.toList());
        }
        return ResponseEntity.ok(checklistVOS);
    }

    @GetMapping("/detail/exportPrescriptViewData")
    @ApiOperation("处方临观-查看详情-导出")
    public void exportPrescriptViewData(ActivityInfoDTO activityDataDTO, PageParamsVO pageParamsVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        log.info("处方临观-查看详情-导出 activityDataDTO:{}", activityDataDTO);
        activityTemplateService.exportPrescriptViewData(activityDataDTO,pageParamsVO,request,response);

    }

    @GetMapping("/detail/exportActivityData")
    @ApiOperation("CMS-临观报表")
    public ResponseEntity<Page<ActivityDataVO>> activityData(ActivityDataDTO activityDataDTO)  {
        log.info("临观报表详情 activityDataDTO:{}", activityDataDTO);
        Page<ActivityDataVO> dataVOPage = activityTemplateService.activityData(activityDataDTO);
        return ResponseEntity.ok(dataVOPage);
    }
}