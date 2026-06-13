package com.drstrong.health.assistant.model.response;

import com.drstrong.health.assistant.model.dto.GroupReadDetail;
import lombok.Data;

import java.util.List;

/**
 * @Author qjf
 * @Date 2025/01/06/17:40
 */
@Data
public class CheckMultiGroupReadResponse {
    private List<GroupReadDetail> details;
    private Boolean allRead;  // 是否全部已读
}