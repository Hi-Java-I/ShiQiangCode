package com.naiterui.ehp.bs.cms.modules.mall.controller;

import com.drstrong.health.product.model.request.store.StoreSearchRequest;
import com.drstrong.health.product.model.response.area.AreaInfoResponse;
import com.drstrong.health.product.model.response.productstore.StoreInfoResponse;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.store.StoreRemoteApi;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;

/**
 * 店铺管理
 *
 * @author lsx
 * @date 2021/12/20 09:51
 */
@RestController
@Slf4j
@RequestMapping("/product/store")
@Api(tags = {"店铺管理"}, description = "店铺管理")
public class StoreController {

	@Resource
	StoreRemoteApi storeRemoteApi;

	@Resource
	com.drstrong.health.product.remote.api.productstore.StoreRemoteApi odlStoreRemoteApi;

	@ApiOperation("获取所有的店铺信息,从最新的店铺信息中获取")
	@GetMapping("/query")
	public ResultVO<List<StoreInfoResponse>> queryAllStore() {
		ResultVO<List<com.drstrong.health.product.model.response.store.StoreInfoResponse>> listResultVO = storeRemoteApi.queryStore(new StoreSearchRequest());
		List<com.drstrong.health.product.model.response.store.StoreInfoResponse> listResultVoDataList = listResultVO.getData();

		List<StoreInfoResponse> storeInfoResponses = Lists.newArrayListWithCapacity(listResultVoDataList.size());
		listResultVoDataList.forEach(store -> {
			StoreInfoResponse infoResponse = new StoreInfoResponse();
			infoResponse.setStoreId(store.getId());
			infoResponse.setStoreName(store.getStoreName());
			storeInfoResponses.add(infoResponse);
		});
		// 按照 id 正序排列
		storeInfoResponses.sort(Comparator.comparing(StoreInfoResponse::getStoreId));
		return ResultVO.success(storeInfoResponses);
	}

	@ApiOperation("获取所有的省份地区")
	@GetMapping("/queryAllProvince")
	ResultVO<List<AreaInfoResponse>> queryAllProvince(){
		return odlStoreRemoteApi.queryAllProvince();
	}
}

/*  之前的老页面,目前已经废弃,代码可以删除


	@ApiOperation("添加店铺")
	@PostMapping("/add")
	@PreAuthorize("hasPermission(authenticated,'store:add')")
	public ResultVO<Object> add(@RequestBody StoreAddOrUpdateRequest storeAddOrUpdateRequest) {
		String userId = UserUtils.getUser().getErpId();
		return storeRemoteApi.add(storeAddOrUpdateRequest,userId);
	}

	@ApiOperation("更新店铺")
	@PostMapping("/update")
	@PreAuthorize("hasPermission(authenticated,'store:update')")
	public ResultVO<Object> update(@RequestBody @Valid StoreAddOrUpdateRequest storeAddOrUpdateRequest) {
		String userId = UserUtils.getUser().getErpId();
		return storeRemoteApi.update(storeAddOrUpdateRequest,userId);
	}

	@ApiOperation("禁用店铺")
	@PostMapping("/updateState")
	@PreAuthorize("hasPermission(authenticated,'store:updateState')")
	public ResultVO<Object> updateState(@RequestBody @Valid StoreIdRequest storeIdRequest) {
		String userId = UserUtils.getUser().getErpId();
		return storeRemoteApi.updateState(storeIdRequest,userId);
	}

	@ApiOperation("查询店铺的配送费")
	@GetMapping("/postage/get")
	@PreAuthorize("hasPermission(authenticated,'store:postage:get')")
	public ResultVO<StorePostage> getPostage(Long storeId) {
		return storeRemoteApi.getPostage(storeId);
	}

	@ApiOperation("更新店铺的配送费")
	@PostMapping("/postage/update")
	@PreAuthorize("hasPermission(authenticated,'store:postage:update')")
	public ResultVO<Object> updatePostage(@RequestBody StorePostage storePostage) {
		String userId = UserUtils.getUser().getErpId();
		return storeRemoteApi.updatePostage(storePostage,userId);
	}

	@ApiOperation("分页查询店铺的 sku 列表")
	@GetMapping("/sku/page")
	@PreAuthorize("hasPermission(authenticated,'store:sku:page')")
	public ResultVO<PageVO<StoreSkuResponse>> pageSkuList(StoreSkuRequest storeSkuRequest) {
		return storeRemoteApi.pageSkuList(storeSkuRequest);
	}

	@ApiOperation("修改三方的进货单价")
	@PostMapping("/purchasePrice/update")
	@PreAuthorize("hasPermission(authenticated,'store:purchasePrice:update')")
	public ResultVO<Object> updatePurchasePrice(@RequestBody UpdateThreeRequest updateThreeRequest) {
		String userId = UserUtils.getUser().getErpId();
		return storeRemoteApi.updatePurchasePrice(updateThreeRequest,userId);
	}

	@ApiOperation("关联药店商品")
	@PostMapping("/relevance/add")
	@PreAuthorize("hasPermission(authenticated,'store:relevance:add')")
	public ResultVO<Object> relevanceAdd(@RequestBody RelevanceThreeRequest relevanceThreeRequest) {
		String userId = UserUtils.getUser().getErpId();
		return storeRemoteApi.relevanceAdd(relevanceThreeRequest,userId);
	}

	@ApiOperation("上架/下架 合作商品")
	@PostMapping("/sku/updateState")
	@PreAuthorize("hasPermission(authenticated,'store:sku:updateState')")
	public ResultVO<Object> updateSkuState(@RequestBody UpdateSkuRequest updateSkuRequest) {
		String userId = UserUtils.getUser().getErpId();
		return storeRemoteApi.updateSkuState(updateSkuRequest,userId);
	}

	@ApiOperation("商品维护列表导出")
	@GetMapping("/sku/export")
	@PreAuthorize("hasPermission(authenticated,'store:sku:export')")
	public void exportSku(StoreSkuRequest storeSkuRequest, HttpServletResponse response) throws IOException {
		ResultVO<List<StoreSkuResponse>> listResultVO = storeRemoteApi.searchSkuList(storeSkuRequest);
		List<StoreSkuResponse> storeSkuResponses = listResultVO.getData();
		List<ProductSkuExcel> productSkuExcels = new ArrayList<>();
		storeSkuResponses.forEach(r -> {
			ProductSkuExcel productSkuExcel = new ProductSkuExcel();
			BeanUtils.copyProperties(r,productSkuExcel);
			productSkuExcels.add(productSkuExcel);
		});
		response.setContentType("application/vnd.ms-excel");
		response.setCharacterEncoding("utf-8");
		//可以防止中文乱码
		String fileName = URLEncoder.encode("店铺商品导出明细", "UTF-8");
		response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
		EasyExcel.write(response.getOutputStream(), ProductSkuExcel.class).sheet("店铺商品导出明细").doWrite(productSkuExcels);
	}


	@ApiOperation("批量获取店铺地区邮费")
	@GetMapping("getStorePostageByIds")
	@PreAuthorize("hasPermission(authenticated,'store:getStorePostageByIds')")
	public List<StorePostageDTO> getStorePostageByIds(Set<Long> storeIds, String areaName) {
		return storeRemoteApi.getStorePostageByIds(storeIds, areaName);
	}

*/

