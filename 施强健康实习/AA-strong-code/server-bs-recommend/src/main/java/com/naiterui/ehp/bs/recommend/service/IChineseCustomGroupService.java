package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomGroupAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseCustomGroupVO;

import java.util.List;

/**
 * 中药常用方分组service
 */
public interface IChineseCustomGroupService {

    /**
     * 添加中药常用方分组
     * @param addVO
     * @return
     */
    ResponseVO<Boolean> add(ChineseCustomGroupAddVO addVO);

    /**
     * 中药常用方分组列表
     * @param doctorId
     * @return
     */
    ResponseVO<List<ChineseCustomGroupVO>> list(Long doctorId);
}
