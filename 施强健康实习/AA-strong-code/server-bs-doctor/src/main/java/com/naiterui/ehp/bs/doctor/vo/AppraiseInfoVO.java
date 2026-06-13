package com.naiterui.ehp.bs.doctor.vo;

import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 医生评价接口返回VO
 * @author 王泽浩
 * @since 1.0.0
 */
@SuppressWarnings("unused")
@ApiModel(value = "医生评价", description = "医生评价接口返回数据")
public class AppraiseInfoVO implements java.io.Serializable {

    private static final long serialVersionUID = 3344901478382878049L;

    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    /**
     * 医患关系状态 0：正常  1：删除
     */
    @ApiModelProperty(value = "医患关系状态 0：正常  1：删除")
    private Integer relationFlag;

    /**
     * 医患关系描述
     */
    @ApiModelProperty(value = "医患关系描述")
    private String relationFlagMsg;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    /**
     * 患者头像地址
     */
    @ApiModelProperty(value = "患者头像地址")
    private String patientHeadUrl;

    /**
     * 评价级别，1、2、3、4、5 默认5星
     */
    @ApiModelProperty(value = "评价级别，1、2、3、4、5  默认5星")
    private Integer starLevel;

    /**
     * 评价内容
     */
    @ApiModelProperty(value = "评价内容")
    private String commentContent;

    /**
     * 评价时间 如果不是本年度的话,显示年月日,如果是本年年度的话,显示 mm月dd日 HH:MM
     */
    @ApiModelProperty(value = "评价时间 如果不是本年度的话,显示年月日,如果是本年年度的话,显示 mm月dd日 HH:MM")
    private String time;

    /**
     * 打赏总分
     */
    @ApiModelProperty(value = "打赏总分")
    private int totalPoint;

    /**
     * 打赏详情
     */
    @ApiModelProperty(value = "打赏详情")
    private List<RewardPropVO> props;

    public Long getPatientId() {
        return this.patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return this.patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPatientHeadUrl() {
        return this.patientHeadUrl;
    }

    public void setPatientHeadUrl(String patientHeadUrl) {
        this.patientHeadUrl = patientHeadUrl;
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

    public String getTime() {
        return this.time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getTotalPoint() {
        return this.totalPoint;
    }

    public void setTotalPoint(int totalPoint) {
        this.totalPoint = totalPoint;
    }

    public List<RewardPropVO> getProps() {
        return this.props;
    }

    public void setProps(List<RewardPropVO> props) {
        this.props = props;
    }

    public Integer getRelationFlag() {
        return this.relationFlag;
    }

    public void setRelationFlag(Integer relationFlag) {
        this.relationFlag = relationFlag;
    }

    public String getRelationFlagMsg() {
        return this.relationFlagMsg;
    }

    public void setRelationFlagMsg(String relationFlagMsg) {
        this.relationFlagMsg = relationFlagMsg;
    }

    @Override
    public String toString() {
        return "AppraiseInfoVO{" +
                "patientId=" + this.patientId +
                ", relationFlag=" + this.relationFlag +
                ", relationFlagMsg='" + this.relationFlagMsg + '\'' +
                ", patientName='" + this.patientName + '\'' +
                ", patientHeadUrl='" + this.patientHeadUrl + '\'' +
                ", starLevel=" + this.starLevel +
                ", commentContent='" + this.commentContent + '\'' +
                ", time='" + this.time + '\'' +
                ", totalPoint=" + this.totalPoint +
                ", props=" + this.props +
                '}';
    }
}
