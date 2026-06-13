package com.naiterui.ehp.bs.doctor.vo;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 患者病历页信息：个人信息+分组信息+病情信息
 * @Description

 * @version 2017年6月9日 by wangchuan
 */
public class PatientInfoVO {
    /** 患者个人信息 */
    @ApiModelProperty(value = "患者个人信息")
    private PatientRemarkInfoVO patientRemarkInfo;

    /** 患者所属分组（多个分组） */
    @ApiModelProperty(value = "患者所属分组列表")
    private List<PatientGroupVo> patientGroupList;

    /**
     *  就诊人信息详情
     */
    @ApiModelProperty(value = "就诊人信息详情")
    private PatientProfileCommonVO patientProfileCommonVO;


    /** 患者基本病情(2.18之后就没有了) */
    @ApiModelProperty(value = "患者基本病情(2.18版本之后忽用！)")
    private PatientDiseaseVO patientDisease;

    @ApiModelProperty(value = "诊断")
    private List<String> patientDiagnosis;

    /** 家庭关系列表 */
    @ApiModelProperty(value = "家庭关系列表（包含全部）")
    private List<MemberVO> relationList;

    /** 患者用户中心id */
    @ApiModelProperty(value = "患者用户中心id")
    @JsonSerialize(using = ToStringSerializer.class)
    private String ucPatientId;

    /** 群聊id */
    @ApiModelProperty(value = "群聊id")
    private String groupId;

    @ApiModelProperty(value = "会话状态 1 有环信群聊仍然关注 2 有环信群聊取消关注公众号 3 无环信群聊且取消关注公众号")
    private Integer sessionStatus;

    public PatientProfileCommonVO getPatientProfileCommonVO() {
        return patientProfileCommonVO;
    }

    public void setPatientProfileCommonVO(PatientProfileCommonVO patientProfileCommonVO) {
        this.patientProfileCommonVO = patientProfileCommonVO;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public PatientDiseaseVO getPatientDisease() {
        return patientDisease;
    }

    public void setPatientDisease(PatientDiseaseVO patientDisease) {
        this.patientDisease = patientDisease;
    }

    public List<String> getPatientDiagnosis() {
        return patientDiagnosis;
    }

    public void setPatientDiagnosis(List<String> patientDiagnosis) {
        this.patientDiagnosis = patientDiagnosis;
    }

    public PatientRemarkInfoVO getPatientRemarkInfo() {
        return patientRemarkInfo;
    }

    public void setPatientRemarkInfo(PatientRemarkInfoVO patientRemarkInfo) {
        this.patientRemarkInfo = patientRemarkInfo;
    }

    public List<PatientGroupVo> getPatientGroupList() {
        return patientGroupList;
    }

    public void setPatientGroupList(List<PatientGroupVo> patientGroupList) {
        this.patientGroupList = patientGroupList;
    }

    public List<MemberVO> getRelationList() {
        return relationList;
    }

    public void setRelationList(List<MemberVO> relationList) {
        this.relationList = relationList;
    }

    public String getUcPatientId() {
        return ucPatientId;
    }

    public void setUcPatientId(String ucPatientId) {
        this.ucPatientId = ucPatientId;
    }

    public Integer getSessionStatus() {
        return sessionStatus;
    }

    public void setSessionStatus(Integer sessionStatus) {
        this.sessionStatus = sessionStatus;
    }
}
