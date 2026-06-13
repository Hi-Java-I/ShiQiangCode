package com.drstrong.health.user.dto.request.contract;

import lombok.Data;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/1
 */
@Data
public class AccountReSignRequest {

    private List<Long> ucUserIds;

    private Integer agencyId;

    /**
     * 调用标识
     */
    private Integer flag = 0;

    private Integer stage = 0;
}
