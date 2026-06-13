package com.naiterui.ehp.bs.doctor.vo;

import cn.hutool.core.text.CharSequenceUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.google.common.base.MoreObjects;

import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.ehp.bp.domain.Patient;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.Objects;

/**
 * 医生对患者的备注个人基本信息
 *
 * @version 2017年6月7日 by wangchuan
 * @Description
 */
@Data
public class PatientRemarkInfoVO {
    /**
     * 患者头像
     */
    @ApiModelProperty(value = "患者头像")
    @JsonInclude(Include.NON_NULL)
    private String patientIcon;

    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID")
    @JsonInclude(Include.NON_NULL)
    private Long patientId;

    /**
     * 患者医生备注名
     */
    @ApiModelProperty(value = "患者医生备注名")
    private String remarkName;

    /**
     * 患者昵称
     */
    @ApiModelProperty(value = "患者昵称")
    private String nickName;

    /**
     * 患者显示姓名
     */
    @ApiModelProperty(value = "患者显示姓名")
    private String name;

    /**
     * 患者性别
     */
    @ApiModelProperty(value = "患者性别:0.女 1.男")
    private Integer gender;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄")
    private Integer age;

    /**
     * 地址
     */
    @ApiModelProperty(value = "地址")
    @JsonInclude(Include.NON_NULL)
    private String address;

    /** 患者手机号 */
    //@ApiModelProperty(value = "患者手机号")
    //@JsonInclude(Include.NON_NULL)
    //private String phone;

    /**
     * 是否提示患者填写的基本信息：0.不提示 1.提示
     */
    @ApiModelProperty(value = "是否提示患者填写的基本信息：0.不提示 1.提示", allowableValues = "0,1")
    @JsonInclude(Include.NON_NULL)
    private Integer showTips;

    /**
     * 关注医生时间
     */
    @ApiModelProperty(value = "关注医生时间")
    @JsonInclude(Include.NON_NULL)
    private Long createTime;
    
    @ApiModelProperty(value = "关注医生时间（格式化）")
    private String firstRelationTime;

    /**
     * 扫码来源（关注来源）
     */
    @ApiModelProperty(value = "扫码来源：1.app  2.pc  3.推荐活动关注     4.线上诊室")
    @JsonInclude(Include.NON_NULL)
    private Integer source;

    /**
     * 会话收费金额
     */
    @ApiModelProperty(value = "会话收费金额")
    @JsonInclude(Include.NON_NULL)
    private Integer consultCost;

    /**
     * 账户状态
     */
    @ApiModelProperty(value = "账户状态:0.正常  1.禁用")
    @JsonInclude(Include.NON_NULL)
    private Integer accountStatus;

    /**
     * 编辑页面，提示(采用)信息
     */
    @ApiModelProperty(value = "编辑页面，提示(采用)信息")
    @JsonInclude(Include.NON_NULL)
    private PatientRemarkInfoVO tipsInfo;

    /**
     * 取消关注公众号状态 0：未知；1：未取消；2：已取消'：<code>cancel</code>
     */
    @ApiModelProperty(value = "取消关注公众号状态 0：未知；1：未取消；2：已取消")
    private Integer cancel = 1;

    /**
     * 扫码来源APP：<code>SCAN_CODE_SOURCE_APP</code>
     */
    public static final int SCAN_CODE_SOURCE_APP = 1;
    /**
     * 扫码来源PC：<code>SCAN_CODE_SOURCE_PC</code>
     */
    public static final int SCAN_CODE_SOURCE_PC = 2;

    /**
     * 是否提示患者填写的基本信息：0.不提示
     */
    public static final Integer SHOW_TIPS_FALSE = 0;
    /**
     * 是否提示患者填写的基本信息：1.提示
     */
    public static final Integer SHOW_TIPS_TRUE = 1;

    /**
     * 关注来源显示文本
     */
    @ApiModelProperty(value = "关注来源显示文本")
    @JsonInclude(Include.NON_NULL)
    private String sourceMsg;

    /**
     * 关注来源提示文本
     */
    @ApiModelProperty(value = "关注来源提示文本 ")
    @JsonInclude(Include.NON_NULL)
    private String sourceTips;

    /**
     * 患者用户中心id
     */
    @ApiModelProperty(value = "患者用户中心id")
    private String ucPatientId;

    @ApiModelProperty(value = "与name的区别：不会被remarkName替换，有真实姓名则为真实姓名，没有则为昵称")
    private String realName;
    /**
     * 问诊咨询次数
     */
    @ApiModelProperty("问诊咨询次数")
    private Integer consultTimes = 0;

    /**
     * 服务次数
     */
    @ApiModelProperty("服务次数")
    private Integer serviceTimes = 0;

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this)
                          .add("patientIcon", patientIcon)
                          .add("patientId", patientId)
                          .add("remarkName", remarkName)
                          .add("nickName", nickName)
                          .add("name", name)
                          .add("gender", gender)
                          .add("age", age)
                          .add("address", address)
                          .add("showTips", showTips)
                          .add("createTime", createTime)
                          .add("source", source)
                          .add("consultCost", consultCost)
                          .add("accountStatus", accountStatus)
                          .add("tipsInfo", tipsInfo)
                          .add("sourceMsg", sourceMsg)
                          .add("sourceTips", sourceTips)
                          .add("regTime", regTime)
                          .toString();
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("注册时间")
    private Date regTime;

    @ApiModelProperty("是否授权（0：否 1：是）")
    private Integer authorized;

    @ApiModelProperty("认证状态,0:未认证,1:已认证")
    private Integer status;

    @ApiModelProperty("是否建档,0未建档,1已建档")
    private Integer archive;


    /**
     * 填充医生对患者的备注
     */
    public void fillDrPatientRemarkname(DrPatientRemarkname remarkInfo) {
        if (Objects.nonNull(this.patientId)) {
            remarkInfo.setPatientId(this.patientId);
        }
        remarkInfo.setRemarkName(this.remarkName);
        if (Objects.nonNull(this.gender)) {
            remarkInfo.setGender(this.gender);
        }
        if (Objects.nonNull(this.age)) {
            remarkInfo.setAge(this.age);
        }
        if (CharSequenceUtil.isNotBlank(this.address)) {
            remarkInfo.setAddress(this.address);
        }
    }

    /**
     * 通过患者填充患者信息
     */
    public void fillByPatient(Patient patient, String cityName) {
        if (Objects.isNull(this.gender)) {
            this.setGender(patient.getGender());
        }
        if (Objects.isNull(this.age)) {
            this.setAge(patient.getAge());
        }
        if (CharSequenceUtil.isBlank(this.address)) {
            this.setAddress(cityName);
        }
    }
}
