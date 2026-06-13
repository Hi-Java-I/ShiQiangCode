package com.drstrong.health.third.party.model.supplier.zb.enums;

import lombok.Getter;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * @author liuqiuyi
 * @date 2023/7/12 11:45
 */
@Getter
public enum AgencyEnum {

    HAI_NAN(1, "海南施强互联网医院"),
    TONG_LU(2, "桐庐施强互联网医院"),
    ;

    private final Integer agencyId;

    private final String agencyName;

    AgencyEnum(Integer agencyId, String agencyName) {
        this.agencyId = agencyId;
        this.agencyName = agencyName;
    }

    public static AgencyEnum getEnumByCode(Integer code) {
        return (AgencyEnum) Stream.of(values()).filter((agencyEnum) -> {
            return Objects.equals(agencyEnum.getAgencyId(), code);
        }).findFirst().orElse(null);
    }
}
