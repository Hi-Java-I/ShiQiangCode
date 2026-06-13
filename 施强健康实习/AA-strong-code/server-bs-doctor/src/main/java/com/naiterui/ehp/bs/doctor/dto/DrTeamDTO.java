package com.naiterui.ehp.bs.doctor.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DrTeamDTO {



    @ApiModelProperty(value = "团队id")
    private Long id;
    /**
     * 团队名称
     */
    @ApiModelProperty(value = "团队名称")
    @Column(name = "team_name")
    private String teamName;
    /**
     * 团队头像
     */
    @ApiModelProperty(value = "团队头像")
    @Column(name = "head_image")
    private String headImage;
    /**
     * 团队成员数
     */
    @Column(name = "member_count")
    private Integer memberCount;
    /**
     * 医院ID
     */
    @Column(name = "hospital_id")
    @ApiModelProperty(value = "医院Id")
    private Integer hospitalId;
    /**
     * 医院名称
     */
    @Column(name = "hospital_name")
    @ApiModelProperty(value = "医院名称")
    private String hospitalName;
    /**
     * 科室id
     */
    @Column(name = "department_id")
    @ApiModelProperty(value = "科室id")
    private Integer departmentId;
    /**
     * 科室名称
     */
    @Column(name = "department_name")
    @ApiModelProperty(value = "科室名称")
    private String departmentName;
    /**
     * 团队公告
     */
    @Column(name = "team_notice")
    @ApiModelProperty(value = "团队公告")
    private String teamNotice;

    /**
     * 团队简介
     */
    @Column(name = "team_introduction")
    @ApiModelProperty(value = "团队简介")
    private String teamIntroduction;

    /**
     * 医生id
     */
    private Long doctorId;


}
