package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.math.BigDecimal;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DrTeamVO {

    @ApiModelProperty(value = "团队id")
    private Long id;

    /**
     * 职称
     */
    @ApiModelProperty(value = "职称")
    private String titleName;

    /**
     * 团长id
     */
    @ApiModelProperty(value = "团长id")
    private Long teamLeaderId;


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
    @Column(name = "head_image")
    private String headImage;

    /**
     * 医生头像
     */
    @ApiModelProperty(value = "医生头像")
    private String doctorHeadImage;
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

    @ApiModelProperty(value = "公告显示标识 0-查看 1-编辑")
    private Integer teamNoticeFlag = 0;

    /**
     * 患者数
     */
    @ApiModelProperty(value = "患者数")
    private Integer patientCount;


    /**
     * 处方数
     */
    @ApiModelProperty(value = "处方数")
    private Integer recommendCount;

    /**
     * 推荐已购处方数
     */
    @ApiModelProperty(value = "推荐已购处方数")
    private Integer BuyRecommendedCount;


    /**
     * 已购处方数
     */
    @ApiModelProperty(value = "已购处方数")
    private Integer BuyRecommendCount;


    /**
     * 咨询数
     */
    @ApiModelProperty(value = "咨询数")
    private Integer consultSessionCount;

    /**
     * 销售额
     */
    @ApiModelProperty(value = "销售额")
    private BigDecimal sales;

    @ApiModelProperty("累计患者满意度")
    private BigDecimal satisfactionCnt;

    @ApiModelProperty("累计患者赠送锦旗")
    private BigDecimal flagCnt;

    /**
     * 加入状态字段
     *  0.成功加入团队1.本人是该团队团长 2.本人是该团队团员
     */
    @ApiModelProperty(value = "加入字段返回字段, 0.成功加入团队1.本人是该团队团长 2.本人是该团队团员")
    private Integer status;


    /**
     * 群聊id
     */
    @ApiModelProperty(value = "group_id")
    private String groupId;


    @ApiModelProperty(value = "团队数据")
    private Object teamDataResponse;


    @ApiModelProperty(value = "邀请患者团队二维码")
    private String patientSpearCode;

    @ApiModelProperty(value = "团队类型：1-普通医生团队 2-项目医生团队")
    private Integer teamType;

}
