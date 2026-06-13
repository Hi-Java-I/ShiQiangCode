package com.drstrong.health.order.remote.api.cart;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.cart.AddChineseMedicationCartRequest;
import com.drstrong.health.order.model.request.cart.CartInfoRequest;
import com.drstrong.health.order.model.request.cart.DeleteMedicationCartRequest;
import com.drstrong.health.order.model.response.cart.CartInfoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 购物车远程接口
 *
 * @author liuqiuyi
 * @date 2021/12/22 20:46
 */
@FeignClient(value = "health-mall-order", path = "/inner/order/cart/remote")
public interface ShopCartRemoteApi {

	/**
	 * 判断购物车中是否存在未购买商品
	 *
	 * @param userId 用户 id
	 * @return 是否有未购买商品
	 * @author liuqiuyi
	 * @date 2021/12/22 20:53
	 */
	@GetMapping("/check/has/product")
	Boolean checkHasProduct(@RequestParam("userId") Long userId);


	/**
	 * 中药处方添加购物车
	 * @param addCartRequest
	 */
	@PostMapping("/add/chinese-medication")
	void addChineseMedicationCart(@RequestBody AddChineseMedicationCartRequest addCartRequest);

	@GetMapping("/delete/byRecomId")
	void deleteCartItemByRecomId(@RequestParam("recomId") Long recomId);

	@PostMapping("/batch/deleteCartItem")
	void batchDeleteCartItem(@RequestBody DeleteMedicationCartRequest request);

	@PostMapping("/getCartInfo")
	Result<List<CartInfoResponse>> getCartInfo(@RequestBody CartInfoRequest cartInfoRequest);
}
