package com.drstrong.health.common.request.bd;

import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.recom.DiagnosisDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BdSupplementMedicalRecordDTO extends OfflineMedicalRecordVO{

    @ApiModelProperty("是否修改复诊日 0-未修改 1-已修改  -1-未更新版本")
    private Integer modifyReserveDateFlag;

    @ApiModelProperty("复诊预约入口  2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录")
    private Integer reserveEntry;

    @ApiModelProperty("诊断列表")
    private List<DiagnosisDTO> diagnosisList;

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "复诊日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDate;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "是否无需复诊，默认false")
    private Boolean notNeedReserve = Boolean.FALSE;

    @ApiModelProperty("病历图片")
    private List<PatientDiseaseDTO.FileVO> imgUrlList;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("1、医生上传病历 2、医生上传临观病历 3、销售上传 4、销售临观上传 5、患者填写病情描述 6、患者上传 7、医助上传")
    private Integer source;


    @ApiModelProperty("病情描述")
    private String description;

    @ApiModelProperty("检查单文件")
    private List<PatientDiseaseDTO.FileVO> checklistFileList;

    @ApiModelProperty("图片量表发送记录id")
    private Long surveySendId;

    @ApiModelProperty("图片量表")
    private List<PatientDiseaseDTO.FileVO> surveySendAnswerList;

    @ApiModelProperty("关联预线下病历id")
    private String preOfflineCaseId;

    @ApiModelProperty("复诊预约信息")
    private CureReserveOrderVO cureReserveOrderVO;

    @ApiModelProperty("是否要完成/失效工单，默认True（对于质检场景需要的参数）")
    private Boolean completeOrInvalidWorkOrder = Boolean.TRUE;

    @ApiModelProperty("工单id，为需求跟踪设计")
    private Long requireFollowWorkOrderId;

    @ApiModelProperty("角色字段")
    private Integer role = AccountTypeEnum.ASSISTANT.getValue();

    @ApiModelProperty("BD核销人用户中心id")
    private Long bdUserUcId;
}
