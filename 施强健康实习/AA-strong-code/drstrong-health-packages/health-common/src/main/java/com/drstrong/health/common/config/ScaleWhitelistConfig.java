package com.drstrong.health.common.config;

import lombok.Data;

import java.util.List;

@Data
public class ScaleWhitelistConfig {
    private Long scaleId;
    private String surveyTitle;
    private String banner;
    private String richText;
    private String surveyIntro;

    private List<String> bannerList;
    private List<ScaleWhiteImglistConfig> imgList;
    private List<String> contentList;
    private String detailJson;
}
