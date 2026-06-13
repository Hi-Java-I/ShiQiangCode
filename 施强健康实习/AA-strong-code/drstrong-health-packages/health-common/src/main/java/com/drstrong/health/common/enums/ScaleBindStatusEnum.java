package com.drstrong.health.common.enums;

import lombok.Getter;
@Getter
public enum ScaleBindStatusEnum {
     WAIT_BIND(0,"待绑定"),
     BINDING(1,"绑定中"),
     SUCCESS_BIND(2,"绑定成功"),
     NO_TREATMENT(3,"未接诊");

     private final Integer value;
     private final String description;

    ScaleBindStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

}
