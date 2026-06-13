package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bp.support.exception.ResponseVO;

import java.util.List;

/**
 * 中药常用枚举service
 */
public interface IChineseCustomEnumService {

    ResponseVO<List<String>> list(Integer code);
}
