package com.drstrong.health.order.controller.exception;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcj
 * @date 2021/3/30
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ArgumentInvalidResult {

    private String field;
    private Object rejectedValue;
    private String defaultMessage;
}
