package com.drstrong.health.common.ensure;

import org.springframework.util.CollectionUtils;

import java.util.Collection;


public class CollectionParam extends BaseParam<Collection> {

    public CollectionParam(Collection param) {
        super(param);
    }

    public BaseParam<Collection> isNotEmpty() {
        result = !CollectionUtils.isEmpty(param);
        return this;
    }

    public BaseParam<Collection> isEmpty() {
        result = CollectionUtils.isEmpty(param);
        return this;
    }
}
