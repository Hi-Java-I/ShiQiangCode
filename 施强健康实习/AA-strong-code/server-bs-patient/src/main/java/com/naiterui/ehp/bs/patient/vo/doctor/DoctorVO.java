package com.naiterui.ehp.bs.patient.vo.doctor;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.drstrong.health.user.dto.response.DoctorTeamVestResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.utils.ImgUtil;
import com.naiterui.ehp.bs.patient.utils.TitleUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 医生信息Vo
 *
 * @version 2015年6月21日 上午11:07:47 by Amber
 * @Description 医生基础信息，用于前端显示
 */
@SuppressWarnings("unused")
@ApiModel(value = "DoctorVO", description = "医生对象")
public class DoctorVO implements Serializable {
    private static final long serialVersionUID = -408710657699998137L;

    @JsonInclude(Include.NON_NULL)
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心 id")
    private Long doctorUserId;

    @ApiModelProperty(value = "互联网医院id")
    private Integer agencyId;

    @ApiModelProperty(value = "医生姓名")
    @JsonInclude(Include.NON_NULL)
    private String name = "";

    @ApiModelProperty(value = "医生头像")
    @JsonInclude(Include.NON_NULL)
    private String photo = "";
    private String photoStr = "";

    @ApiModelProperty(value = "医生所在科室")
    @JsonInclude(Include.NON_NULL)
    private Integer departmentId;

    @JsonInclude(Include.NON_NULL)
    private String department;

    @ApiModelProperty(value = "医生职称")
    @JsonInclude(Include.NON_NULL)
    private String title = "";

    @ApiModelProperty(value = "医生职称Id")
    @JsonInclude(Include.NON_NULL)
    private Integer titleId;

    @ApiModelProperty(value = "医生所在医院")
    @JsonInclude(Include.NON_NULL)
    private String hospital = "";

    @JsonInclude(Include.NON_NULL)
    private Integer hospitalId;

    @ApiModelProperty(value = "擅长")
    @JsonInclude(Include.NON_NULL)
    private String expertise = "";

    /**
     * 医生在线状态（0：否，1：是 ）
     */
    @JsonInclude(Include.NON_NULL)
    private Integer status;

    @JsonInclude(Include.NON_NULL)
    private String introduction;

    @JsonInclude(Include.NON_NULL)
    private Integer praiseNum;

    @JsonInclude(Include.NON_NULL)
    private Integer fansNum;

    /**
     * 当天评论状态
     */
    @JsonInclude(Include.NON_NULL)
    private String commentResult;

    /**
     * 是否已关注
     */
    @JsonInclude(Include.NON_NULL)
    private Boolean attended;

    /**
     * 与医生关系。-1无关系；0私人医生；1关注医生
     */
    @JsonInclude(Include.NON_NULL)
    private Integer relation;

    /**
     * 线上门诊时间
     */
    @JsonInclude(Include.NON_NULL)
    private List<String> onlineTimes;
    /**
     * 线下门诊时间
     */
    @JsonInclude(Include.NON_NULL)
    private List<String> outlineTime;
    /**
     * 门诊地址
     */
    @JsonInclude(Include.NON_NULL)
    private String outlineOn;

    /**
     * 医生认证状态（0：未认证，1：已认证，2：认证未通过，3：再次申请认证，4：未提交资料）
     */
    @JsonInclude(Include.NON_NULL)
    private Integer authStatus;

    /**
     * <<最近扫描医生>> 使用 患者-医生：最近绑定时间
     */
    @JsonInclude(Include.NON_NULL)
    private Long bindTime;

    /**
     * 最新一条消息：<code>messageVO</code>
     */
    @JsonInclude(Include.NON_NULL)
    private MessageVO message;

    /**
     * 账户抵扣：<code>balanceDiscount</code>
     */
    @JsonInclude(Include.NON_NULL)
    private Integer balanceDiscount;
    /**
     * 实付：<code>realPay</code>
     */
    @JsonInclude(Include.NON_NULL)
    private Integer realPay;
    /**
     * 未支付账单数：<code>noPayNum</code>
     */
    @JsonInclude(Include.NON_NULL)
    private Integer noPayNum;
    /**
     * 账户状态0:正常，1:禁用
     */
    @JsonInclude(Include.NON_NULL)
    private Integer accountStatus;

