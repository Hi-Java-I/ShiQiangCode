package com.drstrong.health.cure.vo.reserve;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.cure.dto.CureConsultHistoryDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * @author xialiang
 * @Description
 * @date Created in 17:02 2021/9/9
 */
@Data
@Slf4j
public class CureReserveOrderNewVO {

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "业务类型关联关系")
    private List<ReserveSourceRelationVO> reserveSourceRelations;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "医生确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer doctorConfirmType;

    @ApiModelProperty(value = "患者确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer patientConfirmType;

    @ApiModelProperty(value = "医生意向复诊日期")
    private Date doctorIntentionDate;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;


    @ApiModelProperty(value = "医生意向复诊提醒具体时间段:0-未设置 1-上午 2-下午")
    private Integer doctorIntentionDateDetail;

    /**
     * 生成规则
     * 门诊预约：C+日期+3位随机+4位自增，如C2109082350001
     * 体检预约：T+日期+3位随机+4位自增，如T2109082340001
     * 手术预约：O+日期+3位随机+4位自增，如T2109082350001
     */
    @ApiModelProperty(value = "订单号")
    private String reserveSn;

    @ApiModelProperty(value = "患者ucid")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约 4：预约挂号")
    private Integer reserveType;

    @ApiModelProperty(value = "预约日期")
    private String reserveDateStr;

    @ApiModelProperty(value = "预约日期")
    private Date reserveDate;

    @ApiModelProperty(value = "原预约就诊时间")
    private String oldReserveDate;

    @ApiModelProperty(value = "创建日期 开始")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createdAtFrom;

    @ApiModelProperty(value = "创建日期 截止")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date createdAtTo;

    @ApiModelProperty(value = "医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "身份证")
    private String idCard;

    @ApiModelProperty(value = "性别")
    private Integer gender;

    @ApiModelProperty(value = "年龄")
    private Integer age;

    @ApiModelProperty(value = "电话")
    private Long mobile;

    @ApiModelProperty(value = "医院id")
    private Long hospitalId;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "医院经纬度坐标值")
    private String coordinate;

    @ApiModelProperty(value = "医院地址信息")
    private String address;

    @ApiModelProperty(value = "科室")
    private String department;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "职称")
    private String academicTitle;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty(value = "预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期 8：预约成功 9：预约取消  10：已取号 11：已退号 12： 过期失效 ")
    private Integer reserveState;

    @ApiModelProperty(value = "医生头像URL")
    private String doctorHeadUrl;

    @ApiModelProperty(value = "患者头像URL")
    private String patientHeadUrl;

    @ApiModelProperty(value = "问诊id")
    private Long cureId;

    @ApiModelProperty(value = "1是海南公众号   2是桐庐公众号")
    private Integer agencyId;

    @ApiModelProperty(value = "1是海南公众号   2是桐庐公众号")
    private String agencyHospitalName;


    @ApiModelProperty(value = "问诊记录")
    private CureConsultHistoryDTO cureConsultHistory;

    @ApiModelProperty(value = "操作日志")
    private List<CureReserveLogs> operationLog;

    /**
     * 销售用户中心Id
     */
    private Long bdUserId;

    @ApiModelProperty(value = "原因type：0: 正常  \n" +
            "取消预约理由：\n" +
            "1 已有其他安排，无法接诊  \n" +
            "2 患者计划有变，提出取消\n" +
            "3 其他\n" +
            "4 健管编辑诊疗记录\n" +
            "5 无需复诊\n" +
            "6 处方作废\n" +
            "未就诊理由：\n" +
            "11：当前时间正在忙，无法接诊  \n" +
            "12：患者计划有变，提出取消\n" +
            "13：其他")
    private Integer failReasonType;

    @ApiModelProperty(value = "失败原因")
    private String failReasonContent;

    @ApiModelProperty(value = "业务id")
    private String businessSourceId;

    /**
     *  true  已填写  false 未填写
     */
    @ApiModelProperty(value = "true  已填写  false 未填写")
    private Boolean registerFlag;

//    @ApiModelProperty(value = "用药周期 min  可能为空")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private Date medicationCycleMin;
//
//    @ApiModelProperty(value = "用药周期 max  可能为空")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private Date medicationCycleMax;

//    @ApiModelProperty(value = "业务源类型：0-线下挂号预约，1-线下门诊病历，2-线上处方")
//    private Integer businessSourceType;

//    @ApiModelProperty(value = "复诊日期")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private Date revisitRemindDate;

    @ApiModelProperty(value = "pid二维码url")
    private String pidQrcodeUrl;
    /**
     * 就诊序号
     */
    @ApiModelProperty(value = "就诊序号")
    private String reserveNum;
    /**
     * 就诊地址
     */
    @ApiModelProperty(value = "就诊地址")
    private String reserveAdress;

    /**
     * 取号密码/凭证号
     */
    @ApiModelProperty(value = "取号密码/凭证号")
    private String accessCipher;
    /**
     * 医院患者ID
     */
    @ApiModelProperty(value = "医院患者ID")
    private String hospitalPatientId;
    @ApiModelProperty("黑名单内容")
    private String blacklistContent;
    @ApiModelProperty("就诊须知")
    private String medicalNotice;
    @ApiModelProperty("预约挂号时间拼接")
    private String appointReserveStr;
    @ApiModelProperty("时间段")
    private String visitTimeSlot;
    @ApiModelProperty("分院")
    private String branchHospital;

}
