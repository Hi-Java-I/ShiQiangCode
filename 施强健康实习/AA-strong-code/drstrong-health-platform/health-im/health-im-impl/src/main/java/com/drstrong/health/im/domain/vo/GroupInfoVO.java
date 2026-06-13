package com.drstrong.health.im.domain.vo;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.drstrong.health.common.vo.recom.RecommendCureListVO;
import com.drstrong.health.imapi.domain.vo.MemberInfoVO;
import com.drstrong.health.user.dto.response.DoctorTeamVestResponse;
import com.drstrong.health.user.vo.UserJoinProjectInfoVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 群聊基本信息
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class GroupInfoVO {

    /**
     * 群聊id
     */
    @ApiModelProperty(value = "群聊id",required = true)
    private String groupId;

    /**
     * 群类型,0医患群、1医生团队群
     */
    @ApiModelProperty(value = "群类型,0医患群、1医生团队群 2、患者和医助群聊",required = true)
    private Integer groupType;

    /**
     * 群主id
     */
    @ApiModelProperty(value = "群主id",required = true)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long owner;

    /**
     * 如果是医患群组，存患者id
     */
    @ApiModelProperty(value = "如果是医患群组，存患者id",required = true)
    private String groupBusinessId;

    /**
     * 群聊名称
     */
    @ApiModelProperty(value = "群聊名称",required = true)
    private String groupName;

    /**
     * 群组描述，根据用户输入创建，字符串类型。
     */
    @ApiModelProperty(value = "群组描述",required = false)
    private String description;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 问诊id 无问诊状态时为null
     */
    @ApiModelProperty(value = "问诊id 无问诊状态时为null",required = false)
    private String consultId;

    /**
     * 问诊状态: -1无问诊 0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消、5 待接诊
     */
    @ApiModelProperty(value = "问诊状态: -1无问诊 0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消、5 待接诊",required = true)
    private String consultStatus;

    /**
     * 问诊类型：图文 音视频问诊  无问诊状态时为null
     */
    @ApiModelProperty(value = "问诊类型：图文 音视频问诊  无问诊状态时为null",required = false)
    private String consultType;

    /**
     * 问诊价格  无问诊状态时为null
     */
    @ApiModelProperty(value = "问诊价格 无问诊状态时为null",required = false)
    private String consultPrice;

    /**
     * 发起人类型：0患者发起、1医生发起
     */
    private String creatorType;

    /**
     * 是否置顶
     */
    @ApiModelProperty(value = "置顶状态 0 未置顶  1 置顶",required = true)
    private Integer top = 0;

    /**
     * 是否免打扰
     */
    @ApiModelProperty(value = "免打扰状态 0非免打扰  1 免打扰",required = true)
    private Integer noDisturbing = 0;

    /**
     * 最新一条聊天记录 没有就为空
     */
    @ApiModelProperty(value = "最新一条聊天记录",required = false)
    private ChatRecordVO latestChatRecord;

    /**
     * 群主头像
     */
    @ApiModelProperty(value = "群主头像",required = true)
    private String ownerHeadUrl;

    /**
     * 群主姓名
     */
    @ApiModelProperty(value = "群主姓名",required = true)
    private String ownerName;

    /**
     * 患者头像
     */
    @ApiModelProperty(value = "患者头像",required = true)
    private String patientHeadUrl;

    @ApiModelProperty(value = "患者年龄",required = true)
    private Integer patientAge;

    @ApiModelProperty(value = "患者性别  0女1男",required = true)
    private Integer patientGender;

    @ApiModelProperty(value = "患者备注",required = true)
    private String patientRemark;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名",required = true)
    private String patientName;

    /**
     * 患者用户中心id
     */
    @ApiModelProperty(value = "患者用户中心id",required = true)
    @JsonSerialize(using = ToStringSerializer.class)
    private String patientUserId;

    /**
     * 医生助理id
     */
    @ApiModelProperty(value = "销售id",required = true)
    @JsonSerialize(using = ToStringSerializer.class)
    private String assistantId;

    /**
     * 医生助理姓名
     */
    @ApiModelProperty(value = "销售姓名",required = true)
    private String assistantName;

    /**
     * 患者被禁言状态
     */
    @ApiModelProperty(value = "患者被禁言状态",required = true)
    private Boolean patientBlockSendFlag;

    /**
     * 排序用，不返回
     */
    @JsonIgnore
    @ApiModelProperty(value = "排序用，不返回",required = false)
    private Long sortTimeStamp;

    /**
     * 未读数：只有为空时才返回
     */
    @ApiModelProperty(value = "未读数： 列表为空时才返回",required = false)
    private Integer unreadNum;

    /**
     * 医助信息列表，可能存在多个
     */
    @ApiModelProperty(value = "医助信息列表，可能存在多个",required = false)
    private List<MemberInfoVO> daInfos;

    /**
     * bd信息列表，可能存在多个
     */
    @ApiModelProperty(value = "bd信息列表，可能存在多个",required = false)
    private List<MemberInfoVO> bdInfos;

    /**
     * 医生辅助账号信息列表，可能存在多个
     */
    @ApiModelProperty(value = "dh信息列表，可能存在多个",required = false)
    private List<MemberInfoVO> dhInfos;

    /**
     * 最新一条消息记录
     */
    @ApiModelProperty(value = "最新一条消息记录 简洁 展示： 列表为空时才返回",required = false)
    private String simpleLatestChatRecord = StringUtils.EMPTY;

    /**
     * 医生姓名
     */
    @ApiModelProperty(value = "医生姓名",required = false)
    private String doctorName;

    /**
     * 最新消息时间戳
     */
    @ApiModelProperty(value = "最新消息时间戳： 列表为空时才返回",required = false)
    private Long latestMessageTimestamp;

    /**
     * 医院名称
     */
    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    /**
     * 问诊倒计时剩余毫秒数
     */
    @ApiModelProperty(value = "问诊倒计时剩余毫秒数",required = false)
    private Long leftMilliseconds;

    @ApiModelProperty("医生合作信息")
    private List<DoctorCooperationInfoResponse> cooperationInfoResponses;

    @ApiModelProperty("0-显示第一执业点 1-显示所属互联网医院  2-均不展示")
    private Integer hospitalDisplayType;

    @ApiModelProperty("医生所属互联网医院")
    private String agencyName;

    private String cooperationName;

    /**
     * 马甲标签相关信息
     */
    @ApiModelProperty("医生合作信息")
    private DoctorTeamVestResponse doctorTeamVestResponse;

    @ApiModelProperty(value = "待办创建时间", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date backlogCreateTime;

    @ApiModelProperty("医患加入项目标签信息")
    private List<UserJoinProjectInfoVO.ProjectInfoVO> doctorPatientProjectLabelInfoList;

    @ApiModelProperty("医患处方标签信息")
    private RecommendCureListVO recommendLabelInfo;

    public String getCooperationName() {
        return CollectionUtil.isEmpty(cooperationInfoResponses) ? cooperationName : cooperationInfoResponses.get(0).getCooperationName();
    }

    @Override
    public String toString() {
        return "GroupInfoVO{" +
                "groupId=" + groupId +
                ", groupType=" + groupType +
                ", owner=" + owner +
                ", groupBusinessId=" + groupBusinessId +
                ", groupName=" + groupName +
                ", top=" + top +
                ", noDisturbing=" + noDisturbing +
                ", consultId=" + consultId +
                ", consultStatus=" + consultStatus +
                ", consultPrice=" + consultPrice +
                ", latestChatRecord=" + latestChatRecord +
                ", assistantId=" + assistantId +
                ", assistantName=" + assistantName +
                ", doctorName=" + doctorName +
                ", patientBlockSendFlag=" + patientBlockSendFlag +
                '}';
    }
}