    // 以下属性是2.5版本新增属性
    /**
     * 患者数
     */
    @ApiModelProperty(value = "患者数")
    @JsonInclude(Include.NON_NULL)
    private Integer patientNum;
    /**
     * 好评率
     */
    @ApiModelProperty(value = "好评率")
    @JsonInclude(Include.NON_NULL)
    private String praiseRate;
    /**
     * 总打赏数
     */
    @JsonInclude(Include.NON_NULL)
    private Integer totleReward;
    /**
     * 打赏信息列表
     */
    @JsonInclude(Include.NON_NULL)
    private List<RewardVO> rewardList;
    /**
     * 打赏物品信息
     */
    @JsonInclude(Include.NON_NULL)
    private List<RewardPropVO> rewardPropList;

    /**
     * 星级描述
     */
    @JsonInclude(Include.NON_NULL)
    private List<String> starsDesc;

    /**
     * 评价星级数
     */
    @JsonInclude(Include.NON_NULL)
    private Integer starLevel;

    /**
     * 评价内容
     */
    @JsonInclude(Include.NON_NULL)
    private String commentContent;

    /**
     * 评价状态
     */
    @JsonInclude(Include.NON_NULL)
    private Integer commentStatus;

    /**
     * 视频咨询费用
     */
    @JsonInclude(Include.NON_NULL)
    private Integer videoCost;

    /**
     * 视频咨询收费标准时长
     */
    @JsonInclude(Include.NON_NULL)
    private Integer videoLength;

    /**
     * 是否开通视频咨询
     */
    @JsonInclude(Include.NON_NULL)
    private Integer isOpenVideo;


    /**
     * 是否开通电话咨询,0关闭 1开启
     */
    @JsonInclude(Include.NON_NULL)
    private Integer isOpenPhone;

    public Integer getIsOpenPhone() {
        return isOpenPhone;
    }

    public void setIsOpenPhone(Integer isOpenPhone) {
        this.isOpenPhone = isOpenPhone;
    }

    /**
     * 是否是第一次绑定的医生
     */
    @JsonInclude(Include.NON_NULL)
    private Integer isFirst;

    /**
     * 图文咨询支付状态
     */
    @JsonInclude(Include.NON_NULL)
    private Integer payStatus;

    /**
     * 图文咨询支付金额
     */
    @JsonInclude(Include.NON_NULL)
    private Integer consultCost;

    /**
     * 会话是否收费 1收费;0免费
     */
    @JsonInclude(Include.NON_NULL)
    private Integer consultPayType;

    /**
     * 是否咨询过医生 :0:未咨询过(没关注医生),1:咨询过(关注了医生),2:正在咨询中(正在会话中)
     */
    @ApiModelProperty(value = "是否咨询过医生 :0:未咨询过,1:咨询过,2:正在咨询中")
    @JsonInclude(Include.NON_NULL)
    private Integer consultActivityStatus;
    public static final int NO_CONSULT_ACTIVITY = 0;
    public static final int YES_CONSULT_ACTIVITY = 1;
    public static final int IN_CONSULT_ACTIVITY = 2;

    /**
     * 咨询活动费用
     */
    @ApiModelProperty(value = "咨询活动费用 (分)")
    @JsonInclude(Include.NON_NULL)
    private Integer consultActivityCost;

    /**
     * 咨询活动是否收费 0:免费，1:收费
     */
    @ApiModelProperty(value = "咨询活动是否收费 0:免费，1:收费 ")
    @JsonInclude(Include.NON_NULL)
    private Integer consultActivityCostType;
    /**
     * 免费
     */
    public static final int NO_CONSULT_ACTIVITY_COST = 0;
    /**
     * 收费
     */
    public static final int YES_CONSULT_ACTIVITY_COST = 1;

    @ApiModelProperty(value = "第1页评价内容")
    @JsonInclude(Include.NON_NULL)
    private PageVO<ConsultCommentVO> consultCommnetPage;

