package com.naiterui.ehp.bs.cms.modules.healthmall.store;

import com.drstrong.health.product.model.request.store.StoreInfoDetailSaveRequest;
import com.drstrong.health.product.model.request.store.StoreSearchRequest;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.store.StoreInfoEditResponse;
import com.drstrong.health.product.model.response.store.StoreInfoResponse;
import com.drstrong.health.product.model.response.store.StoreQueryResponse;
import com.drstrong.health.product.remote.api.store.StoreFacade;
import com.drstrong.health.product.remote.api.store.StoreRemoteApi;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Author xieYueFeng
 * @Date 2022/08/06/15:19
 */
@RestController
@RequestMapping("/product/chinese/store")
@Slf4j
@Api(tags = {"店铺管理"}, description = "店铺管理")
public class ChineseStoreController {
    @Resource
    StoreRemoteApi storeRemoteApi;
    @Resource
    StoreFacade storeFacade;

    @ApiOperation("新增/修改店铺信息")
    @PostMapping({"/save"})
    @PreAuthorize("hasPermission(authenticated,'product:chinese:store:save')")
    public ResultVO<String> savaStore(@RequestBody @Valid StoreInfoDetailSaveRequest storeInfoDetailSaveRequest) {
        JwtUser user = UserUtils.getUser();
        storeInfoDetailSaveRequest.setUserId(user.getId());
        return storeRemoteApi.savaStore(storeInfoDetailSaveRequest);
    }
    @ApiOperation("获取符合条件的店铺基本信息列表")
    @PostMapping({"/query"})
    @PreAuthorize("hasPermission(authenticated,'product:chinese:store:query')")
    ResultVO<List<StoreInfoResponse>> queryStore(@RequestBody StoreSearchRequest storeSearchRequest){
          return storeRemoteApi.queryStore(storeSearchRequest);
    }

    @ApiOperation("获取店铺详细信息")
    @GetMapping({"/queryById"})
    public ResultVO<StoreInfoEditResponse> queryStoreDetail(@RequestParam("storeId") @NotNull(message = "店铺id不能为空") Long storeId) {
        return storeRemoteApi.queryStoreDetail(storeId);
    }

    @ApiOperation("查找店铺时相应信息")
    @GetMapping({"/queryInfo"})
    public ResultVO<StoreQueryResponse> queryStoreInfo() {
        return storeRemoteApi.queryStoreInfo();
    }


    @ApiOperation("根据供应商id查询关联的店铺信息")
    @GetMapping({"/searchStore"})
    List<StoreInfoResponse> queryStoreBySupplierId(@RequestParam("supplierId") @NotNull(message = "供应商id不能为null") Long supplierId){
        return storeFacade.queryStoreBySupplierId(supplierId);
    }
}
