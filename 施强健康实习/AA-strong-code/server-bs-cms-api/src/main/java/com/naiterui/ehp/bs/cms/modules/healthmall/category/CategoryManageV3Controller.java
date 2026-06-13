package com.naiterui.ehp.bs.cms.modules.healthmall.category;

import com.drstrong.health.product.model.request.category.v3.SaveCategoryRequest;
import com.drstrong.health.product.model.request.category.v3.SearchCategoryRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.category.v3.CategoryVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.category.v3.CategoryManageRemoteApi;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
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
import java.util.List;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2023/6/12 16:51
 */
@RestController
@RequestMapping("/auth/mall/category")
@Slf4j
public class CategoryManageV3Controller {

    @Resource
    CategoryManageRemoteApi categoryManageRemoteApi;

    @ApiOperation("根据商品类型查询分类信息")
    @GetMapping({"/query/by/product-type"})
    @PreAuthorize("hasPermission(authenticated,'mall:category:query:productType')")
    ResultVO<List<CategoryVO>> queryAllCategoryByProductType(@RequestParam("productType") Integer productType, @RequestParam(value = "needFilter", required = false) Integer needFilter) {
        return categoryManageRemoteApi.queryAllCategoryByProductType(productType, Objects.equals(1, needFilter));
    }

    @ApiOperation("保存或者更新分类信息")
    @PostMapping({"/save-or-update"})
    @PreAuthorize("hasPermission(authenticated,'mall:category:saveOrUpdate')")
    ResultVO<Void> saveCategoryEntity(@RequestBody SaveCategoryRequest saveCategoryRequest) {
        JwtUser user = UserUtils.getUser();
        saveCategoryRequest.setOperatorId(user.getId());
        saveCategoryRequest.setOperatorName(user.getUsername());
        return categoryManageRemoteApi.saveCategoryEntity(saveCategoryRequest);
    }

    @ApiOperation("根据id删除分类信息")
    @PostMapping({"/delete/id"})
    @PreAuthorize("hasPermission(authenticated,'mall:category:delete:id')")
    ResultVO<Void> deleteCategoryEntity(@RequestParam("categoryId") Long categoryId) {
        JwtUser user = UserUtils.getUser();
        return categoryManageRemoteApi.deleteCategoryEntity(categoryId, user.getUsername());
    }

    @ApiOperation("查询健康用品列表详情信息")
    @PostMapping({"/page/health/info"})
    @PreAuthorize("hasPermission(authenticated,'mall:category:page:health')")
    ResultVO<PageVO<CategoryVO>> pageSearch(@RequestBody SearchCategoryRequest searchCategoryRequest) {
        return categoryManageRemoteApi.pageSearch(searchCategoryRequest);
    }

    @ApiOperation("更新分类状态")
    @PostMapping({"/update/status"})
    @PreAuthorize("hasPermission(authenticated,'mall:category:update:status')")
    ResultVO<Void> updateCategoryStatus(@RequestParam("categoryId") Long categoryId, @RequestParam("status") Integer status) {
        JwtUser user = UserUtils.getUser();
        return categoryManageRemoteApi.updateCategoryStatus(categoryId, status, user.getUsername());
    }
}
