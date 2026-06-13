package com.drstrong.health.order.constants.enums;

import com.drstrong.health.common.exception.BusinessException;
import com.google.common.collect.Sets;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

/**
 * 购物车商品类型枚举
 *
 * @author liuqiuyi
 * @date 2021/12/21 21:10
 */
public enum CartProductTypeEnum {
	/**
	 *
	 */
	PRODUCT(0, "商品"),
	WEST_MEDICINE(1, "西药处方"),
	CHINESE_MEDICINE(2, "中药处方"),
	HEALTH_AID(3, "健康辅助方"),
	VIRTUAL_PRODUCT(9, "虚拟商品"),
	AGREEMENT_PRESCRIPTION(21, "协定方"),
	;

	private Integer code;

	private String value;

	/**
	 * 有过期时间的商品类型
	 *
	 * @author liuqiuyi
	 * @date 2024/3/4 19:20
	 */
	private static final Set<Integer> HAS_EXPIRATION_TIME = Sets.newHashSet(WEST_MEDICINE.getCode(), CHINESE_MEDICINE.getCode(), AGREEMENT_PRESCRIPTION.getCode());

	/**
	 * 判断传入的商品类型,是否存在过期时间
	 *
	 * @author liuqiuyi
	 * @date 2024/3/4 19:21
	 */
	public static Boolean checkHasExpirationTime(Integer code) {
		return Objects.nonNull(code) && HAS_EXPIRATION_TIME.contains(code);
	}

    public static CartProductTypeEnum getEnumByCode(Integer code) {
		return Stream.of(CartProductTypeEnum.values())
				.filter(cartProductTypeEnum -> Objects.equals(cartProductTypeEnum.getCode(), code))
				.findFirst().orElseThrow(() -> new BusinessException("未找到对应的购物车商品类型"));
    }

	CartProductTypeEnum(Integer code, String value) {
		this.code = code;
		this.value = value;
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}
}
