package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.doctor.reponse.NoticeMessageResponse;
import com.naiterui.ehp.bs.doctor.request.NoticeMessageQueryRequest;
import com.naiterui.ehp.bs.doctor.service.notify.INoticeMessageService;
import com.naiterui.ehp.bs.doctor.vo.PAMessageVo;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeTypeVO;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2025/4/27 09:26
 */
@Api(tags = "公告消息")
@RestController
@RequestMapping("/noticeMessage")
public class NoticeMessageController {

    @Resource
    private INoticeMessageService noticeMessageService;

    @ApiOperation("首页公告消息轮播列表")
    @GetMapping("/home")
    public Result<List<NoticeTypeVO>> homeList() {
        List<NoticeTypeVO> noticeTypeVOList = noticeMessageService.homeList();
        return Result.success(noticeTypeVOList);
    }

    @ApiOperation("公告消息页列表")
    @GetMapping("/list")
    public Result<NoticeMessageResponse> list() {
        NoticeMessageResponse response = noticeMessageService.list();
        return Result.success(response);
    }

    @ApiOperation("公告页列表分页")
    @PostMapping("/notice/page")
    public Result<PageResult<NoticeVO>> noticePage(@RequestBody NoticeMessageQueryRequest request) {
        PageResult<NoticeVO> page = noticeMessageService.noticePage(request);
        return Result.success(page);
    }

    @ApiOperation("公告已读")
    @GetMapping("/notice/read")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "公告id", required = false, dataType = "long", paramType = "query")
    })
    public Result<Void> noticeRead(@RequestParam(value = "id", required = false) Long id) {
        noticeMessageService.noticeRead(id);
        return Result.success();
    }

    @ApiOperation("消息页列表分页")
    @PostMapping("/message/page")
    public Result<PageResult<PAMessageVo>> messagePage(@RequestBody NoticeMessageQueryRequest request) {
        PageResult<PAMessageVo> page = noticeMessageService.messagePage(request);
        return Result.success(page);
    }

    @ApiOperation("消息已读")
    @GetMapping("/message/read")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "消息id", required = false, dataType = "long", paramType = "query")
    })
    public Result<Void> messageRead(@RequestParam(value = "id", required = false) Long id) {
        noticeMessageService.messageRead(Objects.isNull(id) ? null : Collections.singletonList(id));
        return Result.success();
    }

}
