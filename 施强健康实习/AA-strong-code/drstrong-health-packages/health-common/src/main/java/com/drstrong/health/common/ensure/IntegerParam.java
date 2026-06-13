package com.drstrong.health.common.ensure;


public class IntegerParam extends BaseParam<Integer> {
    public IntegerParam(Integer param) {
        super(param);
    }

    public BaseParam<Integer> isGt(int operand) {
        result = param > operand;
        return this;
    }

    public BaseParam<Integer> isGte(int operand) {
        result = param >= operand;
        return this;
    }

    public BaseParam<Integer> equalWith(int operand) {
        result = param == operand;
        return this;
    }

    public BaseParam<Integer> isLt(int operand) {
        result = param < operand;
        return this;
    }

    public BaseParam<Integer> isLte(int operand) {
        result = param <= operand;
        return this;
    }

    public BaseParam<Integer> isInRange(int min, int max) {
        result = min < param && param < max;
        return this;
    }
}
