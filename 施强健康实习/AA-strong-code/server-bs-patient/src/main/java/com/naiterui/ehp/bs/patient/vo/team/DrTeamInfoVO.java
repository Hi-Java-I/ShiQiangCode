package com.naiterui.ehp.bs.patient.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.io.Serializable;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DrTeamInfoVO implements Serializable {

    private static final long serialVersionUID = 3544917565811171374L;

    /**
     * 团队id
     */
    @ApiModelProperty(value = "团队id")
    private Long id;

    /**
     * 团长id
     */
    @ApiModelProperty(value = "团长id")
    private Long teamLeaderId;

    /**
     * 团长id
     */
    @ApiModelProperty(value = "团长用户中心id")
    private Long ucTeamLeaderId;

    /**
     * 团长名称
     */
    @ApiModelProperty(value = "团长名称")
    private String teamLeaderName;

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
    private String headImage;

    /**
     * 团队成员数
     */
    @ApiModelProperty(value = "团队成员数")
    private Integer memberCount;

    /**
     * 团队简介
     */
    @ApiModelProperty(value = "团队简介")
    private String teamIntroduction;

    /**
     * 邀请患者团队二维码
     */
    @ApiModelProperty(value = "邀请患者团队二维码")
    private String patientSpearCodeUrl;

    /**
     * 医生分页信息
     */
    @ApiModelProperty(value = "团队医生分页信息")
    private PageVO<DoctorVO> doctorPage;
}
