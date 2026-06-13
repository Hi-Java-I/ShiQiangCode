package com.naiterui.ehp.bs.cms.modules.wms.controller;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.sys.utils.DictUtil;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Category;
import com.naiterui.ehp.bs.cms.modules.wms.service.ICategoryService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

@RestController
@Api(tags = "商品分类/展示分类")
@RequestMapping("wms/category")
public class CategoryController {
    @Autowired
    private ICategoryService categoryService;
    
    @Value("${file.base.prefix}")
    private String fileBasePrefix;

    @ApiOperation(value = "展示分类")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'wms:category:list')")
    public ResponseEntity<List<Category>> list() {
        List<Category> list = this.categoryService.getTopCategoryList(Category.MEDICINE_TOP_PARENT_ID_OLD);
        return ResponseEntity.ok(list);
    }

    @ApiOperation(value = "展示分类（新）")
    @GetMapping("/newList")
    @PreAuthorize("hasPermission(authenticated,'wms:category:list')")
    public ResponseEntity<List<Category>> newList() {
        List<Category> list = this.categoryService.getTopCategoryList(Category.MEDICINE_TOP_PARENT_ID_NEW);
        return ResponseEntity.ok(list);
    }
    
    @ApiOperation(value = "分类树")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "level", value = "分类级别", required = false, dataType = "int", paramType = "query"),
    	@ApiImplicitParam(name = "status", value = "分类状态：0-禁用，1-启用", required = false, dataType = "int", paramType = "query")
    })
    @GetMapping("/tree")
    @PreAuthorize("hasPermission(authenticated,'wms:category:list')")
    public ResponseEntity<List<Category>> tree(Integer level, Integer status) {
        return ResponseEntity.ok(categoryService.getTree(level, status));
    }
    
    @ApiOperation(value = "保存或更新分类")
    @PostMapping("/save")
    @PreAuthorize("hasPermission(authenticated,'wms:category:save')")
    public ResponseEntity<Category> save(@RequestBody Category entity) throws BusinessException {
        return ResponseEntity.ok(categoryService.saveEntity(entity));
    }
    
    @PostMapping("/upload")
    @PreAuthorize("hasPermission(authenticated,'wms:category:save')")
    public ResponseEntity<String> upload(@RequestParam MultipartFile file) throws IOException {
        return ResponseEntity.ok(categoryService.upload(file));
    }
    
    @ApiOperation(value = "删除分类")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "categoryId", value = "分类ID", required = true, dataType = "long", paramType = "query")
    })
    @PostMapping("/delete")
    @PreAuthorize("hasPermission(authenticated,'wms:category:delete')")
    public ResponseEntity<Category> remove(@RequestParam Long categoryId) throws BusinessException {
        return ResponseEntity.ok(categoryService.deleteEntity(categoryId));
    }
    
    @ApiOperation(value = "获取分类详情")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "categoryId", value = "分类ID", required = true, dataType = "long", paramType = "query")
    })
    @GetMapping("/detail")
    @PreAuthorize("hasPermission(authenticated,'wms:category:list')")
    public ResponseEntity<Category> detail(@RequestParam Long categoryId) throws BusinessException {
        return ResponseEntity.ok(categoryService.getById(categoryId));
    }

    @ApiOperation(value = "更新分类状态")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "categoryId", value = "分类ID", required = true, dataType = "long", paramType = "query"),
    	@ApiImplicitParam(name = "status", value = "分类状态：0-禁用，1-启用", required = true, dataType = "int", paramType = "query")
    })
    @PostMapping("/updateStatus")
    @PreAuthorize("hasPermission(authenticated,'wms:category:save')")
    public ResponseEntity<Void> updateStatus(@RequestParam Long categoryId, @RequestParam Integer status) throws BusinessException  {
    	categoryService.updateStatus(categoryId, status);
        return ResponseEntity.ok();
    }
    
    @ApiOperation(value = "搜索品类")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "name", value = "分类名称", required = false, dataType = "string", paramType = "query"),
    	@ApiImplicitParam(name = "status", value = "分类状态：0-禁用，1-启用", required = false, dataType = "int", paramType = "query"),
    	@ApiImplicitParam(name = "parentId", value = "父分类ID", required = false, dataType = "long", paramType = "query")
    })
    @GetMapping("/search")
    @PreAuthorize("hasPermission(authenticated,'wms:category:list')")
    public ResponseEntity<PageVO<Category>> search(Category param, PageParamsVO pageParams) {
        return ResponseEntity.ok(categoryService.search(param, pageParams));
    }
    
}
