package com.naiterui.ehp.bs.doctor.utils.collectors;

import java.math.BigDecimal;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/16
 */
@FunctionalInterface
public interface ToBigDecimalFunction<T> {
    BigDecimal applyAsBigDecimal(T value);
}
