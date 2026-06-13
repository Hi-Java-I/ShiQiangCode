package com.drstrong.health.imapi.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * @author huangpeng
 * @description UpdateChatSummaryImageVO
 * @since 2024/12/12
 */
@Data
public class UpdateChatSummaryImageVO {

    private String chatSummaryId;

    private List<String> imageList;
}
