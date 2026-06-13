package com.drstrong.health.user.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/4/11
 */
@Data
@NoArgsConstructor
public class UserSearchRequest {

    private List<Long> ucUserIds;

    private Integer inviterAccountType;

    private Integer userSource;

    private List<Integer> userSourceList;

    private Date starTime;

    private Date endTime;

    public UserSearchRequest(List<Long> ucUserIds, Integer inviterAccountType, Date starTime, Date endTime) {
        this.ucUserIds = ucUserIds;
        this.inviterAccountType = inviterAccountType;
        this.starTime = starTime;
        this.endTime = endTime;
    }
}
