package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum HisDockingStatus {
    STATUS_UNAUTHORIZED(0, "未授权"),
    STATUS_PASS(1, "授权通过");

    Integer value;
    String desc;
}