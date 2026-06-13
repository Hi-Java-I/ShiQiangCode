package com.drstrong.health.im.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PrivateChatGroupBdDTO {

    /**
     * 群组id
     */
    private String groupId;

    /**
     * groupBusinessId
     */
    private String groupBusinessId;

    /**
     * bdId
     */
    private List<Long> bdId;


    /**
     * 辅助号用户中心ID
     */
    private List<Long> helperUcId;
}
