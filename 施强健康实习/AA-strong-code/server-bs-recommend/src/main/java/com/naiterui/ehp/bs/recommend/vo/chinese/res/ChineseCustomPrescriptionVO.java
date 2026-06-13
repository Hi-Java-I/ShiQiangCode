package com.naiterui.ehp.bs.recommend.vo.chinese.res;

import com.naiterui.ehp.bs.recommend.vo.chinese.res.sub.ChineseCustomPrescriptionSubVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel(value = "中医常用方列表对象")
public class ChineseCustomPrescriptionVO implements Serializable {

    private static final long serialVersionUID = 5005256755822230801L;
    @ApiModelProperty(value = "分组名称")
    private String groupName;
    @ApiModelProperty(value = "中医常用方分组内列表")
    private List<ChineseCustomPrescriptionSubVO> prescriptions;

}
