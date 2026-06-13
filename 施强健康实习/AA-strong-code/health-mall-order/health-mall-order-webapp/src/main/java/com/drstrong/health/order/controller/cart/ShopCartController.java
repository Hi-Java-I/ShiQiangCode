package com.drstrong.health.order.controller.cart;

import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.order.facade.IShopCartFacade;
import com.drstrong.health.order.model.response.cart.CalPriceResponse;
import com.drstrong.health.order.model.response.cart.UserShopCartResponse;
import com.drstrong.health.product.model.response.result.ResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.Set;

/**
 * 购物车 controller
 *
 * @author liuqiuyi
 * @date 2021/12/21 17:04
 */
@RestController
@RequestMapping("/auth/order/cart")
@Slf4j
@Validated
@Api(tags = {"购物车"}, value = "购物车")
public class ShopCartController {

    @Resource
    private IShopCartFacade shopCartFacade;

    @ApiOperation(value = "查询用户所有的治疗方案")
    @GetMapping("/query/v3")
    public ResultVO<List<UserShopCartResponse>> queryV3(@RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId) {
        List<UserShopCartResponse> userShopCartResponseList = shopCartFacade.queryByUserIdV3(UserUtil.getUserId(), null, ucDoctorId);
        return ResultVO.success(userShopCartResponseList);
    }

    @ApiOperation(value = "购物车治疗方案价格计算")
    @PostMapping("/price/cal/v3")
    public ResultVO<CalPriceResponse> calPriceV3(@RequestBody @Size(min = 1, message = "购物车id不能为空") Set<Long> cartIds) {
        return ResultVO.success(shopCartFacade.calPriceV3(cartIds, UserUtil.getUserId()));
    }
}
