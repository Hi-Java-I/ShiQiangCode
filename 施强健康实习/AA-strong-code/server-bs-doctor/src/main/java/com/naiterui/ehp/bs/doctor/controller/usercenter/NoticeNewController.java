package com.naiterui.ehp.bs.doctor.controller.usercenter;

import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bs.doctor.service.notify.INoticeNewService;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeTypeVO;
import com.naiterui.ehp.bs.doctor.vo.notice.NoticeVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Range;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zws
 * 系统消息通知 new
 */
@Slf4j
@Api(tags = "notice")
@Validated
@RestController
@RequestMapping("/notice/new")
public class NoticeNewController {

    @Autowired
    private INoticeNewService noticeNewService;

    @ApiOperation("系统消息类型列表")
    @GetMapping("/type/list")
    public Result<List<NoticeTypeVO>> getTypeList() throws Exception {
        Long userId = UserUtil.getUserId();
        log.info("系统消息类型列表userId:{}", userId);
        List<NoticeTypeVO> noticeTypeVOList = noticeNewService.getTypeList(userId);
        return Result.success(noticeTypeVOList);
    }

    @ApiOperation("通知列表（目前近支持运营活动，需要其他通知数据迁移过来）")
    @GetMapping("/detail/list")
    public Result<PageResult<NoticeVO>> getDetailList(@NotNull(message = "noticeType不能为空") @Range(min = 3, max = 6, message = "noticeType参数不符合") @RequestParam("noticeType") Integer noticeType,
                                                      PageRequestDTO pageRequestDTO) {
        Long userId = UserUtil.getUserId();
        log.info("系统消息类型列表userId:{}, noticeType:{}", userId, noticeType);
        PageResult<NoticeVO> noticePageVO = noticeNewService.getDetailList(userId, noticeType, pageRequestDTO);
        return Result.success(noticePageVO);
    }
}
