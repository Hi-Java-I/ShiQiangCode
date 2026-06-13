package com.drstrong.health.imapi.domain.vo;

import com.drstrong.health.imapi.domain.dto.ChatSummaryInfoDTO;
import com.drstrong.health.imapi.domain.model.GuideResultChatSummary;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Accessors(chain = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatSummaryInfoVO {

    /**====================医生信息===========================+*/

    @ApiModelProperty(value = "医生id" )
    private Long doctorId;

    @ApiModelProperty(value = "医院ID，0代表其他" )
    private Integer hospitalId;

    @ApiModelProperty(value = "医院名称" )
    private String hospitalName;

    @ApiModelProperty(value = "医生姓名" )
    private String doctorName;

    @ApiModelProperty(value = "医生头像头像" )
    private String doctorHeadUrl;

    /**====================患者信息===========================+*/

    @ApiModelProperty(value = "患者ID" )
    private Long patientId;

    @ApiModelProperty(value = "患者姓名" )
    private String patientName;


    @ApiModelProperty(value = "患者头像" )
    private String patientHeadUrl;

    @ApiModelProperty(value = "患者年龄" )
    private Integer age;

    @ApiModelProperty(value = "患者性别：0.女 1.男" )
    private Integer gender;

    /**====================聊天小结信息===========================
     * @see ChatSummaryInfoDTO
     */
    @ApiModelProperty("聊天小结ID")
    private String chatSummaryId;
    @ApiModelProperty("群聊id")
    private String groupId;
    @ApiModelProperty("群类型,0医患群、1医生团队群、2私聊群")
    private Integer groupType;
    @ApiModelProperty("内容")
    private String contents;
    @ApiModelProperty("导诊结果")
    private GuideResultChatSummary guideResultChatSummary;
    @ApiModelProperty("环信msg_id")
    private List<String> msgIdList;
    @ApiModelProperty("doctor ucId")
    private Long ucDoctorId;
    @ApiModelProperty("patient ucId")
    private Long ucPatientId;
    @ApiModelProperty(value = "聊天记录开始时间" )
    @JsonFormat(pattern= "MM月dd日",timezone = "GMT+8")
    @DateTimeFormat(pattern = "MM月dd日")
    private Date chatRecordStartTime;
    @ApiModelProperty(value = "聊天记录结束时间" )
    @JsonFormat(pattern= "MM月dd日",timezone = "GMT+8")
    @DateTimeFormat(pattern = "MM月dd日")
    private Date chatRecordEndTime;
    @ApiModelProperty(value = "1 医生，0患者，6销售， 7 医助" )
    private Integer createByIdentityType;
    @ApiModelProperty(value = "环信username  即平台的用户id")
    private Long createBy;
    @ApiModelProperty(value = "创建人姓名")
    private String createByName;
    @ApiModelProperty(value = "0-未转发 1-已转发")
    private Integer pushStatus;
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;
    @ApiModelProperty(value = "是否允许修改 0不允许 1允许")
    private Integer canChange;
    @ApiModelProperty("职称")
    private String academicTitle;
    @ApiModelProperty("科室")
    private String departmentName;
    @ApiModelProperty("工单ID")
    private List<Long> workOrderIds;
    @ApiModelProperty(" 0 - 默认小结, 1 - AI生成的导诊小结")
    private Integer type;
    @ApiModelProperty("父处方编号")
    private List<String> parentSns;


    /**====================虚拟电话===========================+*/
    @ApiModelProperty(value = "通话记录ID")
    private Long cdrId;
    @ApiModelProperty("拨打时间")
    private String tcccStartTime;
    @ApiModelProperty("主叫方姓名")
    private String callerName;

    private Long cureReserveId;
}
