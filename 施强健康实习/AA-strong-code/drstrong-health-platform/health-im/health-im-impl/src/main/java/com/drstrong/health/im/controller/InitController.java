package com.drstrong.health.im.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.domain.entity.BsUserDoctor;
import com.drstrong.health.im.service.InitService;
import com.drstrong.health.imapi.domain.vo.GroupRecoveryVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * @description: 初始化数据
 * @author: xushaohua
 * @date: 2021-9-10
 */
@Slf4j
@RequestMapping("/im/init")
@RestController
public class InitController {

    @Autowired
    private InitService initService;

    /**
     * 初始化用户信息到注册环信 传老id
     *
     * @param phone
     * @param type
     * @return
     */
    @GetMapping("/userRegisterByPhone")
    @ApiOperation(value = "注册环信", httpMethod = "GET")
    public CommonResponse userRegisterByPhone(@RequestParam("phone") String phone, @RequestParam("type") String type) {

        return initService.userRegisterByPhone(phone, type);
    }

    /**
     * 初始化用户信息到注册环信 传老id
     *
     * @param ucUserId
     * @param type
     * @return
     */
    @GetMapping("/userRegisterByUcId")
    @ApiOperation(value = "注册环信", httpMethod = "GET")
    public CommonResponse userRegisterByUcId(@RequestParam("ucUserId") Long ucUserId, @RequestParam("type") String type) {

        return initService.userRegister(ucUserId, type);
    }

    /**
     * 批量注销环信  ucUserIds 逗号分割
     *
     * @param ucUserIds
     * @param type
     * @return
     */
    @GetMapping("/batchDeleteEmUser")
    @ApiOperation(value = "批量注销环信", httpMethod = "GET")
    public CommonResponse batchDeleteEmUser(@RequestParam("ucUserIds") String ucUserIds, @RequestParam("type") String type) {

        return initService.batchDeleteEmUser(ucUserIds, type);
    }

    /**
     * 手动推消息
     *
     * @param ucDoctorId
     * @param timestamp
     * @return
     */
    @GetMapping("/pushChatRecord")
    @ApiOperation(value = "手动推消息", httpMethod = "GET")
    public CommonResponse pushChatRecord(@RequestParam(value = "ucDoctorId", required = false) Long ucDoctorId,
                                         @RequestParam(value = "timestamp", required = false) Long timestamp) {

        return initService.pushChatRecord(ucDoctorId, timestamp);
    }

    /**
     * 校验销售绑定数据
     *
     * @return
     */
    @GetMapping("/checkRepairRepeat")
    @ApiOperation(value = "校验重复的医助", httpMethod = "GET")
    public CommonResponse checkRepairRepeat() {

        initService.checkRepairRepeat();
        return CommonResponse.success();
    }

    /**
     * 校验销售绑定数据
     *
     * @return
     */
    @GetMapping("/checkAssistant")
    @ApiOperation(value = "校验销售绑定数据", httpMethod = "GET")
    public CommonResponse checkAssistant() {

        List<BsUserDoctor> bsUserDoctors = initService.checkAssistant();
        return CommonResponse.success("有问题的数据总数" + bsUserDoctors.size());
    }

    /**
     * 校验销售绑定数据
     *
     * @return
     */
    @GetMapping("/repairAssistant")
    @ApiOperation(value = "校验销售绑定数据", httpMethod = "GET")
    public CommonResponse repairAssistant() {

        return initService.repairAssistant();
    }

    /**
     * 手动推消息
     *
     * @param ucDoctorId
     * @return
     */
    @ApiOperation(value = "手动推消息", httpMethod = "GET")
    public CommonResponse pushChatRecordTest(@RequestParam Long ucDoctorId) {

        return initService.pushChatRecordTest(ucDoctorId);
    }

    @ApiOperation(value = "初始化群组信息", httpMethod = "POST")
    public CommonResponse batchInitGroup() {
        return initService.batchInitGroup();
    }

