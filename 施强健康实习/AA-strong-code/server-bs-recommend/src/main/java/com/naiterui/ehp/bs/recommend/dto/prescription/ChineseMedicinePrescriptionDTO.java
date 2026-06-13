package com.naiterui.ehp.bs.recommend.dto.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.param.RecommendCureParamVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhangzhenwu
 */
@ApiModel(value = "保存中医处方/协定方DTO")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseMedicinePrescriptionDTO implements Serializable {

    private static final long serialVersionUID = 8296234515122643809L;

    @ApiModelProperty(value = "医生ID")
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

    @ApiModelProperty(value = "处方命名")
    private String name;

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "处方业务类型 1:协定方 2:常用方 3:健康辅助方 4:推荐处方")
    private Integer prescriptionBusinessType;

    @ApiModelProperty(value = "诊断")
    @NotEmpty(message = "诊断不能为空")
    private List<Diagnosis> diagnoses;

    @ApiModelProperty(value = "药品详情")
    @NotEmpty(message = "药品详情不能为空")
    private List<MedicineDetail> medicineDetails;

    @ApiModelProperty(value = "小计")
    @NotNull(message = "小计不能为空")
    private Summation summation;

    @ApiModelProperty(value = "用法用量")
    @NotNull(message = "用法用量不能为空")
    private Usage usage;

    @ApiModelProperty(value = "服用禁忌")
    @NotBlank(message = "服用禁忌不能为空")
    private String taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty(value = "复诊提醒")
    private Integer consultReminder;

    @ApiModelProperty(value = "患者ID", required = true)
    @NotNull(message = "患者ID不能为空")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名", required = true)
    private String patientName;

    @ApiModelProperty(value = "患者年龄", required = true)
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    @ApiModelProperty(value = "患者性别", required = true)
    private Integer patientGender;

    @ApiModelProperty(value = "请求时间戳,用于避免重发", required = true)
    @NotNull(message = "请求时间戳不能为空")
    private Long timestamp;

    @ApiModelProperty(value = "续方来源")
    private Long originRecom;

    @ApiModelProperty(value = "处方来源：1推荐方 2常用方 3历史处方 4新建处方 5续方处方")
    private Integer recomSource;

    @ApiModelProperty(value = "处方ID")
    private Long prescriptionId;

    @ApiModelProperty(value = "是否预约挂号：1是，0否")
    private Integer isRegister;

    /**
     * 用户中心的医生用户id
     */
    @ApiModelProperty(value = "用户中心的医生用户id")
    private Long ucDoctorId;

    /**
     *
     */
    @ApiModelProperty(value = "用户中心的患者用户id")
    private Long ucPatientId;

    @ApiModelProperty(value = "症状描述")
    private String mainComplaint;

    @ApiModelProperty(value = "药房备注")
    private String pharmacyRemark;

    @ApiModelProperty(value = "医生用药声明")
    @Length(max = 50, message = "用药声明超过长度限制")
    private String useMedicineStatement;

    /**
     * 是否需要校验相反药材
     */
    private Boolean chineseMedicineConflictFlag;

    /**
     * 是否需要保存用药声明
     */
    private Boolean needSaveUseMedicineStatement;

    /**
     * 医生名称
     */
    private String doctorName;

}
