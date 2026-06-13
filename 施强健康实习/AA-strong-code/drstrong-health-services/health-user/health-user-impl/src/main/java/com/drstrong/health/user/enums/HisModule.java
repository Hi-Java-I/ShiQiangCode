package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum HisModule {
    CASE("case", "病历");

    String key;
    String desc;
}