    /**
     * V2.23.0版本
     * 是否选中（默认false）
     */
    @ApiModelProperty(value = "是否选中")
    @JsonInclude(Include.NON_NULL)
    private Boolean checked = false;

    @ApiModelProperty(value = "是否当前咨询医生")
    @JsonInclude(Include.NON_NULL)
    private Boolean chatting = false;

    /**
     * 职业类别(1-医生,2-心理咨询师)
     */
    @JsonInclude(Include.NON_NULL)
    @ApiModelProperty(value = "职业类别(1-医生,2-心理咨询师)")
    private Integer careerType;

    public Integer getCareerType() {
        return careerType;
    }

    public void setCareerType(Integer careerType) {
        this.careerType = careerType;
    }


    @ApiModelProperty(value = "个人公告")
    private String notice;

    @ApiModelProperty(value = "出诊时间")
    private String consultationTime;

    @ApiModelProperty(value = "问诊状态  1-免费问诊中 2-付费问诊中  0-未问诊")
    private Integer consultStatus;

    @ApiModelProperty(value = "医生二维码")
    private String qrCode;

    @ApiModelProperty("服务包信息")
    List<CureServicePackVO> cureServicePackVOS;

    public Integer getPennantFlag() {
        return pennantFlag;
    }

    public void setPennantFlag(Integer pennantFlag) {
        this.pennantFlag = pennantFlag;
    }

    @ApiModelProperty("im 群组 id")
    private String groupId;

    private Integer pennantFlag;

    /**
     * 满意度开关:0 关 1开
     */
    private Integer evaluationFlag;

    public Integer getEvaluationFlag() {
        return evaluationFlag;
    }

    public void setEvaluationFlag(Integer evaluationFlag) {
        this.evaluationFlag = evaluationFlag;
    }

    /**
     * 预约挂号开关:0-开，1-关
     */
    @ApiModelProperty("预约挂号开关:0-开，1-关")
    private Integer registerFlag;

    /**
     * 团长
     */
    @ApiModelProperty("团长:0-否，1-是")
    private Integer isTeamLeader = 0;

    /**
     * 医院地址
     */
    @ApiModelProperty("医院地址")
    private String hospitalAddress;

    @ApiModelProperty("医生合作信息")
    private List<DoctorCooperationInfoResponse> cooperationInfoResponses;

    @ApiModelProperty("三方群")
    private String doctorPatientGroupId;

    @ApiModelProperty("患者私聊群")
    private String assistantPatientGroupId;

    @ApiModelProperty(value = "医生团队id")
    private Long doctorTeamId;

    @ApiModelProperty(value = "医生团队简介")
    private String teamIntroduction;

    @ApiModelProperty(value = "类型 2-医生，999-医生团队")
    private Integer type;

    @ApiModelProperty(value = "团队头像")
    private String doctorTeamPhoto;

    /**
     * 马甲标签相关信息
     */
    @ApiModelProperty("马甲标签相关信息")
    private DoctorTeamVestResponse doctorTeamVestResponse;

    @ApiModelProperty("通用配置项")
    private String commonConfigItem;

    @ApiModelProperty("0-显示第一执业点 1-显示所属互联网医院  2-均不展示")
    private Integer hospitalDisplayType;

    @ApiModelProperty("医生所属互联网医院")
    private String agencyName;

    @ApiModelProperty("图文咨询文案内容")
    private String consultGuideContent;

    public String getConsultGuideContent() {
        return consultGuideContent;
    }

    public void setConsultGuideContent(String consultGuideContent) {
        this.consultGuideContent = consultGuideContent;
    }

    public String getCommonConfigItem() {
        return commonConfigItem;
    }

    public void setCommonConfigItem(String commonConfigItem) {
        this.commonConfigItem = commonConfigItem;
    }

    public Integer getHospitalDisplayType() {
        return hospitalDisplayType;
    }

    public void setHospitalDisplayType(Integer hospitalDisplayType) {
        this.hospitalDisplayType = hospitalDisplayType;
    }

    public String getAgencyName() {
        return agencyName;
    }

    public void setAgencyName(String agencyName) {
        this.agencyName = agencyName;
    }

