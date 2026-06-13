package com.naiterui.ehp.bs.cms.modules.wms.controller;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.wms.entity.ProductApply;
import com.naiterui.ehp.bs.cms.modules.wms.entity.ProductApplyLog;
import com.naiterui.ehp.bs.cms.modules.wms.feign.ISkuFeignClient;
import com.naiterui.ehp.bs.cms.modules.wms.service.IProductApplyService;
import com.naiterui.ehp.bs.cms.modules.wms.service.ISkuService;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ProductApplyVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@Api(tags = "商品申请")
@RequestMapping("wms/product/apply")
public class ProductApplyController {

    @Autowired
    private IProductApplyService productApplyService;
    @Autowired
    private ISkuService skuService;
    @Autowired
    private ISkuFeignClient skuFeignClient;

    @GetMapping("/list")
    @ApiOperation("商品申请列表")
    @PreAuthorize("hasPermission(authenticated,'wms:productApply:list')")
    public ResponseEntity<PageVO<ProductApplyVO>> list(PageParamsVO pageParamsVO, ProductApplyVO vo) {
        return ResponseEntity.ok(productApplyService.getPage(pageParamsVO, vo));
    }
    
    @GetMapping("/{applyId}")
    @ApiOperation("商品申请详情")
    @PreAuthorize("hasPermission(authenticated,'wms:productApply:list')")
    public ResponseEntity<ProductApplyVO> detail(@PathVariable("applyId") Long applyId) throws BusinessException {
        return ResponseEntity.ok(productApplyService.getDetail(applyId));
    }
    
    @ApiOperation("商品申请详情")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "applyId", value = "商品申请ID", required = true, dataType = "long", paramType = "query"),
    })
    @GetMapping("/log")
    @PreAuthorize("hasPermission(authenticated,'wms:productApply:list')")
    public ResponseEntity<PageVO<ProductApplyLog>> log(PageParamsVO pageParamsVO, @RequestParam Long applyId) throws BusinessException {
        return ResponseEntity.ok(productApplyService.getLogPage(pageParamsVO, applyId));
    }

    @PostMapping("/save")
    @ApiOperation("保存或更新申请")
    @PreAuthorize("hasPermission(authenticated,'wms:productApply:save')")
    public ResponseEntity<ProductApplyVO> save(@RequestBody ProductApplyVO vo) throws BusinessException {
    	ProductApply apply = productApplyService.save(vo, true);
    	BeanUtils.copyProperties(apply, vo);
        return ResponseEntity.ok(vo);
    }
    
    @PostMapping("/submit")
    @ApiOperation("提交申请")
    @PreAuthorize("hasPermission(authenticated,'wms:productApply:save')")
    public ResponseEntity<ProductApplyVO> submit(@RequestBody ProductApplyVO vo) throws BusinessException {
        return ResponseEntity.ok(productApplyService.submit(vo));
    }
    
    @ApiOperation("商品申请审核")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "applyId", value = "商品申请ID", required = true, dataType = "long", paramType = "query"),
        @ApiImplicitParam(name = "pass", value = "审核是否通过：0-不通过，1-通过", required = true, dataType = "int", paramType = "query"),
        @ApiImplicitParam(name = "checkRemark", value = "审核备注", required = false, dataType = "string", paramType = "query")
    })
    @PostMapping("/check")
    @PreAuthorize("hasPermission(authenticated,'wms:productApply:check')")
    public ResponseEntity<Void> check(@RequestParam Long applyId, @RequestParam Integer pass, 
    		String checkRemark) throws BusinessException {
    	productApplyService.check(applyId, pass, checkRemark);
        return ResponseEntity.ok();
    }
    
    @ApiOperation("商品申请同步数据")
    @ApiImplicitParams({
    	@ApiImplicitParam(name = "applyId", value = "商品申请ID", required = true, dataType = "long", paramType = "query"),
        @ApiImplicitParam(name = "sendProduct", value = "是否同步商品信息至中宝系统，0或不传-不同步，1-同步", required = false, dataType = "int", paramType = "query")
    })
    @PostMapping("/sync")
    @PreAuthorize("hasPermission(authenticated,'wms:productApply:save')")
    public ResponseEntity<Void> sync(@RequestParam Long applyId, Integer sendProduct) throws BusinessException {
    	boolean shouldSendProduct = Integer.valueOf(1).equals(sendProduct);
    	ProductApply apply = productApplyService.sync(applyId);
    	if (shouldSendProduct) {
			//更新进销存中的商品
			skuFeignClient.sendProduct(apply.getProductId());
		}
        return ResponseEntity.ok();
    }
    
    @PostMapping("/sku/upload")
    @ApiOperation("上传sku图片")
    @PreAuthorize("hasPermission(authenticated,'wms:productApply:save')")
    public ResponseEntity<String> upload(@RequestParam MultipartFile file) throws IOException, BusinessException {
        return ResponseEntity.ok(skuService.upload(file));
    }
    
    @GetMapping("/warehouse/options")
    @ApiOperation("内部药房选项列表")
    @PreAuthorize("hasPermission(authenticated,'wms:productApply:list')")
    public ResponseEntity<List<Map<String, Object>>> warehouseOptions() throws IOException {
        return ResponseEntity.ok(productApplyService.getWarehouseOptions());
    }
    
}
