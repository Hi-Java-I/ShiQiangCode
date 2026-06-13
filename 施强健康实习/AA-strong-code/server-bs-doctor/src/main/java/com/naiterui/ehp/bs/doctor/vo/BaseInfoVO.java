package com.naiterui.ehp.bs.doctor.vo;

import com.drstrong.health.user.vo.AgreementVO;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;
import java.util.List;

@ApiModel(value = "BaseInfoVO", description = "医生APP端首页数据接")
public class BaseInfoVO implements Serializable {

    /**
     * 健康检查申请入口：不显示<code>EXAMINE_DOCTOR_FLAG_FALSE</code>
     */
    public static final int EXAMINE_DOCTOR_FLAG_FALSE = 0;
    /**
     * 健康检查申请入口：显示<code>EXAMINE_DOCTOR_FLAG_TRUE</code>
     */
    public static final int EXAMINE_DOCTOR_FLAG_TRUE = 1;

    /**
     * 是医嘱处方医生
     */
    public static final int RECORD_RECOM_FLAG_TRUE = 1;

    /**
     * 不是医嘱处方医生
     */
    public static final int RECORD_RECOM_FLAG_FALSE = 0;

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 6219070182252005730L;

    /**
     * 医生id：<code>doctorId</code>
     */
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 医生上级代表ID：<code>parentId</code>
     */
    @ApiModelProperty(value = "医生上级代表ID")
    private Long parentId;

    /**
     * 医生姓名：<code>name</code>
     */
    @ApiModelProperty(value = "医生姓名")
    private String name;

    @ApiModelProperty("医生title")
    private String title;

    @ApiModelProperty("医生职称")
    private String jobTitle;

    @ApiModelProperty("通知栏通知")
    private NoticeBoardInfoVO noticeBoardInfo;

    @ApiModelProperty("医生加入的项目信息")
    private List<ProjectInfoVO> projectInfos;
    /**
     * 医生科室id：<code>departmentId</code>
     */
    @ApiModelProperty(value = "医生科室id")
    private Integer departmentId;

    /**
     * 医生头像url：<code>headerImageUrl</code>
     */
    @ApiModelProperty(value = "医生头像url")
    private String headerImageUrl;

    /**
     * 医生审核状态：<code>status</code>
     * (0:未认证,1:已认证,2:未通过3:再次申请认证;4未提交资料)
     */
    @ApiModelProperty(value = "医生审核状态 0:未认证,1:已认证,2:未通过3:再次申请认证;4未提交资料")
    private Integer status;

    /**
     * 推荐用药试用次数
     */
    @ApiModelProperty(value = "推荐用药试用次数")
    private int recomTrialTimes;

    /**
     * 账户可提现积分
     */
    @ApiModelProperty(value = "账户可提现积分")
    private int applyingPoint;

    /**
     * 评价数
     */
    @ApiModelProperty(value = "评价数")
    private int commentCount;

    /**
     * 首页banner轮盘：<code>banner</code>
     */
    @ApiModelProperty(value = "首页banner轮盘")
    private List<BannerVO> banner;

    /**
     * 浮动层
     */
    @ApiModelProperty(value = "浮动层")
    private List<BannerVO> layer;

    /**
     * 最新协议列表
     */
    @ApiModelProperty(value = "最新协议列表")
    private List<AgreementVO> agreementList;

    /**
     * 医生备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败, 4:要求备案
     */
    @ApiModelProperty(value = "备案状态 0:未申请备案，1:备案审核中，2:备案成功，3:备案失败, 4:要求备案")
    private Integer recordStatus;

    /**
     * 是否显示商品佣金指数：0-否，1-是：<code>showGoodsCommission</code>
     */
    @ApiModelProperty(value = "是否显示商品佣金指数：0-否，1-是")
    private Integer showGoodsCommission;

    /**
     * 阳光化标示 1不是阳光化，2是阳光化
     */
    @ApiModelProperty(value = "阳光化标示 1不是阳光化，2是阳光化")
    private Integer isPublic;

    /**
     * 上一次证书认证登记的手机号
     */
    @ApiModelProperty(value = "上一次证书认证登记的手机号")
    private String lastCertificationPhone;

    @ApiModelProperty(value = "0:不显示,1:小七指数,2:市场积分")
    private Integer showCommission;

    /**
     * 是否能够推荐检查单：<code>examine</code>
     */
    @ApiModelProperty(value = "健康检查申请入口，0：不显示，1：显示")
    private int examine;
    /**
     * 是否医嘱处方医生
     */
    @ApiModelProperty(value = "是否医嘱处方医生，1：是，0：不是")
    private int recordRecom;

    @ApiModelProperty(value = "主诉和既往史必填标识,1:必填,0:非必填")
    private Integer requiredFlag;
    
    /**
     * 是否安全用药范围医生
     */
    @ApiModelProperty(value = "是否安全用药范围医生，1：是；0：否")
    private int recomSafe;

