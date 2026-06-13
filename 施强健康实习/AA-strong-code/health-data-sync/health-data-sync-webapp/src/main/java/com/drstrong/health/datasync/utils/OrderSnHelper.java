package com.drstrong.health.datasync.utils;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.product.model.enums.ErrorEnums;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.response.result.BusinessException;
import com.drstrong.health.product.util.DateUtil;
import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Objects;

import static com.drstrong.health.order.constants.constant.OrderConstant.SEQ_MAX_LEN;
import static com.drstrong.health.order.constants.constant.OrderConstant.USER_ID_LAST_CUT_LEN;

/**
 * @ClassName: OrderSnUtil
 * @Author:fant
 * @Description: 订单编号生成工具类
 * @Date:Create in 15:54 2021/12/16
 * @version: v1.0
 */
@Slf4j
@Component
public class OrderSnHelper {

	public static final String yyyyMMddHHmmss = "yyMMddHHmmss";

	public static final String yyyyMMdd_DF = "yyyyMMdd";

	@Resource
	private RedisUtils redisUtils;

	/**
	 * 订单类型（2位）+日期+userId后4位+自增编号
	 * <p> 拷贝的 mall-order 服务的订单生成方式 </>
	 *
	 * @return 订单号
	 */
	public String getOrderSn(OrderTypeEnum orderTypeEnum, Long userId) {
		StringBuilder orderSn = new StringBuilder();
		// 时间戳(8位)
		LocalDateTime now = LocalDateTime.now();
		String dateTimeString = LocalDateTimeUtil.format(now, yyyyMMddHHmmss);
		// 这里修改为西药父订单 24 开头,主要是为了兼容之前代码的判断逻辑
		orderSn.append(String.format("2%d", orderTypeEnum.getCode()));
		orderSn.append(dateTimeString);

		String dateString = LocalDateTimeUtil.format(now, yyyyMMdd_DF);
		// 订单类型(2位)
		long incrment = redisUtils.incr(RedisKeyUtils.getUnReflectKey(dateString), 1);
		redisUtils.expire(RedisKeyUtils.getUnReflectKey(dateString), RedisKeyUtils.ORDER_SN_EXPIRE);
		String userIdLastFour = String.format("%04d", userId);
		if (userIdLastFour.length() > USER_ID_LAST_CUT_LEN) {
			userIdLastFour = userIdLastFour.substring(userIdLastFour.length() - USER_ID_LAST_CUT_LEN);
		}
		orderSn.append(userIdLastFour);

		String sequenceNumber = String.format("%03d", incrment);
		if (sequenceNumber.length() > SEQ_MAX_LEN) {
			sequenceNumber = sequenceNumber.substring(sequenceNumber.length() - SEQ_MAX_LEN);
		}
		orderSn.append(sequenceNumber);

		log.debug("生成新的订单号，订单号类型:{} 订单号:{}", orderTypeEnum, orderSn);
		return orderSn.toString();
	}

	/**
	 * 获取 spuCode
	 * <p> 参照之前的写法 </>
	 *
	 * @author liuqiuyi
	 * @date 2022/8/1 21:41
	 */
    public String getNextSkuCode(ProductTypeEnum productTypeEnum, Long oldProductId) {
        if (Objects.isNull(productTypeEnum)) {
            throw new BusinessException(ErrorEnums.PARAM_IS_NOT_NULL);
        }
        StringBuilder number = new StringBuilder();
        number.append(productTypeEnum.getMark());
        number.append(DateUtil.formatDate(new Date(), "yyMMdd"));
        long serialNumber = redisUtils.incr(com.drstrong.health.product.util.RedisKeyUtils.getSerialNum(), 1);
        number.append(String.format("%05d", serialNumber));
        number.append("-");
        long codeNumber = redisUtils.incr(com.drstrong.health.product.util.RedisKeyUtils.getSkuNum(oldProductId), 1);
        number.append(codeNumber);
        return number.toString();
    }
}