    /*@ApiOperation(value = "初始化ucUser表用户信息注册环信", httpMethod = "POST")
    public CommonResponse batchInitUcUserRolesPre() {
        return initService.batchInitUcUsersPre();
    }

    @ApiOperation(value = "初始化ucUser表用户信息注册环信", httpMethod = "POST")
    public CommonResponse batchInitUcUserRoles() {
        return initService.batchInitUcUserRoles();
    }

    @ApiOperation(value = "初始化群组信息", httpMethod = "POST")
    public CommonResponse batchInitGroupPre() {
        return initService.batchInitGroupPre();
    }

    @ApiOperation(value = "初始化群组信息", httpMethod = "POST")
    public CommonResponse batchInitGroup() {
        return initService.batchInitGroup();
    }*/



    /*private boolean checkPermission() {
        // 2021-10-19 12:00:00   超过这个时间就不让用了
        return System.currentTimeMillis() - 1634616000000L < 0;
    }

    *//** =======================处理线上数据接口开始===============================================**//*


    *//**
     * 初始化用户信息到注册环信  大数据操作  线程数配置40 限速配置50/s
     *
     * @return
     *//*
    @PostMapping("/user/updateFlag")
    @ApiOperation(value = "11万有手机号的注册", httpMethod = "POST")
    public CommonResponse updateFlag() {

        return initService.updateFlag();
    }

    *//**
     * 初始化用户信息到注册环信  大数据操作  线程数配置40 限速配置50/s
     *
     * @return
     *//*
    @PostMapping("/user/initRepairRegister")
    @ApiOperation(value = "11万有手机号的注册", httpMethod = "POST")
    public CommonResponse initRepairRegister() {

        return initService.initRepairRegister();
    }

    *//**
     * 初始化用户信息到注册环信  大数据操作  线程数配置40 限速配置50/s
     *
     * @return
     *//*
    @PostMapping("/group/initRepairCreate")
    @ApiOperation(value = "10万有手机号的注册", httpMethod = "POST")
    public CommonResponse initRepairCreate() {

        return initService.initRepairCreate();
    }

    *//**
     * 初始化用户信息到注册环信  大数据操作  线程数配置40 限速配置50/s
     *
     * @return
     *//*
    @PostMapping("/user/batchInitUcUserRoles/pre")
    @ApiOperation(value = "初始化ucUser表用户信息注册环信", httpMethod = "POST")
    public CommonResponse batchInitUcUserRolesPre() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.batchInitUcUsersPre();
    }


    *//**
     * 初始化用户信息到注册环信  大数据操作  线程数配置40 限速配置50/s
     *
     * @return
     *//*
    @PostMapping("/user/batchInitUcUserRoles")
    @ApiOperation(value = "初始化ucUser表用户信息注册环信", httpMethod = "POST")
    public CommonResponse batchInitUcUserRoles() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.batchInitUcUserRoles();
    }

    *//**
     * 初始化用户信息到注册环信  大数据操作  线程数配置40 限速配置50/s
     *
     * @return
     *//*
    @PostMapping("/user/repairRegister")
    @ApiOperation(value = "初始化ucUser表用户信息注册环信", httpMethod = "POST")
    public CommonResponse repairRegister() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.repairRegister();
    }

    *//**
     * 初始化用户信息到注册环信  大数据操作  线程数配置40 限速配置50/s
     *
     * @return
     *//*
    @PostMapping("/user/add")
    @ApiOperation(value = "初始化ucUser表用户信息注册环信", httpMethod = "POST")
    public CommonResponse addRegister() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.addRegister();
    }

    *//**
     * 初始化群组信息
     *
     * @return
     *//*
    @PostMapping("/group/batchInitGroup/pre")
    @ApiOperation(value = "初始化群组信息", httpMethod = "POST")
    public CommonResponse batchInitGroupPre() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.batchInitGroupPre();
    }

    *//**
     * 初始化群组信息
     *
     * @return
     *//*
    @PostMapping("/group/batchInitGroup")
    @ApiOperation(value = "初始化群组信息", httpMethod = "POST")
    public CommonResponse batchInitGroup() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.batchInitGroup();
    }

    *//**
     * 处理禁言功能问题
     *
     * @return
     *//*
    @PostMapping("/group/blockSend/pre")
    @ApiOperation(value = "处理禁言功能问题", httpMethod = "POST")
    public CommonResponse batchBlockSendPre() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.batchBlockSendPre();
    }

    *//**
     * 处理禁言功能问题
     *
     * @return
     *//*
    @PostMapping("/group/blockSend")
    @ApiOperation(value = "处理禁言功能问题", httpMethod = "POST")
    public CommonResponse batchBlockSend() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.batchBlockSend();
    }

    *//**
     * 初始化聊天记录
     *
     * @return
     *//*
    @PostMapping("/message/record")
    @ApiOperation(value = "初始化聊天记录", httpMethod = "POST")
    public CommonResponse batchInitChatRecord() {
        *//*if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }*//*
        return initService.batchInitChatRecord();
    }

    *//**
     * 初始化问诊状态的数据
     *
     * @return
     *//*
    @PostMapping("/cure/consult")
    @ApiOperation(value = "初始化问诊表", httpMethod = "POST")
    public CommonResponse batchInitCuring() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.batchInitCuring();
    }

    *//**
     * 初始化快速回复消息模板数据
     *
     * @return
     *//*
    @PostMapping("/msg/template")
    @ApiOperation(value = "初始化快速回复消息模板数据", httpMethod = "POST")
    public CommonResponse batchInitMsgTemplate() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.batchInitMsgTemplate();
    }*/



