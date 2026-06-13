package com.naiterui.ehp.bs.cms.modules.healthmall.product;

import com.drstrong.health.product.model.request.banner.BannerListRequest;
import com.drstrong.health.product.model.request.banner.BannerRequest;
import com.drstrong.health.product.model.response.PageVO;
import com.drstrong.health.product.model.response.banner.BannerListResponse;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.banner.BannerManageFacade;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @description:
 * @Author: JiaoYuSheng
 * @Date: 2021-12-22 15:53
 * @program server-bs-cms-api
 */
@Slf4j
@Api(tags = "轮播图")
@RestController
@RequestMapping("/product/banner")
public class BannerManageController {

    @Resource
    BannerManageFacade manageFacade;

    @ApiOperation("添加轮播图")
    @PostMapping("/addOrUpdate")
    @PreAuthorize("hasPermission(authenticated,'product:banner:addOrUpdate')")
    public ResultVO addOrUpdate(@RequestBody @Validated BannerRequest request){
        JwtUser user = UserUtils.getUser();
        request.setUserId(user.getId());
        return manageFacade.addOrUpdate(request);
    }

    @ApiOperation("查询轮播图列表")
    @PostMapping("/queryList")
    @PreAuthorize("hasPermission(authenticated,'product:banner:queryList')")
    public ResultVO<PageVO<BannerListResponse>> queryList(@RequestBody @Validated BannerListRequest request){
        return manageFacade.queryList(request);
    }

}
