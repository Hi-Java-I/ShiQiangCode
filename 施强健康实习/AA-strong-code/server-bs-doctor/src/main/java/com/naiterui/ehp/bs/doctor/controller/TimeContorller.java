package com.naiterui.ehp.bs.doctor.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;

/**
 * <pre>
 *
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/7/2 下午4:09
 * @since 1.0.0
 */
@RestController
public class TimeContorller {

    /**
     * 获取时间戳
     *
     * @return
     */
    @RequestMapping("/time.jsp")
    public ResponseVO<Long> time() {
        return PublicService.returnResponseVO(System.currentTimeMillis());
    }
}