    //=========================================================================================================
    /**
     * 处理数据
     *
     * @return
     */
    /*@PostMapping("/user/updateUcUserRole")
    @ApiOperation(value = "修复数据", httpMethod = "POST")
    public CommonResponse updateUcUserRole(@RequestParam("flag") Integer flag) {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.updateUcUserRole(flag);
    }



    *//**
     * 清空聊天记录
     *
     * @return
     *//*
    @PostMapping("/message/record/clear")
    @ApiOperation(value = "清空聊天记录", httpMethod = "POST")
    public CommonResponse batchInitChatRecordClear() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.batchInitChatRecordClear();
    }

    *//**
     * 更新patient_person_doctor表记录为 flag
     *
     * @return
     *//*
    @PostMapping("/patientPersonDoctor/updateFlag")
    @ApiOperation(value = "更新patientPersonDoctor表记录为 flag", httpMethod = "POST")
    public CommonResponse updatePatientPersonDoctorFlag(@RequestParam("flag") Integer flag) {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.updatePatientPersonDoctorFlag(flag);
    }

    *//**
     * 初始化ucUser表的flag字段以及patient_personal_doctor的flag
     *
     * @return
     *//*
    @PostMapping("/rollback/origin")
    @ApiOperation(value = "重置", httpMethod = "POST")
    public CommonResponse rollbackOrigin() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.rollbackOrigin();
    }*/

    //==================================================================================================================

    /**
     * 开启医助
     *
     * @return
     */
    /*@PostMapping("/assistant/on")
    @ApiOperation(value = "修复医助未加入群组数据", httpMethod = "POST")
    public CommonResponse batchAssistantOn() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.batchAssistantOn();
    }*/

    /**
     * 处理数据
     *
     * @return
     */
    /*@PostMapping("/user/repairDelete")
    @ApiOperation(value = "修复数据", httpMethod = "POST")
    public CommonResponse repairDelete() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.repairDelete();
    }

    *//**
     * 处理数据
     *
     * @return
     *//*
    @PostMapping("/user/repairRegister")
    @ApiOperation(value = "修复数据", httpMethod = "POST")
    public CommonResponse repairRegister() {
        if (!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.repairRegister();
    }*/

