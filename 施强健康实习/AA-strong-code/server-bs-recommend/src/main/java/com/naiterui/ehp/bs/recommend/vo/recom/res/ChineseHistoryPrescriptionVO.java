package com.naiterui.ehp.bs.recommend.vo.recom.res;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 中药历史处方VO
 */
@Data
public class ChineseHistoryPrescriptionVO implements Serializable {
    private static final long serialVersionUID = 2667706472317328795L;
    @ApiModelProperty(value = "推荐处方ID")
    private Long id;
    @ApiModelProperty(value = "推荐处方名称")
    private String name;
    @ApiModelProperty(value = "诊断")
    private List<Diagnosis> diagnoses;
    @ApiModelProperty(value = "推荐处方总金额")
    private String totalAmount;
    @ApiModelProperty(value = "药品列表")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "历史处方时间（格式yyyy/MM/dd HH:mm）")
    private String timeDate;
    @ApiModelProperty(value = "来源 1：平台 ， 2：医生")
    private String prescriptionSource;
    @ApiModelProperty(value = "医生名称")
    private String doctorName;
    @ApiModelProperty(value = "医院名称")
    private String hospitalName;
    @ApiModelProperty(value = "职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private String title;
    @ApiModelProperty(value = "使用次数")
    private Integer frequency;
    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;
    @ApiModelProperty(value = "推荐来源Id")
    private Long originRecom;
}
