package com.drstrong.health.common.vo.team;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.Period;
import java.util.Date;

@Data
@ApiModel("医生团队患者池出参")
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamPatientResponse {

    @ApiModelProperty(value = "医生团队患者池ID")
    private Long doctorTeamPatientInfoId;

    @ApiModelProperty(value = "医生团队ID")
    private Long teamId;

    @ApiModelProperty(value = "医生或者患者姓名搜索")
    private String searchName;

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "项目名称")
    private String projectName;

    @ApiModelProperty(value = "患者ID", required = true)
    private Long patientId;

    @ApiModelProperty(value = "患者ucId", required = true)
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名", required = true)
    private String patientName;

    @ApiModelProperty(value = "患者昵称", required = true)
    private String patientNickName;

    @ApiModelProperty(value = "患者头像", required = true)
    private String patientHeadUrl;

    @ApiModelProperty(value = "患者性别")
    private Integer gender;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "咨询时间")
    private Date pickTime;

    @ApiModelProperty(value = "绑定状态：0-待绑定 1-待接诊 2-已接诊 3-已拒诊")
    private Integer bindStatus;

    @ApiModelProperty(value = "绑定状态：0-待绑定 1-待接诊 2-已接诊 3-已拒诊")
    private Integer originBindStatus;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;

    @ApiModelProperty(value = "量表填写状态 0未填写 1已填写")
    private Integer scaleStatus;

    @ApiModelProperty(value = "活动项目量表关联表id")
    private Long scaleRecordId;

    /**
     * 重写 idCard 的set方法
     */
    public void setIdCard(String idCard) {
        if (idCard != null) {
            this.idCard = idCard;
            this.patientAge = getAgeFromIdCard(idCard);
        }
    }

    public static Integer getAgeFromIdCard(String idCard) {
        if (idCard == null || idCard.length() != 18) {
            return null;
        }

        // 提取出生年月日
        String birthStr = idCard.substring(6, 14); // 例如：19900101
        int birthYear = Integer.parseInt(birthStr.substring(0, 4));
        int birthMonth = Integer.parseInt(birthStr.substring(4, 6));
        int birthDay = Integer.parseInt(birthStr.substring(6, 8));

        // 当前日期
        LocalDate now = LocalDate.now();
        LocalDate birthDate = LocalDate.of(birthYear, birthMonth, birthDay);

        // 年龄计算
        Period period = Period.between(birthDate, now);
        return period.getYears();
    }

    public void setPatientNickName(String patientNickName) {
        this.patientNickName = patientNickName;
        // 如果患者姓名为空，自动使用昵称填充
        if (this.patientName == null || this.patientName.trim().isEmpty()) {
            this.patientName = patientNickName;
        }
    }

    /**
     * 重写 patientName 的set方法
     */
    public void setPatientName(String patientName) {
        if (StrUtil.isNotEmpty(patientName)) {
            this.patientName = patientName;
            return;
        }
        if (StrUtil.isNotEmpty(patientNickName)) {
            this.patientName  = patientNickName;
        }
    }

}
