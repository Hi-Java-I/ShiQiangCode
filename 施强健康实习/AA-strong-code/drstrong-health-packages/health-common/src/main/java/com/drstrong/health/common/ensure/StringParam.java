package com.drstrong.health.common.ensure;

import org.apache.commons.lang3.StringUtils;


public class StringParam extends BaseParam<String> {
    public StringParam(String param) {
        super(param);
    }

    public BaseParam<String> equalWith(String operand) {
        result = StringUtils.equals(param, operand);
        return this;
    }

    public BaseParam<String> isNotNullOrEmpty() {
        result = StringUtils.isNotBlank(param);
        return this;
    }

    public BaseParam<String> isNotNull() {
        result = param != null;
        return this;
    }

    public BaseParam<String> hasLengthBetween(int minLength, int maxLength) {
        result = minLength < param.length() && param.length() < maxLength;
        return this;
    }

    public BaseParam<String> isInteger() {
        try {
            Integer.parseInt(param);
            result = true;
        } catch (Exception e) {
            result = false;
        }
        return this;
    }
}
