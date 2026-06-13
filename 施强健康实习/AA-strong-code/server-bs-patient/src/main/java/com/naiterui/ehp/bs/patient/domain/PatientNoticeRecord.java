package com.naiterui.ehp.bs.patient.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 患者通知记录实体类
 */
@Data
@Accessors(chain = true)
@Builder
@TableName("patient_notice_record")
@ApiModel("患者通知记录实体")
public class PatientNoticeRecord {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("患者ucId")
    private Long ownerUcUserId;

    @ApiModelProperty("对象id  医生公告及门诊更新对应医生ucDoctorId, 医生团队相关对应doctorTeamId")
    private Long toUcUserId;

    /**
     * @See com.drstrong.health.common.enums.PatientNoticeRecordTypeEnum
     */
    @ApiModelProperty("公告类型：1-医生发布公告 2-医生更新门诊时间 3-待医生团队接诊 4-医生团队无人接诊  PatientNoticeRecordTypeEnum")
    private Integer noticeType;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("内容ID")
    private Long contentId;

    @ApiModelProperty("业务ID")
    private String businessId;

    @ApiModelProperty("是否已读: 0-未读,1-已读")
    private Integer readFlag;

    @ApiModelProperty("已读时间")
    private Date readTime;

    @ApiModelProperty("事件发生事件")
    private Date bizEventTime;

    @ApiModelProperty("备注")
    private String remarks;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改人")
    private Long changedBy;

    @ApiModelProperty("修改时间")
    private Date changedAt;

    @TableLogic
    @ApiModelProperty("是否删除（0未删，1已删）")
    private Boolean delFlag;

}