    /**
     * 医生科室
     */
    @ApiModelProperty(value = "科室名称")
    private String departmentName;

    /**
     * 医生医院
     */
    @ApiModelProperty(value = "医院id")
    private Integer hospitalId;

    /**
     * 医生医院
     */
    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    /**
     * 最近一条公告或消息
     */
    @ApiModelProperty(value = "最近一条公告或消息(有可能为空)")
    @JsonInclude(Include.NON_NULL)
    private LateNoticeVO lateTitle;

    /**
     * 医生一级科室或自定义科室3.4添加
     */
    @ApiModelProperty(value = "一级科室或自定义科室名称")
    private String firstDepartmentName;

    /**
     * 待处理处理求药数
     */
    @ApiModelProperty(value = "待处理处理求药数")
    private Integer untreatedRequireNum;
    
    /**
     * 随访推送记录待指导数量
     */
    @ApiModelProperty(value = "随访推送记录待指导数量")
    private Long surveySendUnguidedNum;
    
    /**
     * 是否中医
     */
    @ApiModelProperty(value = "是否中医（1是 0否）")
    private int chineseMedicine;

    /**
     * 职业类型
     */
    private int careerType;

    /**
     * 开方权限
     */
    private List<Integer> prescribePermissions;

    /**
     * 是否可以创建新类型医生团队
     */
    @ApiModelProperty(value = "是否可以创建新类型医生团队 1-是 0-否")
    private Integer createNewDoctorTeamFlag = 0;

    /**
     * 阳光化收入提醒
     */
    @ApiModelProperty(value = "阳光化收入提醒，0:不显示, 1:显示")
    private Integer sunshineIncomeRemind;

    @ApiModelProperty(value = "医院显示类型 0-显示第一执业点 1-显示所属互联网医院  2-均不展示")
    private Integer hospitalDisplayType;

    @ApiModelProperty(value = "医院显示类型名称，和hospitalDisplayType有关")
    private String hospitalDisplayName;

    @ApiModelProperty(value = "是否显示 银行卡设置 0-不显示 1-显示")
    private Integer isShowBankCardSetting;

    @ApiModelProperty(value = "是否显示 我的收入 0-不显示 1-显示")
    private Integer isShowMyIncome;

    public Integer getIsShowBankCardSetting() {
        return isShowBankCardSetting;
    }

    public void setIsShowBankCardSetting(Integer isShowBankCardSetting) {
        this.isShowBankCardSetting = isShowBankCardSetting;
    }

    public Integer getIsShowMyIncome() {
        return isShowMyIncome;
    }

    public void setIsShowMyIncome(Integer isShowMyIncome) {
        this.isShowMyIncome = isShowMyIncome;
    }

    public String getHospitalDisplayName() {
        return hospitalDisplayName;
    }

    public void setHospitalDisplayName(String hospitalDisplayName) {
        this.hospitalDisplayName = hospitalDisplayName;
    }

    public Integer getHospitalDisplayType() {
        return hospitalDisplayType;
    }

    public void setHospitalDisplayType(Integer hospitalDisplayType) {
        this.hospitalDisplayType = hospitalDisplayType;
    }

    public Integer getCreateNewDoctorTeamFlag() {
        return createNewDoctorTeamFlag;
    }

    public void setCreateNewDoctorTeamFlag(Integer createNewDoctorTeamFlag) {
        this.createNewDoctorTeamFlag = createNewDoctorTeamFlag;
    }

    public int getChineseMedicine() {
        return chineseMedicine;
    }

    public void setChineseMedicine(int chineseMedicine) {
        this.chineseMedicine = chineseMedicine;
    }

    public int getShowCommission() {
        return showCommission;
    }

    public void setShowCommission(Integer showCommission) {
        this.showCommission = showCommission;
    }

    public Integer getShowGoodsCommission() {
        return showGoodsCommission;
    }

    public void setShowGoodsCommission(Integer showGoodsCommission) {
        this.showGoodsCommission = showGoodsCommission;
    }

    /**
     * @return Long 取得域 doctorId 的方法。
     */
    public Long getDoctorId() {
        return doctorId;
    }

    /**
     * @param doctorId 对域 doctorId 的设置方法.
     */
    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    /**
     * @return String 取得域 headerImageUrl 的方法。
     */
    public String getHeaderImageUrl() {
        return headerImageUrl;
    }

    /**
     * @param headerImageUrl 对域 headerImageUrl 的设置方法.
     */
    public void setHeaderImageUrl(String headerImageUrl) {
        this.headerImageUrl = headerImageUrl;
    }

    /**
     * @return Integer 取得域 status 的方法。
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * @param status 对域 status 的设置方法.
     */
    public void setStatus(Integer status) {
        this.status = status;
    }

    /**
     * @return List<BannerVO> 取得域 banner 的方法。
     */
    public List<BannerVO> getBanner() {
        return banner;
    }

