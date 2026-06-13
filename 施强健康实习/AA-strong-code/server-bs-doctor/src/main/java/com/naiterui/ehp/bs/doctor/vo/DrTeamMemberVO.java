package com.naiterui.ehp.bs.doctor.vo;


import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * <p>
 * 医生团队成员
 * </p>
 *
 * @author cf
 * @since 2021-08-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name ="dr_team_member")
public class DrTeamMemberVO extends BaseEntity implements Serializable {




    /**
     * 团队ID
     */
    @Column(name = "team_id")
    private Long teamId;
    /**
     * 医生ID
     */
    @Column(name = "doctor_id")
    @ApiModelProperty(value = "一期的返回参数，不要管")
    private Long doctorId;

    /**
     *  职称id
     */
    @Column(name = "title_id")
    private Integer titleId;
    /**
     * 科室id：<code>departmentId</code>
     */
    @Column(name = "department_id")
    private Integer departmentId;
    /**
     * 自定义科室名：<code>customDepartment</code>
     */
    @Column(name = "department_name")
    private String departmentName;
    /**
     * 医院id：<code>hospitalId</code>
     */
    @Column(name = "hospital_id")
    private Integer hospitalId;
    /**
     * 自定义医院名：<code>hospitalName</code>
     */
    @Column(name = "hospital_name")
    private String hospitalName;

    /**
     * 医生姓名
     */
    @Column(name = "doctor_name")
    @ApiModelProperty(value = "医生姓名,一期回参")
    private String doctorName;


    /**
     * 医生头像
     */
    @Column(name = "doctor_head_img")
    @ApiModelProperty(value = "医生头像，一期的返回参数")
    private String doctorHeadImg;

    /**
     * 是否领导
     */
    @ApiModelProperty(value = "是否团长")
    private Boolean isLeader;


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
     * 推荐处方数
     */
    @ApiModelProperty(value = "推荐处方数")
    private Integer BuyRecommendedCount;


    /**
     * 销售额
     */
    @ApiModelProperty(value = "销售额")
    private BigDecimal sales;

    /**
     * 职称
     */
    @ApiModelProperty(value = "职称")
    private String titleName;

    /**
     * 姓名拼音
     */
    @ApiModelProperty(value = "姓名拼音")
    private String nameAlphabet ;


    /**
     * 成员类型：1医生，6医助
     */
    @Column(name = "member_type")
    @ApiModelProperty(value = "成员类型：1医生，6医助")
    private Integer memberType;


    /**
     * 成员用户中心id
     */
    @Column(name = "uc_member_id")
    @ApiModelProperty(value = "成员用户中心id")
    private Long ucMemberId;


    /**
     * 成员id
     */
    @Column(name = "member_id")
    @ApiModelProperty(value = "成员id")
    private Long memberId;



    /**
     * 成员姓名
     */
    @Column(name = "member_name")
    @ApiModelProperty(value = "成员姓名")
    private String memberName;

    /**
     * 成员头像
     */
    @Column(name = "member_head_url")
    @ApiModelProperty(value = "成员头像")
    private String memberHeadUrl;

    /**
     * 群角色：1成员，2管理员
     */
    @Column(name = "group_role")
    @ApiModelProperty(value = "群角色：1-成员 2-管理员 3-上级专家")
    private Integer groupRole;

    /**
     * 入群时间
     */
    @Column(name = "join_time")
    @ApiModelProperty(value = "入群时间")
    @JsonFormat(pattern = DateUtil.DATE_FORMAT_IN_COMMA_DATE, timezone = "GMT+8")
    private Date joinTime;


    /**
     * 是否显示数据
     */
    @ApiModelProperty(value = "是否显示数据")
    private Boolean isShowData;


    /**
     * 医生简介
     */
    @ApiModelProperty(value = "医生简介")
    private String introduction;


    /**
     * 医生简介
     */
    @ApiModelProperty(value = "专业与擅长")
    private String expertise;


    public static final int ADD_MANAGER = 1;
    public static final int CANCEL_MANAGER = 2;

    public static final int NOT_SHOW = 0;
    public static final int SHOW = 1;


    public static final int ROLE_LEADER = 0;
    public static final int ROLE_MEMBER = 1;
    public static final int ROLE_ADMIN = 2;


    @ApiModelProperty(value = "管理员标识 1-设为管理员 2-取消管理员 0-不显示")
    @Transient
    private Integer manager = 0;


    @ApiModelProperty(value = "移除标识 1-显示 0-不显示")
    @Transient
    private Integer remove = 0;

}
