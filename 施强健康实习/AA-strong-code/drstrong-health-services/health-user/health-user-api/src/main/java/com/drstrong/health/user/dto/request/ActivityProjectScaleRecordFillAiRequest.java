package com.drstrong.health.user.dto.request;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * ai自动识别线下填写记录request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:18 2025/3/16
 * @description ：ai自动识别线下填写记录request
 */
@Data
@Accessors(chain = true)
public class ActivityProjectScaleRecordFillAiRequest {

    /**
     * 量表填写记录id
     */
    private Long scaleResultId;

    /**
     * 项目编码
     */
    private String projectCode;

    /**
     * 图片url地址
     */
    private List<String> imageUrls;
}
