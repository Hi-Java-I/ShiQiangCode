package com.drstrong.health.common.ensure;


public class ReferenceParam extends BaseParam<Object> {
    public ReferenceParam(Object param) {
        super(param);
    }

    public BaseParam<Object> isNotNull() {
        result = param != null;
        return this;
    }

    public BaseParam<Object> isNull() {
        result = param == null;
        return this;
    }

    public BaseParam<Object> isInstanceOf(Class<?> classType) {
        result = classType.isAssignableFrom(param.getClass());
        return this;
    }
}
