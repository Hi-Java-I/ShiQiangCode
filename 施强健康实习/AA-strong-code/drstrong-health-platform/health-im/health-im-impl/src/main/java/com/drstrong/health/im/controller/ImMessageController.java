package com.drstrong.health.im.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.im.ImMsgInspectionRequest;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.im.config.ImMessageRecallConfig;
import com.drstrong.health.im.domain.dto.GroupChatRecordDTO;
import com.drstrong.health.im.domain.dto.PartGroupChatDTO;
import com.drstrong.health.im.domain.vo.ChatRecordDataVO;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.im.service.IMessageService;
import com.drstrong.health.imapi.domain.dto.BatchUpdateMsgReaderDTO;
import com.drstrong.health.imapi.domain.vo.GroupAndChatVo;
import com.drstrong.health.imapi.domain.dto.ChatRecordDTO;
import com.drstrong.health.imapi.domain.vo.ImCommonConfigVO;
import com.drstrong.health.imapi.domain.vo.ImImgMsgInfoVO;
import com.drstrong.health.imapi.domain.vo.ImMessageRecallVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @description: 对客户端和前端提供服务
 * @author: xushaohua
 * @date: 2021-9-8
 */
@Api(tags = "消息管理")
@RequestMapping("/im/messages")
@RestController
public class ImMessageController {

    @Autowired
    private IMessageService messageService;

    /**
     * 分页获取聊天记录
     *
     * @param groupChatRecordDTO
     * @return
     */
    @GetMapping(value = "/history")
    @ApiOperation(value = "分页获取聊天记录", httpMethod = "GET")
    public CommonResponse<PageResult<ChatRecordVO>> getGroupChatRecord(GroupChatRecordDTO groupChatRecordDTO) {
        return messageService.getGroupChatRecord(UserUtil.getUserId(), UserUtil.getIdentityType(), groupChatRecordDTO);
    }

    @GetMapping(value = "/get-by-msgId")
    @ApiOperation(value = "通过msgId获取", httpMethod = "GET")
    public CommonResponse<List<ChatRecordVO>> getGroupChatRecord(@RequestParam("msgIdList") List<Long> msgIdList) {
        List<ChatRecordVO> r = messageService.getByMsgId(msgIdList);
        return CommonResponse.success(r);
    }


    /**
     * 分页获取聊天记录(单聊)
     *
     * @param page      当前页
     * @param pageSize  每页多少条
     * @param from      消息发送者
     * @param lastMsgId 最新的一条消息id
     * @return
     */
    @GetMapping(value = "/user-history")
    @ApiOperation(value = "分页获取单聊天记录", httpMethod = "GET")
    public CommonResponse<PageResult<ChatRecordVO>> getUserChatRecord(@RequestParam(value = "page", defaultValue = "1", required = false) Integer page,
                                                                      @RequestParam(value = "pageSize", defaultValue = "10", required = false) Integer pageSize,
                                                                      @RequestParam(value = "from") String from,
                                                                      @RequestParam(value = "lastMsgId", required = false) String lastMsgId) {
        return messageService.getUserChatRecord(page, pageSize, from, lastMsgId);
    }

    /**
     * 获取当前时间戳
     *
     * @return 当前时间戳
     */
    @GetMapping(value = "/currentTimestamp")
    @ApiOperation(value = "获取当前时间戳", httpMethod = "GET")
    public CommonResponse<Long> getCurrentTimestamp() {

        return CommonResponse.success(System.currentTimeMillis());
    }

    /**
     * 根据群组id和时间段获取聊天记录
     *
     * @param partGroupChatDTO
     * @return
     */
    @GetMapping(value = "/getGroupChatByIdAndDate")
    @ApiOperation(value = "根据群组id和时间段获取聊天记录", httpMethod = "GET")
    public CommonResponse<ChatRecordDataVO> getGroupChatByIdAndDate(PartGroupChatDTO partGroupChatDTO) {
        return CommonResponse.success(messageService.getGroupChatByIdAndDate(partGroupChatDTO));
    }

    /**
     * 消息已读
     *
     * @param groupIds
     * @return
     */
    @PostMapping(value = "/read")
    @ApiOperation(value = "消息已读", httpMethod = "POST")
    public CommonResponse<String> read(@RequestBody List<String> groupIds) {

        return messageService.read(groupIds);
    }

    /**
     * 分页获取聊天记录/医助会话详情
     *
     * @param groupChatRecordDTO
     * @return
     */
    @GetMapping(value = "/historyByAssistant")
    @ApiOperation(value = "分页获取聊天记录", httpMethod = "GET")
    public CommonResponse<PageResult<ChatRecordVO>> getGroupChatRecordByAssistant(GroupChatRecordDTO groupChatRecordDTO) {
        return CommonResponse.success(messageService.getGroupChatRecordNoCheckJoin(UserUtil.getUserId(), UserUtil.getIdentityType(), groupChatRecordDTO).getData());
    }

    @GetMapping(value = "/recentGroupChatRecord")
    @ApiOperation(value = "获取医患三方群最近的十条聊天记录", httpMethod = "GET")
    public CommonResponse<List<ChatRecordVO>> getRecentGroupChatRecord(@RequestParam("doctorUcId") Long doctorUcId, @RequestParam("patientUcId") Long patientUcId) {
        return CommonResponse.success(messageService.getRecentGroupChatRecord(doctorUcId, patientUcId));
    }

