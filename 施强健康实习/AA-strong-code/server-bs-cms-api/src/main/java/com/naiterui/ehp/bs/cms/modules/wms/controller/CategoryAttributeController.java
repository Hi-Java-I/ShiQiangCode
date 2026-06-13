package com.naiterui.ehp.bs.cms.modules.wms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.wms.entity.CategoryAttribute;
import com.naiterui.ehp.bs.cms.modules.wms.entity.CategoryAttributeItem;
import com.naiterui.ehp.bs.cms.modules.wms.service.ICategoryAttributeService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.CategoryAttributeItemVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

@Api(tags = "商品分类属性")
@RestController
@RequestMapping("wms/category/attribute")
public class CategoryAttributeController {
	
    @Autowired
    private ICategoryAttributeService categoryAttributeService;

    @ApiOperation(value = "分类属性键列表")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "attributeType", value = "属性类型：1-规格属性，2-特有属性，为空时返回所有属性字典", required = false, dataType = "long", paramType = "query")
    })
    @GetMapping("/keys")
    @PreAuthorize("hasPermission(authenticated,'wms:category:attribute:list')")
    public ResponseEntity<List<CategoryAttribute>> keys(Integer attributeType) {
        return ResponseEntity.ok(categoryAttributeService.getKeys(attributeType));
    }
    
    @ApiOperation(value = "获取分类属性项列表")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "categoryId", value = "分类ID", required = true, dataType = "long", paramType = "query")
    })
    @GetMapping("/items")
    @PreAuthorize("hasPermission(authenticated,'wms:category:attribute:list')")
    public ResponseEntity<List<CategoryAttributeItemVO>> list(@RequestParam Long categoryId) {
        return ResponseEntity.ok(categoryAttributeService.getItems(categoryId));
    }

    @ApiOperation(value = "获取分类属性项详情")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "attributeItemId", value = "分类属性项ID", required = true, dataType = "long", paramType = "query")
    })
    @GetMapping("/item/{attributeItemId}")
    @PreAuthorize("hasPermission(authenticated,'wms:category:attribute:list')")
    public ResponseEntity<CategoryAttributeItem> itemDetail(@PathVariable("attributeItemId") Long attributeItemId) throws BusinessException {
        return ResponseEntity.ok(categoryAttributeService.getItemDetail(attributeItemId));
    }
    
    @ApiOperation(value = "保存或更新分类属性项")
    @PostMapping("/item/save")
    @PreAuthorize("hasPermission(authenticated,'wms:category:attribute:save')")
    public ResponseEntity<CategoryAttributeItem> saveItem(@RequestBody CategoryAttributeItem vo) throws BusinessException {
        return ResponseEntity.ok(categoryAttributeService.saveItem(vo));
    }
    
    @ApiOperation(value = "删除分类属性项")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "attributeItemId", value = "分类属性项ID", required = true, dataType = "long", paramType = "query")
    })
    @PostMapping("/item/delete")
    @PreAuthorize("hasPermission(authenticated,'wms:category:attribute:save')")
    public ResponseEntity<CategoryAttributeItem> deleteItem(@RequestParam Long attributeItemId) throws BusinessException {
        return ResponseEntity.ok(categoryAttributeService.deleteItem(attributeItemId));
    }
    
}