    /**
     * @param banner 对域 banner 的设置方法.
     */
    public void setBanner(List<BannerVO> banner) {
        this.banner = banner;
    }

    /**
     * @return int 取得域 recomTrialTimes 的方法。
     */
    public int getRecomTrialTimes() {
        return recomTrialTimes;
    }

    /**
     * @param recomTrialTimes 对域 recomTrialTimes 的设置方法.
     */
    public void setRecomTrialTimes(int recomTrialTimes) {
        this.recomTrialTimes = recomTrialTimes;
    }

    /**
     * @return int 取得域 applyingPoint 的方法。
     */
    public int getApplyingPoint() {
        return applyingPoint;
    }

    /**
     * @param applyingPoint 对域 applyingPoint 的设置方法.
     */
    public void setApplyingPoint(int applyingPoint) {
        this.applyingPoint = applyingPoint;
    }

    /**
     * @return int 取得域 commentCount 的方法。
     */
    public int getCommentCount() {
        return commentCount;
    }

    /**
     * @param commentCount 对域 commentCount 的设置方法.
     */
    public void setCommentCount(int commentCount) {
        this.commentCount = commentCount;
    }

    public List<BannerVO> getLayer() {
        return layer;
    }

    public void setLayer(List<BannerVO> layer) {
        this.layer = layer;
    }

    public List<AgreementVO> getAgreementList() {
        return agreementList;
    }

    public void setAgreementList(List<AgreementVO> agreementList) {
        this.agreementList = agreementList;
    }

    /**
     * @return String 取得域 name 的方法。
     */
    public String getName() {
        return name;
    }

    /**
     * @param name 对域 name 的设置方法.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * @return Integer 取得域 departmentId 的方法。
     */
    public Integer getDepartmentId() {
        return departmentId;
    }

    /**
     * @param departmentId 对域 departmentId 的设置方法.
     */
    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public Integer getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(Integer recordStatus) {
        this.recordStatus = recordStatus;
    }

    public Integer getIsPublic() {
        return isPublic;
    }

    public void setIsPublic(Integer isPublic) {
        this.isPublic = isPublic;
    }

    public String getLastCertificationPhone() {
        return lastCertificationPhone;
    }

    public void setLastCertificationPhone(String lastCertificationPhone) {
        this.lastCertificationPhone = lastCertificationPhone;
    }

    public int getExamine() {
        return examine;
    }

    public void setExamine(int examine) {
        this.examine = examine;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public int getRecordRecom() {
        return recordRecom;
    }

    public void setRecordRecom(int recordRecom) {
        this.recordRecom = recordRecom;
    }

    public Integer getRequiredFlag() {
        return requiredFlag;
    }

    public void setRequiredFlag(Integer requiredFlag) {
        this.requiredFlag = requiredFlag;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public LateNoticeVO getLateTitle() {
        return lateTitle;
    }

    public void setLateTitle(LateNoticeVO lateTitle) {
        this.lateTitle = lateTitle;
    }
    
    public void setRecomSafe(int recomSafe) {
		this.recomSafe = recomSafe;
	}
    
    public int getRecomSafe() {
		return recomSafe;
	}

    public String getFirstDepartmentName() {
        return firstDepartmentName;
    }

    public void setFirstDepartmentName(String firstDepartmentName) {
        this.firstDepartmentName = firstDepartmentName;
    }

    public Integer getUntreatedRequireNum() {
        return untreatedRequireNum;
    }

    public void setUntreatedRequireNum(Integer untreatedRequireNum) {
        this.untreatedRequireNum = untreatedRequireNum;
    }

    public Long getSurveySendUnguidedNum() {
		return surveySendUnguidedNum;
	}

	public void setSurveySendUnguidedNum(Long surveySendUnguidedNum) {
		this.surveySendUnguidedNum = surveySendUnguidedNum;
	}

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public Integer getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(Integer hospitalId) {
        this.hospitalId = hospitalId;
    }

    public Integer getSunshineIncomeRemind() {
        return sunshineIncomeRemind;
    }

    public void setSunshineIncomeRemind(Integer sunshineIncomeRemind) {
        this.sunshineIncomeRemind = sunshineIncomeRemind;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<ProjectInfoVO> getProjectInfos() {
        return projectInfos;
    }

    public void setProjectInfos(List<ProjectInfoVO> projectInfos) {
        this.projectInfos = projectInfos;
    }

    public NoticeBoardInfoVO getNoticeBoardInfo() {
        return noticeBoardInfo;
    }

    public void setNoticeBoardInfo(NoticeBoardInfoVO noticeBoardInfo) {
        this.noticeBoardInfo = noticeBoardInfo;
    }

    public int getCareerType() {
        return careerType;
    }

    public void setCareerType(int careerType) {
        this.careerType = careerType;
    }

    public List<Integer> getPrescribePermissions() {
        return prescribePermissions;
    }

    public void setPrescribePermissions(List<Integer> prescribePermissions) {
        this.prescribePermissions = prescribePermissions;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