    /**
     * 清理全部用户 rest处理
     *
     * @return
     */
    /*@PostMapping("/user/destroyAllRest")
    @ApiOperation(value = "清理全部用户", httpMethod = "POST")
    public CommonResponse destroyAllRest() {
        if(!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.destroyAllRest();
    }*/

    /** =======================处理线上数据接口结束===============================================**/

    /** =======================初始化测试环境数据接口开始==========================================**/


    /**
     * 初始化医生信息到注册环信
     *
     * @param doctorList
     * @return
     */
    /*@GetMapping("/doctorRegister")
    @ApiOperation(value = "注册医生，并注册其医助，同时创建群组", httpMethod = "GET")
    public CommonResponse doctorRegister(@RequestParam("doctorList") List<Long> doctorList,
                                         @RequestParam(value = "patientList", required = false) List<Long> patientList) {
        if(!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.doctorRegister(doctorList, patientList);
    }*/


    /**
     * 初始化用户信息到注册环信 测试少量数据
     *
     * @return
     */
    /*@PostMapping("/batchRegister")
    @ApiOperation(value = "批量注册", httpMethod = "POST")
    public CommonResponse batchRegister(int beginNum, int registerNum) {
        if(!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.batchRegister(beginNum, registerNum);
    }*/

    /** =======================初始化测试环境数据接口结束==========================================**/

    /** =======================测试注册环信和创建群聊时间代码-开始===================================**/

    /**
     * 测试创建群聊时间
     *
     * @return
     *//*
    @GetMapping("/group/testBatchCreateGroup")
    @ApiOperation(value = "测试创建群组时间", httpMethod = "GET")
    public CommonResponse testBatchCreateGroup() {
        if(!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.testBatchCreateGroup();
    }

    *//**
     * 测试注册时间
     *
     * @return
     *//*
    @GetMapping("/group/testBatchRegisterTime")
    @ApiOperation(value = "测试注册时间", httpMethod = "GET")
    public CommonResponse testBatchRegisterTime() {
        if(!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.testBatchRegisterTime();
    }


    *//**
     * 测试大批量数据更新
     *
     * @return
     *//*
    @GetMapping("/user/update")
    @ApiOperation(value = "清理全部用户", httpMethod = "GET")
    public CommonResponse update() {
        if(!checkPermission()) {
            return CommonResponse.fail("没有权限");
        }
        return initService.update();
    }


    /** =======================测试注册环信和创建群聊时间代码-结束===================================**/



    @GetMapping("/doctor-team/register")
    public CommonResponse registerDoctorTeam(@RequestParam("key") String key) {
        if (!"rkEYIx3KUTQNCyf9".equals(key)) {
            return CommonResponse.fail("没有权限");
        }
        return initService.registerDoctorTeam();
    }

    @PostMapping("/doctor-team/register-by-ids")
    public CommonResponse registerDoctorTeamByTeamIds(@RequestParam("key") String key, @RequestBody List<Long> teamIds) {
        if (!"rkEYIx3KUTQNCyf9".equals(key)) {
            return CommonResponse.fail("没有权限");
        }
        return initService.registerDoctorTeamByTeamIds(teamIds);
    }

    @PostMapping("/doctor-team/update-group-name")
    public CommonResponse updateDoctorTeamGroupName(@RequestParam("key") String key) {
        if (!"rkEYIx3KUTQNCyf9".equals(key)) {
            return CommonResponse.fail("没有权限");
        }
        return initService.updateDoctorTeamGroupName();
    }
    /**
     * 文件迁移七牛云，处理群组中的成员头像
     * 将旧域名路径替换成新域名路径
     *
     * @param key
     * @param groupIds
     * @return {@link CommonResponse}
     * @author lx
     * @date 2022/4/6 10:27
     */
    @PostMapping("/im-group/repair")
    public CommonResponse<Void> repairGroupHeadUrl(@RequestParam("key") String key, @RequestBody List<String> groupIds) {
        if (!"rkEYIx3KUTQNCyf9".equals(key)) {
            return CommonResponse.fail("没有权限");
        }
        return initService.repairGroupHeadUrl(groupIds);
    }

