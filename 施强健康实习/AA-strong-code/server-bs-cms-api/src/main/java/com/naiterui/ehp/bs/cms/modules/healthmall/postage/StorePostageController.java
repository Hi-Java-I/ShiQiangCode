package com.naiterui.ehp.bs.cms.modules.healthmall.postage;

import com.drstrong.health.product.model.request.store.SaveStorePostageRequest;
import com.drstrong.health.product.model.request.store.SaveStoreSupplierPostageRequest;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.store.v3.StorePostageVO;
import com.drstrong.health.product.remote.api.store.StoreRemoteApi;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * @author liuqiuyi
 * @date 2023/6/7 10:34
 */
@RestController
@RequestMapping("/auth/store/postage")
@Slf4j
@Api(tags = {"店铺邮费管理"}, description = "店铺邮费管理")
public class StorePostageController {
	@Resource
	StoreRemoteApi storeRemoteApi;

	@ApiOperation("根据店铺 id 查询店铺的配送费信息")
	@GetMapping("/query")
	@PreAuthorize("hasPermission(authenticated,'store:postage:query')")
	ResultVO<StorePostageVO> queryStorePostage(@RequestParam("storeId") @NotNull(message = "店铺id不能为空") Long storeId) {
		return storeRemoteApi.queryStorePostage(storeId);
	}

	@ApiOperation("保存店铺包邮金额")
	@PostMapping("/save/free-postage")
	@PreAuthorize("hasPermission(authenticated,'store:postage:save:freePostage')")
	ResultVO<Void> saveStorePostage(@RequestBody @Valid SaveStorePostageRequest saveStorePostageRequest) {
		JwtUser user = UserUtils.getUser();
		saveStorePostageRequest.setOperatorId(user.getId());
		saveStorePostageRequest.setOperatorName(user.getUsername());
		return storeRemoteApi.saveStorePostage(saveStorePostageRequest);
	}

	@ApiOperation("保存店铺下供应商的包邮金额")
	@PostMapping("/save/supplier-postage")
    @PreAuthorize("hasPermission(authenticated,'store:postage:save:supplierPostage')")
	ResultVO<Void> saveStoreSupplierPostage(@RequestBody @Valid SaveStoreSupplierPostageRequest saveStoreSupplierPostageRequest) {
		JwtUser user = UserUtils.getUser();
		saveStoreSupplierPostageRequest.setOperatorId(user.getId());
		saveStoreSupplierPostageRequest.setOperatorName(user.getUsername());
		return storeRemoteApi.saveStoreSupplierPostage(saveStoreSupplierPostageRequest);
	}
}