    @ApiOperation(value = "批量修改消息已读", httpMethod = "POST")
    @PostMapping(value = "/batchUpdateMsgReader")
    public CommonResponse<ImCommonConfigVO> batchUpdateMsgReader(@RequestBody BatchUpdateMsgReaderDTO batchUpdateMsgReaderDTO) {
        messageService.batchUpdateMsgReader(batchUpdateMsgReaderDTO);
        return CommonResponse.success();
    }

    @ApiOperation(value = "IM公共开关配置接口", httpMethod = "GET")
    @GetMapping(value = "/commonConfig")
    public CommonResponse<ImCommonConfigVO> getImCommonConfig() {
        return CommonResponse.success(messageService.getImCommonConfig());
    }

    @GetMapping("/getEveryGroupRecentCommunicateMsgList")
    @ApiOperation(value = "查询每个群聊中的最后一条消息", httpMethod = "GET")
    public CommonResponse<List<ChatRecordDTO>> getEveryGroupRecentCommunicateMsgList(@RequestParam(value = "groupIdList") List<String> groupIdList,
                                                                                     @RequestParam(value = "msgTypeList", required = false) List<Integer> msgTypeList,
                                                                                     @RequestParam(value = "notMsgTypeList", required = false) List<Integer> notMsgTypeList) {
        return CommonResponse.success(messageService.getEveryGroupRecentCommunicateMsgList(groupIdList, msgTypeList, notMsgTypeList));
    }


    /**
     * 根据时间段查询医生三方会话，医生私聊，患者私聊、导诊群
     * 群组信息以及聊天详情
     * @date 2024/8/1 15:10
     * @param doctorId 医生id
     * @param patientId 患者id
     * @param beginDate 开始时间戳
     * @param endDate 结束时间戳
     * @return com.drstrong.health.common.model.CommonResponse<java.util.List<com.drstrong.health.imapi.domain.vo.GroupAndChatVo>>
     **/
    @GetMapping("/getGroupAndChat")
    public CommonResponse<List<GroupAndChatVo>> getGroupAndChatByCondition(@RequestParam(value = "doctorId",required = false) Long doctorId,
                                                                           @RequestParam(value = "patientId",required = false) Long patientId,
                                                                           @RequestParam("beginDate") Long beginDate,
                                                                           @RequestParam("endDate") Long endDate){

        return CommonResponse.success(messageService.getGroupAndChatByCondition(doctorId,patientId,beginDate,endDate));
    }


    /**
     * 根据时间段查询医生三方会话，医生私聊，患者私聊、导诊群
     * 群组信息以及聊天详情
     * @date 2024/8/1 15:10
     * @param doctorId 医生id
     * @param patientId 患者id
     * @param beginDate 开始时间戳
     * @param endDate 结束时间戳
     * @return com.drstrong.health.common.model.CommonResponse<java.util.List<com.drstrong.health.imapi.domain.vo.GroupAndChatVo>>
     **/
    @GetMapping("/test")
    public CommonResponse<List<GroupAndChatVo>> getGroupAndChatByCondition(@RequestParam(value = "doctorId",required = false) Long doctorId,
                                                                           @RequestParam(value = "patientId",required = false) Long patientId,
                                                                           @RequestParam("beginDate") Long beginDate,
                                                                           @RequestParam("endDate") Long endDate,
                                                                           @RequestParam("type") Integer type){

        return CommonResponse.success(messageService.getGroupAndChatByCondition(doctorId,patientId,beginDate,endDate,type));
    }

    /**
     * 获取消息再群聊中的位置
     *
     * @param groupId
     * @param msgId
     * @return
     */
    @GetMapping(value = "/getMsgIndex")
    @ApiOperation(value = "获取消息再群聊中的位置", httpMethod = "GET")
    public CommonResponse<Long> getMsgIndex(@RequestParam("groupId") String groupId, @RequestParam("msgId") Long msgId) {
        return CommonResponse.success(messageService.getMsgIndex(groupId, msgId));
    }

    /**
     * 获取IM消息的撤回配置
     * @return com.drstrong.health.imapi.domain.vo.ImMessageRecallVO
     */
    @GetMapping("/getMessageRecallSettings")
    @ApiOperation(value = "获取IM消息的撤回配置", httpMethod = "GET")
    public Result<List<ImMessageRecallVO>> getMessageRecallSettings() {
        return Result.success(messageService.getMessageRecallSettings());
    }


    @GetMapping("/getGroupImgMsgUrls")
    @ApiOperation(value = "批量获取群聊图片url", httpMethod = "GET")
    public Result<List<ImImgMsgInfoVO>> getGroupImgMsgUrls(@RequestParam("groupId") String groupId) {
        return Result.success(messageService.getGroupImgMsgUrlsByGroupId(groupId));
    }

    @ApiOperation("通过群聊ID和用户ucUserId获取所有消息记录")
    @PostMapping("/getChatRecordByGroupIdAndUcUserId")
    CommonResponse<List<ImMsgRecordVO>> getChatRecordByGroupIdAndUcUserId(@RequestBody ImMsgInspectionRequest request) {
        return CommonResponse.success(messageService.getChatRecordByGroupIdAndUcUserId(request));
    }

    @PostMapping("/batch/getMsgShowAi")
    @ApiOperation(value = "批量获取消息是否展示ai问答标识", httpMethod = "POST")
    public Result<Map<Long, Integer>> batchGetMsgShowAi(@RequestBody List<Long> msgIds) {
        return Result.success(messageService.batchGetMsgShowAi(msgIds));
    }
}
