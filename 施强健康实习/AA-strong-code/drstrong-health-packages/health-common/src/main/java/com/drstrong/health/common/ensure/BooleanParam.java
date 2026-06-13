package com.drstrong.health.common.ensure;


public class BooleanParam extends BaseParam<Boolean> {
    public BooleanParam(boolean param) {
        super(param);
    }

    public BaseParam<Boolean> isTrue() {
        result = param;
        return this;
    }

    public BaseParam<Boolean> isFalse() {
        result = !param;
        return this;
    }

}
