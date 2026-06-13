package com.naiterui.ehp.bs.cms.modules.recommend.controller;

import com.naiterui.ehp.bp.bo.b2c.cms.MedicineRecomBO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IMedicineRecomService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicineRecomAddVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicineRecomEditVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicineRecomQueryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Validated
@Api(tags = "药品推荐")
@RestController
@RequestMapping("cms/medicine/recom")
public class MedicineRecomController {

    @Autowired
    private IMedicineRecomService medicineRecomService;

    @ApiOperation("药品推荐列表")
    @SysLog("药品推荐列表")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'medicine:recom:list')")
    public ResponseEntity<PageVO<MedicineRecomBO>> list(PageParamsVO pageParamsVO, @Validated MedicineRecomQueryVO queryVO) throws BusinessException {
        PageVO<MedicineRecomBO> pageVO = medicineRecomService.list(pageParamsVO, queryVO);
        return ResponseEntity.ok(pageVO);
    }

    @ApiOperation("添加药品推荐")
    @SysLog("添加药品推荐")
    @PostMapping("/add")
    @PreAuthorize("hasPermission(authenticated,'medicine:recom:add')")
    public ResponseEntity<Boolean> add(@RequestBody @Validated MedicineRecomAddVO addVO) throws BusinessException {
        log.info("新增日志:{}",addVO);
        List<String> relatedMedicines = addVO.getRelatedMedicines();
        Set<String> set = new HashSet<>(relatedMedicines);
        if (set.size() < relatedMedicines.size()) {
            throw new BusinessException("关联药品重复");
        }
        medicineRecomService.add(addVO);
        return ResponseEntity.ok(true);
    }

    @ApiOperation("编辑药品推荐")
    @SysLog("编辑药品推荐")
    @PostMapping("/update")
    @PreAuthorize("hasPermission(authenticated,'medicine:recom:update')")
    public ResponseEntity<Boolean> update(@RequestBody @Validated MedicineRecomEditVO editVO) throws BusinessException {
        List<String> relatedMedicines = editVO.getRelatedMedicines();
        Set<String> set = new HashSet<>(relatedMedicines);
        if (set.size() < relatedMedicines.size()) {
            throw new BusinessException("关联药品重复");
        }
        medicineRecomService.update(editVO);
        return ResponseEntity.ok(true);
    }

    @ApiOperation("删除药品推荐")
    @SysLog("删除药品推荐")
    @GetMapping("/del")
    @PreAuthorize("hasPermission(authenticated,'medicine:recom:del')")
    public ResponseEntity<Boolean> del(@NotNull(message = "ID不能为空") Long id) throws BusinessException {
        medicineRecomService.del(id);
        return ResponseEntity.ok(true);
    }

}
