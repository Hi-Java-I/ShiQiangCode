package com.drstrong.health.common.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 随访旧问卷信息
 * @author: wuheng
 * @decription:
 * @date: 2025/8/7 20:51
 */
@Data
public class SurveyInfoResponse implements Serializable {
    private static final long serialVersionUID = 7353861028113726030L;

    private Long id;
    /**
     * 随访量表ID
     */
    private Long surveyId;
    /**
     * 随访量表名称
     */
    private String surveyName;
    /**
     * 随访量表地址
     */
    private String surveyUrl;
}
