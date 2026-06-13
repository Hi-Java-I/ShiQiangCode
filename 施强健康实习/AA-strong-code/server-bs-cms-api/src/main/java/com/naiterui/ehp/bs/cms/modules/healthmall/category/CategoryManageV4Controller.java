package com.naiterui.ehp.bs.cms.modules.healthmall.category;

import com.drstrong.health.product.model.request.category.AddOrUpdateFrontCategoryRequest;
import com.drstrong.health.product.model.request.category.CategoryIdRequest;
import com.drstrong.health.product.model.request.category.v4.*;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.category.v4.*;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.store.v4.StoreIdNameV4Response;
import com.drstrong.health.product.remote.api.category.CategoryFacade;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/6/12 16:51
 */
@RestController
@RequestMapping("/auth/mall/category")
@Slf4j
public class CategoryManageV4Controller {

    @Resource
    CategoryFacade categoryFacade;

    // ========================  前台 =====================//

    @ApiOperation(value = "获取前台分类关联的所有店铺")
    @GetMapping("/front/store/query/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:front:query:store')")
    ResultVO<List<StoreIdNameV4Response>> frontStoreQuery(){
        return categoryFacade.frontStoreQuery();
    }

    @ApiOperation(value = "获取所有前台分类")
    @GetMapping("/front/query/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:front:query')")
    ResultVO<List<FrontCategoryVO>> frontQuery(@RequestParam(value = "categoryId", defaultValue = "-1") Long categoryId, @RequestParam(value = "storeId", defaultValue = "0") Long storeId) {
        return categoryFacade.frontQuery(categoryId, storeId);
    }

    @ApiOperation("添加修改前台分类")
    @PostMapping("/front/saveOrUpdate/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:front:saveOrUpdate')")
    ResultVO<Object> saveOrUpdateFront(@RequestBody @Valid AddOrUpdateFrontCategoryRequest addOrUpdateFrontCategoryRequest) {
        JwtUser user = UserUtils.getUser();
        addOrUpdateFrontCategoryRequest.setUserId(user.getId().toString());
        return categoryFacade.saveOrUpdateFront(addOrUpdateFrontCategoryRequest);
    }

    @ApiOperation("删除前台分类")
    @PostMapping("/front/delete/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:front:delete')")
    ResultVO<Object> deleteFront(@RequestBody @Valid CategoryIdRequest categoryIdRequest) {
        JwtUser user = UserUtils.getUser();
        categoryIdRequest.setUserId(user.getId().toString());
        return categoryFacade.deleteFront(categoryIdRequest);
    }

    @ApiOperation("店铺商品展示分类查询")
    @GetMapping("/sku/front/query")
    @PreAuthorize("hasPermission(authenticated,'mall:sku:front:query')")
    ResultVO<List<FrontCategoryVO>> queryFrontList(@RequestParam(value = "backstageCategoryId") Long backstageCategoryId, @RequestParam(value = "storeId") Long storeId) {
        return categoryFacade.queryFrontList(backstageCategoryId, storeId);
    }

    // ========================  后台 =====================//

    @ApiOperation(value = "获取所有后台分类")
    @GetMapping("/back/query/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:back:query')")
    ResultVO<List<BackCategoryVO>> backQuery(@RequestParam(value = "categoryId", defaultValue = "0") Long categoryId) {
        return categoryFacade.backQuery(categoryId);
    }

    @ApiOperation(value = "获取品类分类")
    @PostMapping("/back/search/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:back:search')")
    ResultVO<PageVO<BackCategorySearchVO>> backSearch(@RequestBody @Valid BackSearchRequest backSearchRequest) {
        return categoryFacade.backSearch(backSearchRequest);
    }

    @ApiOperation("添加修改后台分类")
    @PostMapping("/back/saveOrUpdate/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:back:saveOrUpdate')")
    ResultVO<Object> saveOrUpdateBack(@RequestBody @Valid AddOrUpdateBackCategoryRequest addOrUpdateFrontCategoryRequest) {
        JwtUser user = UserUtils.getUser();
        addOrUpdateFrontCategoryRequest.setUserId(user.getId().toString());
        return categoryFacade.saveOrUpdateBack(addOrUpdateFrontCategoryRequest);
    }

    @ApiOperation("删除后台分类")
    @PostMapping("/back/delete/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:back:delete')")
    ResultVO<Object> deleteBack(@RequestBody @Valid CategoryIdRequest categoryIdRequest) {
        JwtUser user = UserUtils.getUser();
        categoryIdRequest.setUserId(user.getId().toString());
        return categoryFacade.deleteBack(categoryIdRequest);
    }

    @ApiOperation("更新后台分类状态")
    @PostMapping("/back/update/status/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:back:update:status')")
    ResultVO<Object> updateStatus(@RequestBody @Valid CategoryIdStatusRequest categoryIdStatusRequest) {
        JwtUser user = UserUtils.getUser();
        categoryIdStatusRequest.setUserId(user.getId().toString());
        return categoryFacade.updateStatus(categoryIdStatusRequest);
    }

    @ApiOperation(value = "根据分类获取对应的属性")
    @GetMapping("/attribute/query/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:back:attribute:query')")
    ResultVO<List<CategoryAttributeVO>> attributeQuery(@RequestParam("categoryId") Long categoryId) {
        return categoryFacade.attributeQuery(categoryId);
    }

    @ApiOperation("添加修改属性")
    @PostMapping("/attribute/saveOrUpdate/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:back:attribute:saveOrUpdate')")
    ResultVO<Object> saveOrUpdateAttribute(@RequestBody @Valid AddOrUpdateAttributeCategoryRequest addOrUpdateAttributeCategoryRequest) {
        JwtUser user = UserUtils.getUser();
        addOrUpdateAttributeCategoryRequest.setUserId(user.getId().toString());
        return categoryFacade.saveOrUpdateAttribute(addOrUpdateAttributeCategoryRequest);
    }

    @ApiOperation("删除属性")
    @PostMapping("/attribute/delete/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:back:attribute:delete')")
    ResultVO<Object> deleteAttribute(@RequestBody @Valid AttributeIdStatusRequest attributeIdStatusRequest) {
        JwtUser user = UserUtils.getUser();
        attributeIdStatusRequest.setUserId(user.getId().toString());
        return categoryFacade.deleteAttribute(attributeIdStatusRequest);
    }

    @ApiOperation("获取后台分类属性列表")
    @GetMapping("/attribute/list")
    @PreAuthorize("hasPermission(authenticated,'mall:category:back:attribute:list')")
    ResultVO<List<BackstageCategoryAttributeVO>> categoryAttributeList(@RequestParam("attributeType") Integer attributeType) {
        return categoryFacade.categoryAttributeList(attributeType);
    }

    @ApiOperation(value = "获取所有后台分类:包含品类")
    @GetMapping("/back/tree/query/v4")
    @PreAuthorize("hasPermission(authenticated,'mall:category:back:tree:query')")
    ResultVO<List<BackCategoryVO>> backTreeQuery(@RequestParam(value = "categoryId", defaultValue = "0") Long categoryId) {
        return categoryFacade.backTreeQuery(categoryId);
    }

}
