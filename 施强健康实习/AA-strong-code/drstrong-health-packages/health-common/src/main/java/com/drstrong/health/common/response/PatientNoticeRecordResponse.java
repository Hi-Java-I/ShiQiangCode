package com.drstrong.health.common.response;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@Accessors(chain = true)
public class PatientNoticeRecordResponse implements Serializable {

    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("患者ucId")
    private Long ownerUcUserId;

    @ApiModelProperty("对象id  医生公告及门诊更新对应医生ucDoctorId, 医生团队相关对应doctorTeamId")
    private Long toUcUserId;

    @ApiModelProperty("公告类型(2-医生更新门诊时间,3-医生发布公告)")
    private Integer noticeType;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("内容ID")
    private Long contentId;

    @ApiModelProperty("内容")
    private String content;

    @ApiModelProperty("内容对象")
    private PatientNoticeRecordContentBO contentBO;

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

    /**
     * 重写content 的 set方法
     */
    public PatientNoticeRecordResponse setContent(String content) {
//        this.content = content;
        this.contentBO = JSONObject.parseObject(content, PatientNoticeRecordContentBO.class);
        return this;
    }

}
