package com.naiterui.ehp.bs.cms.modules.healthmall.product;

import com.alibaba.excel.EasyExcel;
import com.drstrong.health.product.model.request.product.*;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.product.*;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductManageFacade;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.modules.healthmall.model.ProductSkuStockExcel;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品管理 controller
 *
 * @author liuqiuyi
 * @date 2021/12/20 13:47
 */
@RestController
@RequestMapping("/product/manage")
@Slf4j
@Api(tags = {"商品管理"}, description = "商品管理")
public class ProductManageController {
	@Resource
	ProductManageFacade productManageFacade;

	@ApiOperation("根据后台分类,获取商品属性")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "categoryId", value = "分类 id", dataType = "long", paramType = "query", required = true)
	})
	@GetMapping("/property/getById")
	@PreAuthorize("hasPermission(authenticated,'product:property:getById')")
	public ResultVO<List<CategoryAttributeItemVO>> getProperty(@Valid @NotNull(message = "categoryId 不能为空") Long categoryId) {
		return productManageFacade.getProperty(categoryId);
	}

	@SysLog("健康商城-商品上传或更新")
	@ApiOperation(value = "商品上传或更新", notes = "如果 productId 为空,新增商品,如果不为空,更新商品")
	@PostMapping("/saveOrUpdate")
	@PreAuthorize("hasPermission(authenticated,'product:saveOrUpdate')")
	public ResultVO<ProductSaveResultVO> saveOrUpdateProduct(@RequestBody @Valid SaveProductRequest saveProductRequest) {
		JwtUser user = UserUtils.getUser();
		saveProductRequest.setUserId(user.getErpId());
		return productManageFacade.saveOrUpdateProduct(saveProductRequest);
	}

	@ApiOperation("根据商品 id 查看商品信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "productId", value = "商品 id", dataType = "Long", paramType = "query", required = true)
	})
	@GetMapping("/getByProductId")
	@PreAuthorize("hasPermission(authenticated,'product:getByProductId')")
	public ResultVO<ProductManageVO> getByProductId(@NotNull(message = "productId 不能为空") Long productId) {
		return productManageFacade.getByProductId(productId);
	}

	@ApiOperation("分页查询 spu 信息")
	@GetMapping("/pageSpu")
	@PreAuthorize("hasPermission(authenticated,'product:pageSpu')")
	public ResultVO<PageVO<ProductSpuVO>> pageSpu(QuerySpuRequest querySpuRequest) {
		return productManageFacade.pageSpu(querySpuRequest);
	}


	@ApiOperation("分页查询 sku 信息")
	@GetMapping("/pageSku")
	@PreAuthorize("hasPermission(authenticated,'product:pageSku')")
	public ResultVO<PageVO<ProductSkuVO>> pageSku(QuerySkuRequest querySkuRequest) {
		return productManageFacade.pageSku(querySkuRequest);
	}

	@ApiOperation("分页查询 sku库存 信息")
	@GetMapping("/pageSkuStock")
	@PreAuthorize("hasPermission(authenticated,'product:pageSkuStock')")
	public ResultVO<PageVO<ProductSkuStockVO>> pageSkuStock(QuerySkuStockRequest querySkuStockRequest) {
		return productManageFacade.pageSkuStock(querySkuStockRequest);
	}

	@ApiOperation("导出 sku库存 信息")
	@GetMapping("/skuStock/export")
	@PreAuthorize("hasPermission(authenticated,'product:skuStock:export')")
	public void exportSkuStock(QuerySkuStockRequest querySkuStockRequest,HttpServletResponse response) throws IOException {
        ResultVO<List<ProductSkuStockVO>> listResultVO = productManageFacade.searchSkuStock(querySkuStockRequest);
        List<ProductSkuStockVO> productSkuStockVOS = listResultVO.getData();
        List<ProductSkuStockExcel> productSkuStockExcels = new ArrayList<>();
        productSkuStockVOS.forEach(v -> {
           ProductSkuStockExcel productSkuStockExcel = new ProductSkuStockExcel();
            BeanUtils.copyProperties(v,productSkuStockExcel);
            productSkuStockExcels.add(productSkuStockExcel);
        });
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("商品库存导出明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ProductSkuStockExcel.class).sheet("商品库存导出明细").doWrite(productSkuStockExcels);
    }

	@SysLog("健康商城-保存税收编码")
	@ApiOperation("保存税收编码")
	@PostMapping("/revenue/add")
	@PreAuthorize("hasPermission(authenticated,'product:revenue:add')")
	public ResultVO<Object> revenueAdd(@Valid @RequestBody AddRevenueRequest addRevenueRequest) {
		JwtUser user = UserUtils.getUser();
		addRevenueRequest.setUserId(user.getErpId());
		return productManageFacade.revenueAdd(addRevenueRequest);
	}
}
