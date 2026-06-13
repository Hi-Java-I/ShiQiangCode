package com.drstrong.health.common.ensure;

import java.util.Collection;

/**
 *  方法入参校验工具
 *  Ensure.that(param).isNotNullOrEmpty().orThrowParameterException("param为空");
 */
public class Ensure {
    private Ensure() {
    }

    public static BooleanParam that(boolean booleanValue) {
        return new BooleanParam(booleanValue);
    }

    public static EnumParam that(Enum<?> enumValue) {
        return new EnumParam(enumValue);
    }

    public static IntegerParam that(int num) {
        return new IntegerParam(num);
    }

    public static ReferenceParam that(Object refObj) {
        return new ReferenceParam(refObj);
    }

    public static CollectionParam that(Collection collection) {
        return new CollectionParam(collection);
    }

    public static StringParam that(String text) {
        return new StringParam(text);
    }
}
