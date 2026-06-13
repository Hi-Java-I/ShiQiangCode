package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: zsy
 * @Date: 2024/9/4 19:46
 */
@Data
@TableName("mv_huihui_work_order_calculate_result_detail")
public class WorkOrderCalculateResultDetailEntity {

    /**
     *  业务流水号（全局唯一）
     */
    private String serialNumber;

    /**
     *  业务ID
     */
    private String businessId;

    /**
     *  业务类型-工单绩效
     */
    private String businessType;

    /**
     *  用户ID
     */
    private String userId;

    /**
     *  用户erpID
     */
    private String erpId;

    /**
     *  用户姓名
     */
    private String realName;

    /**
     *  用户角色类型
     */
    private Integer userRoleType;

    /**
     *  所属人部门
     */
    private String userDept;

    /**
     *  架构层级
     */
    private String content;

    /**
     *  计算类型：处方待购成功服务患者数
     */
    private String calculateType;

    /**
     *  计算结果
     */
    private String calculateResult;

    /**
     *  结算中心创建时间
     */
    private LocalDateTime createdAt;

    /**
     *  结算中心修改时间
     */
    private LocalDateTime changedAt;

    /**
     *  工单类型,1001:BD回复工单；1002:医助跟进工单；1003:BD管理抄送工单
     */
    private String type;

    /**
     *  工单状态，1:待分配  100:待处理；101:处理中 200:已完成；400:已失效
     */
    private String state;

    /**
     *  工单业务类型
     */
    private Integer workOrderBusinessType;

    /**
     *  工单完成时间
     */
    private String completeTime;

    /**
     *  工单完成用户id
     */
    private String completeUserId;

    /**
     *  工单完成耗时
     */
    private String duration;

    /**
     *  扩展信息,json格式
     */
    private String extraInfo;

    /**
     *  工单创建时间
     */
    private String createdOn;

    /**
     *  处理时间
     */
    private LocalDateTime dealTime;

    /**
     *   子状态 secondState:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6已过期
     */
    private String subState;

    /**
     *  虚拟列-患者id
     */
    private String extraInfoUcpatientid;

    /**
     *  虚拟列-医生id
     */
    private String extraInfoUcdoctorid;

    /**
     *  已分配次数
     */
    private String allocatedNum;

    /**
     *  工单状态标签：1-自动完成；2-健管完成
     */
    private Integer stateTag;

    /**
     *  虚拟列-患者姓名
     */
    private String extraInfoUcpatientname;

    /**
     *  虚拟列-医生姓名
     */
    private String extraInfoUcdoctorname;

    /**
     *  健管关联工单
     */
    private String relationSign;
}