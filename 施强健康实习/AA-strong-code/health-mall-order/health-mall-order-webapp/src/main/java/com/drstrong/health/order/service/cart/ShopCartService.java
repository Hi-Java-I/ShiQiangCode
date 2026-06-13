package com.drstrong.health.order.service.cart;

import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.dao.mysql.OmsOrderShopCartItemDO;
import com.drstrong.health.order.dao.mysql.OrderShopCartDO;
import com.drstrong.health.order.model.dto.ShopCartProductDTO;
import com.drstrong.health.order.model.old.prescription.CartPrescriptionDTO;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.request.cart.AddCartRequest;
import com.drstrong.health.order.model.request.cart.AddChineseMedicationCartRequest;
import com.drstrong.health.order.model.request.cart.CalPriceRequest;
import com.drstrong.health.order.model.request.cart.CartQuestRequest;
import com.naiterui.ehp.bp.bo.b2c.mall.MallPrescriptionCartVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 购物车 service
 *
 * @author liuqiuyi
 * @date 2021/12/21 20:47
 */
public interface ShopCartService {
	/**
	 * 查询用户购物车的公共方法
	 *
	 * @param cartQuestRequest 查询参数
	 * @return 购物车信息
	 * @author liuqiuyi
	 * @date 2021/12/21 20:57
	 */
	List<OrderShopCartDO> listByParam(CartQuestRequest cartQuestRequest);


	/**
	 * 根据操作类型更新购物车删除状态
	 * @param prescriptionIds
	 * @param operaType
	 */
	void updateDelFlagByOperaType(Set<Long> prescriptionIds, Integer operaType);


	/**
	 * 添加中药至购物车
	 * @param request
	 */
	void addChineseMedicationCart(AddChineseMedicationCartRequest request);

	/**
	 * 查询用户可以购买的购物车信息
	 * <p/>如果是中西药处方,会过滤掉已过期的处方
	 *
	 * @author liuqiuyi
	 * @date 2023/9/19 16:47
	 */
	List<OrderShopCartDO> queryUserCanByItem(Long userId, Set<Long> cartIds);

	List<OrderShopCartDO> queryUserCanByItemV2(Long userId, Set<Long> cartIds);

	/**
	 * 批量插入
	 *
	 * @author liuqiuyi
	 * @date 2023/10/24 15:22
	 */
	void batchInsert(List<OrderShopCartDO> orderShopCartDOList);

	CartPrescriptionDTO getPrescriptionInfoByCartIds(Set<Long> cartItemIdList);
}
