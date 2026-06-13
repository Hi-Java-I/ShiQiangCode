package com.drstrong.health.imapi.domain.vo;

import lombok.Data;

import java.util.Set;

@Data
public class GroupRecoveryVO {
    private Set<String> successGroupIds;
    private Set<String> failGroupIds;
}
