package com.naiterui.ehp.bs.cms.modules.recommend.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IPrescriptionRecomHistoryService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.PrescriptionRecomHistoryVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.PrescriptionRecomQueryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Api(tags = "推荐方修改日志")
@RestController
@RequestMapping("cms/prescription/recom")
public class PrescriptionRecomHistoryController {

    @Autowired
    private IPrescriptionRecomHistoryService prescriptionRecomHistoryService;

    @ApiOperation("推荐方模板修改记录")
    @SysLog("推荐方模板修改记录")
    @GetMapping("/historyList")
    @PreAuthorize("hasPermission(authenticated,'prescription:recom:history:list')")
    public ResponseEntity<PageVO<PrescriptionRecomHistoryVO>> getPrescriptionRecomHistory(PageParamsVO pageParamsVO, @Validated PrescriptionRecomQueryVO queryVO) throws BusinessException {
        return ResponseEntity.ok(prescriptionRecomHistoryService.getListPage(pageParamsVO, queryVO));
    }
}
