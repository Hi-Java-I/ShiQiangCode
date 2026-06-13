package com.naiterui.ehp.bs.cms.modules.healthmall.category;

import com.drstrong.health.product.model.request.category.AddOrUpdateFrontCategoryRequest;
import com.drstrong.health.product.model.request.category.CategoryIdRequest;
import com.drstrong.health.product.model.request.category.CategoryQueryRequest;
import com.drstrong.health.product.model.response.category.BackCategoryVO;
import com.drstrong.health.product.model.response.category.FrontCategoryVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.category.CategoryManageFacade;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 茴茴商城 - 前台商品分类
 *
 * @author liuqiuyi
 * @date 2021/12/20 15:29
 */
@RestController
@RequestMapping("/product/category")
@Slf4j
@Api(tags = {"商品分类"}, description = "商品分类")
@Deprecated
public class CategoryManageController {
	@Resource
	CategoryManageFacade categoryManageFacade;

	@ApiOperation(value = "获取所有前台分类", notes = "前台分类较少,前后端讨论后决定不进行分页查询")
	@GetMapping("/front/query")
	@PreAuthorize("hasPermission(authenticated,'category:front:query')")
	public ResultVO<List<FrontCategoryVO>> frontQuery(CategoryQueryRequest categoryQueryRequest) {
		return categoryManageFacade.frontQuery(categoryQueryRequest);
	}

	@ApiOperation(value = "获取所有后台分类", notes = "后台分类较少,前后端讨论后决定不进行分页查询")
	@GetMapping("/back/query")
	@PreAuthorize("hasPermission(authenticated,'category:back:query')")
	public ResultVO<List<BackCategoryVO>> backQuery(CategoryQueryRequest categoryQueryRequest) {
		return categoryManageFacade.backQuery(categoryQueryRequest);
	}

	@SysLog("健康商城-添加前台分类")
	@ApiOperation("添加前台分类")
	@PostMapping("/front/add")
	@PreAuthorize("hasPermission(authenticated,'category:front:add')")
	public ResultVO<Object> addFront(@RequestBody @Valid AddOrUpdateFrontCategoryRequest addOrUpdateFrontCategoryRequest) {
		JwtUser user = UserUtils.getUser();
		addOrUpdateFrontCategoryRequest.setUserId(user.getErpId());
		return categoryManageFacade.addFront(addOrUpdateFrontCategoryRequest);
	}

	@SysLog("健康商城-更新前台分类")
	@ApiOperation("更新前台分类")
	@PostMapping("/front/update")
	@PreAuthorize("hasPermission(authenticated,'category:front:update')")
	public ResultVO<Object> updateFront(@RequestBody @Valid AddOrUpdateFrontCategoryRequest updateFrontCategoryRequest) {
		JwtUser user = UserUtils.getUser();
		updateFrontCategoryRequest.setUserId(user.getErpId());
		return categoryManageFacade.updateFront(updateFrontCategoryRequest);
	}

	@SysLog("健康商城-更新分类状态")
	@ApiOperation("更新分类状态")
	@PostMapping("/front/updateState")
	@PreAuthorize("hasPermission(authenticated,'category:front:updateState')")
	public ResultVO<Object> updateStateFront(@RequestBody @Valid CategoryIdRequest categoryIdRequest) {
		JwtUser user = UserUtils.getUser();
		categoryIdRequest.setUserId(user.getErpId());
		return categoryManageFacade.updateStateFront(categoryIdRequest);
	}

	@SysLog("健康商城-删除分类信息")
	@ApiOperation("删除分类信息")
	@PostMapping("/front/delete")
	@PreAuthorize("hasPermission(authenticated,'category:front:delete')")
	public ResultVO<Object> deleteFront(@RequestBody @Valid CategoryIdRequest categoryIdRequest) {
		JwtUser user = UserUtils.getUser();
		categoryIdRequest.setUserId(user.getErpId());
		return categoryManageFacade.deleteFront(categoryIdRequest);
	}
}
