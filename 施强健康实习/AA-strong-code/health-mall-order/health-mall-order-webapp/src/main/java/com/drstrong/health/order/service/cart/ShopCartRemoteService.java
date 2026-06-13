package com.drstrong.health.order.service.cart;

import com.drstrong.health.order.model.request.cart.AddChineseMedicationCartRequest;
import com.drstrong.health.order.model.request.cart.CartInfoRequest;
import com.drstrong.health.order.model.request.cart.DeleteMedicationCartRequest;
import com.drstrong.health.order.model.response.cart.CartInfoResponse;

import java.util.List;

/**
 * 购物车远程 service
 *
 * @author liuqiuyi
 * @date 2021/12/29 16:49
 */
public interface ShopCartRemoteService {

	void addChineseMedicationCart(AddChineseMedicationCartRequest request);

    void deleteCartItemByRecomId(Long recomId);

    void batchDeleteCartItem(DeleteMedicationCartRequest request);

    List<CartInfoResponse> getCartInfo(CartInfoRequest cartInfoRequest);
}
