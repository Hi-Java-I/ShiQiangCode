package com.drstrong.health.im.api;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.im.service.IImGroupNoticeService;
import com.drstrong.health.imapi.domain.vo.GroupNoticeVO;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 群组通知 前端控制器
 * </p>
 *
 * @author lx
 * @since 2021-11-01
 */
@Api(tags = "服务间rpc接口-群组管理")
@RestController
@RequestMapping("/im/inner/group-notice")
public class ImGroupNoticeApi {
    @Autowired
    IImGroupNoticeService iImGroupNoticeService;

    /**
     * 我的通知列表（分页）
     *
     * @param current
     * @param size
     * @param userType 用户类型 ：0患者，1医生，6医助
     * @param userUcId 用户中心id
     * @return {@link CommonResponse< PageResult< GroupNoticeVO>>}
     * @author lx
     * @date 2021/11/2 10:25
     */
    @GetMapping("/my-page")
    public CommonResponse<PageResult<GroupNoticeVO>> pageMyNotice(
            @RequestParam(value = "current", defaultValue = "1", required = false) Integer current,
            @RequestParam(value = "size", defaultValue = "10", required = false) Integer size,
            @RequestParam("userType") Integer userType,
            @RequestParam("userUcId") Long userUcId) {
        return iImGroupNoticeService.pageMyNotice(current, size, userType, userUcId);
    }

    /**
     * 我的通知列表（不分页）
     *
     * @param userType 用户类型 ：0患者，1医生，6医助
     * @param userUcId 用户中心id
     * @return {@link CommonResponse<List<GroupNoticeVO>>}
     * @author lx
     * @date 2021/11/2 10:25
     */
    @GetMapping("/my-list")
    public CommonResponse<List<GroupNoticeVO>> listMyNotice(@RequestParam("userType") Integer userType, @RequestParam("userUcId") Long userUcId) {
        return iImGroupNoticeService.listMyNotice(userType, userUcId);
    }


    @GetMapping("/detail")
    public CommonResponse<GroupNoticeVO> noticeDetail(@RequestParam("noticeId") Long noticeId) {
        return iImGroupNoticeService.noticeDetail(noticeId);
    }


    @GetMapping("/detailByIds")
    public CommonResponse<List<GroupNoticeVO>> noticeDetailByIds(@RequestBody List<Long> noticeIds) {
        return iImGroupNoticeService.noticeDetailByIds(noticeIds);
    }


    /**
     * 我的未读消息列表
     *
     * @param userType 用户类型 ：0患者，1医生，6医助
     * @param userUcId 用户中心id
     * @return {@link CommonResponse<List<GroupNoticeVO>>}
     * @author lx
     * @date 2021/11/2 10:35
     */
    @GetMapping("/my-unread")
    public CommonResponse<List<GroupNoticeVO>> listMyUnreadNotice(@RequestParam("userType") Integer userType, @RequestParam("userUcId") Long userUcId) {
        return iImGroupNoticeService.listMyUnreadNotice(userType, userUcId);
    }

    /**
     * 我的未读消息个数
     *
     * @param userType 用户类型 ：0患者，1医生，6医助
     * @param userUcId 用户中心id
     * @return {@link CommonResponse<Integer>}
     * @author lx
     * @date 2021/11/2 10:35
     */
    @GetMapping("/count-my-unread")
    public CommonResponse<Integer> countMyUnreadNotice(@RequestParam("userType") Integer userType, @RequestParam("userUcId") Long userUcId) {
        return iImGroupNoticeService.countMyUnreadNotice(userType, userUcId);
    }

    /**
     * 根据通知id批量更新通知状态为已读
     *
     * @param noticeIds
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/6 17:10
     */
    @PostMapping("/read-by-ids")
    public CommonResponse<Void> makeNoticeReadByIds(@RequestBody List<Long> noticeIds) {
        return iImGroupNoticeService.makeNoticeReadByIds(noticeIds);
    }


    /**
     * 根据用户中心id批量更新通知状态为已读
     *
     * @param userType
     * @param userUcId
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/6 17:12
     */
    @PostMapping("/read-by-user-id")
    public CommonResponse<Void> makeNoticeReadByUcUserId(@RequestParam("userType") Integer userType, @RequestParam("userUcId") Long userUcId) {
        return iImGroupNoticeService.makeNoticeReadByUcUserId(userType,userUcId);
    }

    /**
     * 查询在申请中的groupIds
     *
     * @param userId
     * @param identityType
     * @return
     */
    @GetMapping(value = "/get-applied-groupIds")
    CommonResponse<List<String>> getAppliedGroupIds(@RequestParam("userId") Long userId,
                                                    @RequestParam("identityType") Integer identityType) {
        return iImGroupNoticeService.getAppliedGroupIds(userId, identityType);
    }


    /**
     * 使通知失效
     *
     * @param noticeId
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/25 15:46
     */
    @PostMapping("/invalid")
    public CommonResponse<Void> makeNoticeInvalid(@RequestParam("noticeId") Long noticeId) {
        return iImGroupNoticeService.makeNoticeInvalid(noticeId);
    }


    /**
     * 更新通知状态
     * @param noticeId
     * @param status  通知状态：0无，1待处理，2同意，3拒绝，4超时自动取消
     * @return
     */
    @GetMapping("/updateNoticeStatus")
    public CommonResponse<Void> updateNoticeStatus(@RequestParam("noticeId") Long noticeId, @RequestParam("status") Integer status) {
        return iImGroupNoticeService.updateNoticeStatus(noticeId, status);
    }

}
