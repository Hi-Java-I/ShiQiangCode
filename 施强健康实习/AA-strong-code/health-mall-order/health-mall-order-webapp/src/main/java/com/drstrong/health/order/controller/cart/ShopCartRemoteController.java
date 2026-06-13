package com.drstrong.health.order.controller.cart;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.cart.AddChineseMedicationCartRequest;
import com.drstrong.health.order.model.request.cart.CartInfoRequest;
import com.drstrong.health.order.model.request.cart.DeleteMedicationCartRequest;
import com.drstrong.health.order.model.response.cart.CartInfoResponse;
import com.drstrong.health.order.remote.api.cart.ShopCartRemoteApi;
import com.drstrong.health.order.service.cart.ShopCartRemoteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 购物车远程接口
 *
 * @author liuqiuyi
 * @date 2021/12/29 16:46
 */
@RestController
@RequestMapping("/inner/order/cart/remote")
@Slf4j
public class ShopCartRemoteController implements ShopCartRemoteApi {

    @Resource
    ShopCartRemoteService shopCartRemoteService;

    @Deprecated
    @Override
    public Boolean checkHasProduct(Long userId) {
        return Boolean.TRUE;
    }

    @Override
    public void addChineseMedicationCart(AddChineseMedicationCartRequest addCartRequest) {
        shopCartRemoteService.addChineseMedicationCart(addCartRequest);
    }

    /**
     * 清除购物车已过期且已求药的处方
     *
     * @param recomId
     */
    @Override
    public void deleteCartItemByRecomId(Long recomId) {
        shopCartRemoteService.deleteCartItemByRecomId(recomId);
    }

    @Override
    public void batchDeleteCartItem(DeleteMedicationCartRequest request) {
        shopCartRemoteService.batchDeleteCartItem(request);
    }

    @Override
    public Result<List<CartInfoResponse>> getCartInfo(CartInfoRequest cartInfoRequest) {
        return Result.success(shopCartRemoteService.getCartInfo(cartInfoRequest));
    }
}