    public DoctorTeamVestResponse getDoctorTeamVestResponse() {
        return doctorTeamVestResponse;
    }

    public void setDoctorTeamVestResponse(DoctorTeamVestResponse doctorTeamVestResponse) {
        this.doctorTeamVestResponse = doctorTeamVestResponse;
    }

    public String getDoctorTeamPhoto() {
        return doctorTeamPhoto;
    }

    public void setDoctorTeamPhoto(String doctorTeamPhoto) {
        this.doctorTeamPhoto = doctorTeamPhoto;
    }

    public Long getDoctorTeamId() {
        return doctorTeamId;
    }

    public void setDoctorTeamId(Long doctorTeamId) {
        this.doctorTeamId = doctorTeamId;
    }

    public String getTeamIntroduction() {
        return teamIntroduction;
    }

    public void setTeamIntroduction(String teamIntroduction) {
        this.teamIntroduction = teamIntroduction;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getDoctorPatientGroupId() {
        return doctorPatientGroupId;
    }

    public void setDoctorPatientGroupId(String doctorPatientGroupId) {
        this.doctorPatientGroupId = doctorPatientGroupId;
    }

    public String getAssistantPatientGroupId() {
        return assistantPatientGroupId;
    }

    public void setAssistantPatientGroupId(String assistantPatientGroupId) {
        this.assistantPatientGroupId = assistantPatientGroupId;
    }

    public String getPhotoStr() {
        return photoStr;
    }

    public void setPhotoStr(String photoStr) {
        this.photoStr = photoStr;
    }

    private String cooperationName;

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public List<CureServicePackVO> getCureServicePackVOS() {
        return cureServicePackVOS;
    }

    public void setCureServicePackVOS(List<CureServicePackVO> cureServicePackVOS) {
        this.cureServicePackVOS = cureServicePackVOS;
    }

    public static final int NO_CONSULT=0;
    public static final int FREE_CONSULT=1;
    public static final int CHARGE_CONSULT=2;


    public Long getDoctorUserId() {
        return doctorUserId;
    }

    public void setDoctorUserId(Long doctorUserId) {
        this.doctorUserId = doctorUserId;
    }

    public Integer getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(Integer agencyId) {
        this.agencyId = agencyId;
    }

    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    /**
     * @return MessageVO 取得域 messageVO 的方法。
     */
    public MessageVO getMessage() {
        return this.message;
    }

    /**
     * @param messageVO 对域 messageVO 的设置方法.
     */
    public void setMessage(MessageVO messageVO) {
        this.message = messageVO;
    }

    public Integer getRegisterFlag() {
        return registerFlag;
    }

    public void setRegisterFlag(Integer registerFlag) {
        this.registerFlag = registerFlag;
    }

    public List<String> getOnlineTimes() {
        return this.onlineTimes;
    }

    public void setOnlineTimes(List<String> onlineTimes) {
        this.onlineTimes = onlineTimes;
    }

    public List<String> getOutlineTime() {
        return this.outlineTime;
    }

    public void setOutlineTime(List<String> outlineTime) {
        this.outlineTime = outlineTime;
    }

    public String getOutlineOn() {
        return this.outlineOn;
    }

    public void setOutlineOn(String outlineOn) {
        this.outlineOn = outlineOn;
    }

    public Integer getRelation() {
        return this.relation;
    }

    public void setRelation(Integer relation) {
        this.relation = relation;
    }

    public Boolean getAttended() {
        return this.attended;
    }

    public void setAttended(Boolean attended) {
        this.attended = attended;
    }

    public String getCommentResult() {
        return this.commentResult;
    }

    public void setCommentResult(String commentResult) {
        this.commentResult = commentResult;
    }

    public Integer getPraiseNum() {
        return this.praiseNum;
    }

    public void setPraiseNum(Integer praiseNum) {
        this.praiseNum = praiseNum;
    }

    public Integer getFansNum() {
        return this.fansNum;
    }

    public void setFansNum(Integer fansNum) {
        this.fansNum = fansNum;
    }

    public String getIntroduction() {
        return this.introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public Long getDoctorId() {
        return this.doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoto() {
        if (null != this.authStatus && this.authStatus.equals(1)) {
            return ImgUtil.getDoctorPhoto(this.photo == null ? "" : this.photo);
        } else {
            return "";
        }
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    /**
     * 依据认证状态，设置医生头像： 已认证(1)：正常设置 未认证等(非1)：屏蔽
     *
     * @param photo
     * @param authState
     */
    public void setPhotoOnState(String photo, Integer authState) {
        if (null != authState && authState.equals(1)) {
            this.photo = photo;
        } else {
            this.photo = "";
        }
    }

    public String getDepartment() {
        return this.department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getTitleId() {
        return this.titleId;
    }

    public void setTitleId(Integer titleId) {
        this.titleId = titleId;
        this.title = TitleUtil.getTitle(this.titleId);
    }

    public String getHospital() {
        return this.hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public String getExpertise() {
        return StringUtils.isEmpty(this.expertise) ? "" : this.expertise;
    }

    public void setExpertise(String expertise) {
        this.expertise = expertise;
    }

    public Integer getStatus() {
        return this.status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getHospitalId() {
        return this.hospitalId;
    }

    public void setHospitalId(Integer hospitalId) {
        this.hospitalId = hospitalId;
    }

    public Integer getDepartmentId() {
        return this.departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public Integer getAuthStatus() {
        return this.authStatus;
    }

    public void setAuthStatus(Integer authStatus) {
        this.authStatus = authStatus;
    }

    public Long getBindTime() {
        return this.bindTime;
    }

    public void setBindTime(Long bindTime) {
        this.bindTime = bindTime;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public void setPayStatus(Integer payStatus) {
        this.payStatus = payStatus;
    }

    /**
     * @return Integer 取得域 consultCost 的方法。
     */
    public Integer getConsultCost() {
        return this.consultCost;
    }

    /**
     * @param consultCost 对域 consultCost 的设置方法.
     */
    public void setConsultCost(Integer consultCost) {
        this.consultCost = consultCost;
    }

    /**
     * @return Integer 取得域 balanceDiscount 的方法。
     */
    public Integer getBalanceDiscount() {
        return this.balanceDiscount;
    }

    /**
     * @param balanceDiscount 对域 balanceDiscount 的设置方法.
     */
    public void setBalanceDiscount(Integer balanceDiscount) {
        this.balanceDiscount = balanceDiscount;
    }

    /**
     * @return Integer 取得域 realPay 的方法。
     */
    public Integer getRealPay() {
        return this.realPay;
    }

    /**
     * @param realPay 对域 realPay 的设置方法.
     */
    public void setRealPay(Integer realPay) {
        this.realPay = realPay;
    }

    /**
     * @return Integer 取得域 noPayNum 的方法。
     */
    public Integer getNoPayNum() {
        return this.noPayNum;
    }

    /**
     * @param noPayNum 对域 noPayNum 的设置方法.
     */
    public void setNoPayNum(Integer noPayNum) {
        this.noPayNum = noPayNum;
    }

    public Integer getAccountStatus() {
        return this.accountStatus;
    }

    public void setAccountStatus(Integer accountStatus) {
        this.accountStatus = accountStatus;
    }

    public Integer getPatientNum() {
        return this.patientNum;
    }

    public void setPatientNum(Integer patientNum) {
        this.patientNum = patientNum;
    }

    public String getPraiseRate() {
        return this.praiseRate;
    }

    public void setPraiseRate(String praiseRate) {
        this.praiseRate = praiseRate;
    }

    public Integer getTotleReward() {
        return this.totleReward;
    }

    public void setTotleReward(Integer totleReward) {
        this.totleReward = totleReward;
    }

    public List<RewardVO> getRewardList() {
        return this.rewardList;
    }

    public void setRewardList(List<RewardVO> rewardList) {
        this.rewardList = rewardList;
    }

    public List<RewardPropVO> getRewardPropList() {
        return this.rewardPropList;
    }

    public void setRewardPropList(List<RewardPropVO> rewardPropList) {
        this.rewardPropList = rewardPropList;
    }

    public List<String> getStarsDesc() {
        return this.starsDesc;
    }

    public void setStarsDesc(List<String> starsDesc) {
        this.starsDesc = starsDesc;
    }

    public Integer getStarLevel() {
        return this.starLevel;
    }

    public void setStarLevel(Integer starLevel) {
        this.starLevel = starLevel;
    }

    public String getCommentContent() {
        return this.commentContent;
    }

    public void setCommentContent(String commentContent) {
        this.commentContent = commentContent;
    }

    public Integer getCommentStatus() {
        return this.commentStatus;
    }

    public void setCommentStatus(Integer commentStatus) {
        this.commentStatus = commentStatus;
    }

    public Integer getVideoCost() {
        return this.videoCost;
    }

    public void setVideoCost(Integer videoCost) {
        this.videoCost = videoCost;
    }

    public Integer getVideoLength() {
        return this.videoLength;
    }

    public void setVideoLength(Integer videoLength) {
        this.videoLength = videoLength;
    }

    public Integer getIsOpenVideo() {
        return this.isOpenVideo;
    }

    public void setIsOpenVideo(Integer isOpenVideo) {
        this.isOpenVideo = isOpenVideo;
    }

    public Integer getIsFirst() {
        return this.isFirst;
    }

    public void setIsFirst(Integer isFirst) {
        this.isFirst = isFirst;
    }

    public Integer getConsultPayType() {
        return this.consultPayType;
    }

    public void setConsultPayType(Integer consultPayType) {
        this.consultPayType = consultPayType;
    }

    public Integer getConsultActivityStatus() {
        return this.consultActivityStatus;
    }

    public void setConsultActivityStatus(Integer consultActivityStatus) {
        this.consultActivityStatus = consultActivityStatus;
    }

    public Integer getConsultActivityCost() {
        return this.consultActivityCost;
    }

    public void setConsultActivityCost(Integer consultActivityCost) {
        this.consultActivityCost = consultActivityCost;
    }

    public Integer getConsultActivityCostType() {
        return this.consultActivityCostType;
    }

    public void setConsultActivityCostType(Integer consultActivityCostType) {
        this.consultActivityCostType = consultActivityCostType;
    }

    public PageVO<ConsultCommentVO> getConsultCommnetPage() {
        return this.consultCommnetPage;
    }

    public void setConsultCommnetPage(PageVO<ConsultCommentVO> consultCommnetPage) {
        this.consultCommnetPage = consultCommnetPage;
    }


    public Boolean getChecked() {
        return checked;
    }

    public void setChecked(Boolean checked) {
        this.checked = checked;
    }

    public Boolean getChatting() {
        return chatting;
    }

    public void setChatting(Boolean chatting) {
        this.chatting = chatting;
    }

    public String getNotice() {
        return notice;
    }

    public void setNotice(String notice) {
        this.notice = notice;
    }

    public String getConsultationTime() {
        return consultationTime;
    }

    public void setConsultationTime(String consultationTime) {
        this.consultationTime = consultationTime;
    }

    public Integer getConsultStatus() {
        return consultStatus;
    }

    public void setConsultStatus(Integer consultStatus) {
        this.consultStatus = consultStatus;
    }

    public Integer getIsTeamLeader() {
        return isTeamLeader;
    }

    public void setIsTeamLeader(Integer isTeamLeader) {
        this.isTeamLeader = isTeamLeader;
    }

    public String getHospitalAddress() {
        return hospitalAddress;
    }

    public void setHospitalAddress(String hospitalAddress) {
        this.hospitalAddress = hospitalAddress;
    }

    public List<DoctorCooperationInfoResponse> getCooperationInfoResponses() {
        return cooperationInfoResponses;
    }

    public void setCooperationInfoResponses(List<DoctorCooperationInfoResponse> cooperationInfoResponses) {
        this.cooperationInfoResponses = cooperationInfoResponses;
    }

    public String getCooperationName() {
        return CollectionUtil.isEmpty(cooperationInfoResponses) ? StrUtil.EMPTY : cooperationInfoResponses.get(0).getCooperationName();
    }

    public void setCooperationName(String cooperationName) {
        this.cooperationName = cooperationName;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
