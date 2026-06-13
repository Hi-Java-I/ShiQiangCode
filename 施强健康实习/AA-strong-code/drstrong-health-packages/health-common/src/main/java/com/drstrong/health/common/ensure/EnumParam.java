package com.drstrong.health.common.ensure;


public class EnumParam extends BaseParam<Enum> {
    public EnumParam(Enum param) {
        super(param);
    }

    public BaseParam<Enum> equalWith(Enum<?> operand) {
        result = param.equals(operand);
        return this;
    }

    public BaseParam<Enum> isNotNull() {
        result = param != null;
        return this;
    }
}
