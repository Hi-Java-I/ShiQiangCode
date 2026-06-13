package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bs.recommend.vo.RecommendInfoVO;

import java.util.List;
import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/9/11
 */
public interface IRecommendCalculateService {

    List<String> getBusinessByScene(String businessScene);

    Map<Long, RecommendInfoVO> getRecommendInfoByBusinessIds(List<Long> businessIds);
}
