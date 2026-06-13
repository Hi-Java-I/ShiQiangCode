package com.drstrong.health.assistant.model.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description GuideGroupInfoVO
 * @since 2024/12/25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GuideGroupInfoVO {

    private String groupId;

    private Integer groupType;

    private String doctorName;
}