    /**
     * 文件迁移七牛云，处理2021.10.18号以前的聊天图片
     * 将旧域名路径替换成新域名路径
     *
     * @param key
     * @param msgIds
     * @return {@link CommonResponse}
     * @author lx
     * @date 2022/4/6 10:27
     */
    @PostMapping("/im-chat-record/repair")
    public CommonResponse<Void> repairChatRecordFileUrl(@RequestParam("key") String key, @RequestBody List<Long> msgIds) {
        if (!"rkEYIx3KUTQNCyf9".equals(key)) {
            return CommonResponse.fail("没有权限");
        }
        return initService.repairChatRecordFileUrl(msgIds);
    }



    @PostMapping("/im-group/repair2")
    public CommonResponse<Void> repairGroupHeadUrl2(@RequestParam("key") String key, @RequestBody List<String> groupIds) {
        if (!"rkEYIx3KUTQNCyf9".equals(key)) {
            return CommonResponse.fail("没有权限");
        }
        return initService.repairGroupHeadUrl2(groupIds);
    }

    @PostMapping("/im-chat-record/repair2")
    public CommonResponse<Void> repairChatRecordFileUrl2(@RequestParam("key") String key, @RequestBody List<Long> msgIds) {
        if (!"rkEYIx3KUTQNCyf9".equals(key)) {
            return CommonResponse.fail("没有权限");
        }
        return initService.repairChatRecordFileUrl2(msgIds);
    }


    @PostMapping("/initHistoryPrivateChatGroup")
    @ApiOperation(value = "历史私聊群处理-初始化私聊群归属", httpMethod = "POST")
    public CommonResponse<Void> initHistoryPrivateChatGroup(@RequestParam("key") String key, @RequestBody List<String> groupIds) {
        if (!"VjrDU1FZkdfyLy0".equals(key)) {
            return CommonResponse.fail("没有权限");
        }
        return initService.handlePrivateGroup(groupIds);
    }

    @PostMapping("/yzExitPrivateGroup")
    @ApiOperation(value = "历史数据处理-医助退出私聊群", httpMethod = "POST")
    public CommonResponse<Void> yzExitPrivateGroup(@RequestParam("key") String key, @RequestBody List<String> groupIds) {
        if (!"xpRUrsIjSNEulpR".equals(key)) {
            return CommonResponse.fail("没有权限");
        }
        return initService.handleYzExitPrivateGroup(groupIds);
    }

    @GetMapping("/getDaWorkOrderStatus")
    @ApiOperation(value = "获取私聊群中医助工单状态", httpMethod = "GET")
    public CommonResponse<List<Long>> getDaWorkOrderStatus() {
        return initService.getDaWorkOrderStatus();
    }


    @PostMapping("/privateGroupDirtyData/handle")
    @ApiOperation(value = "私聊群脏数据处理", httpMethod = "POST")
    public CommonResponse<Void> privateGroupDirtyData(@RequestParam("key") String key) {
        if (!"xpRUrsIjSNEulpR".equals(key)) {
            return CommonResponse.fail("没有权限");
        }
        return initService.privateGroupDirtyData();
    }


    @PostMapping("init/group/recovery")
    @ApiOperation(value = "群聊恢复", httpMethod = "POST")
    public CommonResponse<GroupRecoveryVO> groupRecovery() {
//        return initService.groupPrivateRecovery();
        return CommonResponse.success();
    }


    @PostMapping("/groupMember/handle")
    @ApiOperation(value = "群聊健管成员数据清理", httpMethod = "POST")
    public CommonResponse<Void> clearGroupMember(@RequestParam("key") String key, @RequestBody List<String> groupIds) {
        if (!"xpRUrsIjSNEu".equals(key)) {
            return CommonResponse.fail("没有权限");
        }
        initService.clearGroupMember(key, groupIds);
        return CommonResponse.success();
    }
}
