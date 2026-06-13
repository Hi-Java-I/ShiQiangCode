package com.naiterui.ehp.bs.recommend.controller.request;

import lombok.Data;

@Data
public class SearchDiagnosisRequest {

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * skuId
     */
    private String skuIds;

    /**
     * 是否中医诊断
     */
    private Integer chineseMedicine;
}
