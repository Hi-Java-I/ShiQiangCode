package com.drstrong.health.im.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.im.domain.entity.ImGroupNotice;
import com.drstrong.health.imapi.domain.dto.GroupOperateRecordDTO;
import com.drstrong.health.imapi.domain.vo.GroupNoticeVO;

import java.util.List;

/**
 * <p>
 * 群组通知 服务类
 * </p>
 *
 * @author lx
 * @since 2021-11-01
 */
public interface IImGroupNoticeService extends IService<ImGroupNotice> {

    /**
     * 我的通知列表（分页）
     *
     * @param current
     * @param size
     * @param userType 用户类型 ：0患者，1医生，6医助
     * @param userUcId 用户中心id
     * @return {@link CommonResponse< PageResult< GroupNoticeVO>>}
     * @author lx
     * @date 2021/11/2 19:28
     */
    CommonResponse<PageResult<GroupNoticeVO>> pageMyNotice(Integer current, Integer size, Integer userType, Long userUcId);

    /**
     * 我的通知列表（不分页）
     *
     * @param userType 用户类型 ：0患者，1医生，6医助
     * @param userUcId 用户中心id
     * @return {@link CommonResponse< PageResult< GroupNoticeVO>>}
     * @author lx
     * @date 2021/11/2 19:30
     */
    CommonResponse<List<GroupNoticeVO>> listMyNotice(Integer userType, Long userUcId);


    /**
     * 通知详情
     * @param noticeId
     * @return
     */
    CommonResponse<GroupNoticeVO> noticeDetail(Long noticeId);



    CommonResponse<List<GroupNoticeVO>> noticeDetailByIds(List<Long> noticeIds);

    /**
     * 我的未读消息 列表
     *
     * @param userType 用户类型 ：0患者，1医生，6医助
     * @param userUcId 用户中心id
     * @return {@link CommonResponse< List< GroupNoticeVO>>}
     * @author lx
     * @date 2021/11/2 10:35
     */
    CommonResponse<List<GroupNoticeVO>> listMyUnreadNotice(Integer userType, Long userUcId);

    /**
     * 我的未读消息个数
     *
     * @param userType 用户类型 ：0患者，1医生，6医助
     * @param userUcId 用户中心id
     * @return {@link CommonResponse< Integer>}
     * @author lx
     * @date 2021/11/2 10:35
     */
    CommonResponse<Integer> countMyUnreadNotice(Integer userType, Long userUcId);


    /**
     * 为群成员每人发送透传消息
     * @param groupId
     * @param dto
     * @param action
     * @param content
     */
    void sendCmdMessageToEveryone(String groupId, GroupOperateRecordDTO dto, Integer action, String content);

    /**
     * 解散群时，为群成员每人生成通知,并发送透传消息
     *
     * @param dto
     * @param operateRecordId 操作记录id
     * @author lx
     * @date 2021/11/4 11:01
     */
    void generateNoticeForEveryoneWhenDismiss(GroupOperateRecordDTO dto, Long operateRecordId);


    /**
     * 设置管理员时为每个人生成通知
     * @param dto
     * @param operateRecordId
     */
    void generateNoticeForEveryoneWhenSetAdmin(GroupOperateRecordDTO dto, Long operateRecordId, String content);

    /**
     * 处理申请入群时，生成通知
     *
     * @param groupNotice 当前通知
     * @param newOperateRecordId 操作记录id
     * @param result 处理结果
     * @param noticeHeadUrl 处理人头像url
     * @return
     * @author lx
     * @date 2021/11/5 11:02
     */
    void generateNoticeWhenHandleApply(ImGroupNotice groupNotice, Long newOperateRecordId, Integer result, String noticeHeadUrl);

    /**
     * 生成通知
     *
     * @param dto
     * @param operateRecordId 操作记录id
     * @param content 通知内容
     * @author lx
     * @date 2021/11/3 20:48
     */
    void generateNotice(GroupOperateRecordDTO dto, Long operateRecordId, String content);

    /**
     * 管理员、群主生成通知
     * @param dto
     * @param operateRecordId
     * @param content
     */
    void generateNoticeToAdminAndOwnerWhenRemoveMember(GroupOperateRecordDTO dto, Long operateRecordId, String content, String targetUsername);

    /**
     * 根据通知id批量更新通知状态为已读
     *
     * @param noticeIds 通知id
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/6 17:10
     */
    CommonResponse<Void> makeNoticeReadByIds(List<Long> noticeIds);

    /**
     * 根据用户中心id批量更新通知状态为已读
     *
     * @param userType
     * @param userUcId
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/6 17:12
     */
    CommonResponse<Void> makeNoticeReadByUcUserId(Integer userType, Long userUcId);

    /**
     * 查询申请中的groupIds
     * @param userId
     * @param identityType
     * @return
     */
    CommonResponse<List<String>> getAppliedGroupIds(Long userId, Integer identityType);

    /**
     * 使通知失效
     *
     * @param noticeId
     * @return {@link CommonResponse< Void>}
     * @author lx
     * @date 2021/11/25 15:47
     */
    CommonResponse<Void> makeNoticeInvalid(Long noticeId);

    /**
     * 按群使待处理通知失效
     *
     * @param groupId
     * @author lx
     * @date 2021/11/25 15:47
     */
    boolean makeNoticeInvalidByGroupId(String groupId);

    /**
     * 更新通知状态
     * @param noticeId
     * @param status  通知状态：0无，1待处理，2同意，3拒绝，4超时自动取消
     * @return
     */
    CommonResponse<Void> updateNoticeStatus(Long noticeId, Integer status);
}
