package com.naiterui.ehp.bs.cms.modules.app.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.modules.app.vo.FeedbackVO;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;


public interface FeedbackManagerService {
    /**
     * 条件查询医生反馈
     * @param feedbackVO
     * @return
     */
    Page<FeedbackVO> findByCondition(FeedbackVO feedbackVO);

    /**
     * 用户反馈导出
     * @param feedbackVO
     * @param response
     */
    void export(FeedbackVO feedbackVO, HttpServletResponse response) throws IOException;

    /**
     * 反馈详情
     * @param id
     * @return
     */
    FeedbackVO detail(Long id);
}
