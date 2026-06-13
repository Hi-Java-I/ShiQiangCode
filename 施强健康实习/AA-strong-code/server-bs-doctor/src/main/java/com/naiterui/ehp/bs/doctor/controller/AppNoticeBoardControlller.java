package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.SendAppNoticeReq;
import com.naiterui.ehp.bs.doctor.service.AppNoticeBoardService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description AppNoticeBoardControlller
 * @since 2025/3/13
 */
@RestController
@RequestMapping("/app/noticeBoard")
public class AppNoticeBoardControlller {

    @Resource
    private AppNoticeBoardService appNoticeBoardService;

    /**
     * 保存医生通知
     *
     * @param sendAppNoticeReq
     * @return
     */
    @PostMapping("/saveProjectNotice")
    public Result<Void> saveProjectNotice(@RequestBody SendAppNoticeReq sendAppNoticeReq) {
        appNoticeBoardService.saveProjectNotice(sendAppNoticeReq);
        return Result.success();

    }

    /**
     * 更新医生通知已读状态
     *
     * @param noticeId
     * @return
     */
    @PostMapping("/updateRead")
    public Result<Void> updateNoticeRead(@RequestParam(value = "noticeId") Long noticeId) {
        appNoticeBoardService.updateNoticeRead(noticeId);
        return Result.success();

    }
}
