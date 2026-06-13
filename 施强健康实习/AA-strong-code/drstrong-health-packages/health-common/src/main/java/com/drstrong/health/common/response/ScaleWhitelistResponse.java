package com.drstrong.health.common.response;

import com.drstrong.health.common.config.ScaleWhiteImglistConfig;
import lombok.Data;

import java.util.List;

@Data
public class ScaleWhitelistResponse {
    private boolean inWhitelist;
    private String surveyTitle;
    private String banner;
    private String richText;
    private String surveyIntro;

    private List<String> bannerList;
    private List<ScaleWhiteImglistConfig> imgList;
    private List<String> contentList;
    private String detailJson;
}
