package com.drstrong.health.order.utils;


import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @ClassName: OrderProductsVO
 * @Author:fant
 * @Description: 计算相关工具类
 * @Date:Create in 16:00 2021/12/2
 * @version: v1.0.0
 */
public class NumberUtils implements Serializable {

	private static final long serialVersionUID = -5150959497544913041L;

	private static BigDecimal hundred = new BigDecimal("100");
	static BigDecimal thousand = new BigDecimal("1000");

	/**
	 * 计算BigDecimal之和
	 * @param value1
	 * @param value2
	 * @return
	 */
	public static BigDecimal bigDecimalAdd(BigDecimal value1, BigDecimal value2) {
		if (null == value1) {
			value1 = BigDecimal.ZERO;
		}
		if(null == value2){
			value2 = BigDecimal.ZERO;
		}
		return value1.add(value2);
	}

	/**
	 * 计算BigDecimal之积
	 * @param value1
	 * @param value2
	 * @return
	 */
	public static BigDecimal bigDecimalMultiply(BigDecimal value1, Integer value2) {
		if (null == value1) {
			value1 = BigDecimal.ZERO;
		}
		if(null == value2){
			value2 = 0;
		}
		BigDecimal v2 = new BigDecimal(value2);
		return value1.multiply(v2);
	}

	/**
	 * 计算BigDecimal之积
	 * @param value1
	 * @param value2
	 * @return
	 */
	public static BigDecimal bigDecimalMultiply(BigDecimal value1, BigDecimal value2) {
		if (null == value1) {
			value1 = BigDecimal.ZERO;
		}
		if(null == value2){
			value2 = BigDecimal.ZERO;
		}
		return value1.multiply(value2).setScale(2, BigDecimal.ROUND_HALF_UP);
	}

	public static BigDecimal bigDecimalDivide(BigDecimal value1, BigDecimal value2, int newScale) {
		if (null == value1) {
			value1 = BigDecimal.ZERO;
		}
		if (null == value2) {
			value2 = BigDecimal.ZERO;
		}
		return value1.divide(value2).setScale(newScale, RoundingMode.HALF_UP);
	}


	public static BigDecimal bigDecimalSubtract(BigDecimal value1, BigDecimal value2) {
		if (null == value1) {
			value1 = BigDecimal.ZERO;
		}
		if (null == value2) {
			value2 = BigDecimal.ZERO;
		}
		return value1.subtract(value2);
	}




	/**
	 * 比较两个bigDecimal
	 * v1<v2 -1 true 包邮
	 * v1=v2 0 true 包邮
	 * v1>v2 1 false 不包邮
	 * @param value1
	 * @param value2
	 * @return 包邮
	 */
	public static boolean compareBigDecimal(BigDecimal value1, BigDecimal value2) {
		if (null == value1) {
			return false;
		}
		if (null == value2) {
			return false;
		}
		return value1.compareTo(value2) < 1;
	}


	/**
	 * 比较两个bigDecimal是否相等
	 * v1<v2 -1 false
	 * v1=v2 0 true
	 * v1>v2 1 false
	 * @param value1
	 * @param value2
	 * @return
	 */
	public static boolean equalBigDecimal(BigDecimal value1, BigDecimal value2) {
		if (null == value1) {
			return false;
		}
		if (null == value2) {
			return false;
		}
		return 0 == value1.compareTo(value2);
	}


	public static Integer bigDecimalYuanToIntegerCents(BigDecimal yuan){
		if(null == yuan){
			return 0;
		}
		return yuan.multiply(hundred).intValue();
	}


	public static BigDecimal integerCentsToYuanBigDecimal(Integer fen){
		if(null == fen){
			return BigDecimal.ZERO;
		}
		BigDecimal yuan = BigDecimal.valueOf(fen).divide(hundred);
		return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
	}


	public static BigDecimal bigDecimalCentsToYuanBigDecimal(BigDecimal fen){
		if(null == fen){
			return BigDecimal.ZERO;
		}
		BigDecimal yuan = fen.divide(hundred);
		return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
	}

	public static Long bigDecimalToLong(BigDecimal value){
		if(null == value){
			return 0L;
		}
		return value.multiply(hundred).longValue();
	}

	public static BigDecimal mg2g(Integer mg) {
		BigDecimal yuan = BigDecimal.valueOf(mg).divide(thousand);
		return yuan.setScale(2, 4);
	}

}
