package com.naiterui.ehp.bs.cms.modules.doctorLabel.request;

import lombok.Data;

import java.time.LocalDateTime;

/**
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/1/18
 */
@Data
public class LabelJobRequest {
    /**
     * 统计时间：1-今日，2-上周，3-上月
     */
    private String labelType;

    /**
     * 统计表表名
     */
    private String tableNameType;

    /**
     * 统计时间
     */
    private LocalDateTime statDateTime;

    /**
     * 标签名
     */
    private String labelName;
}
