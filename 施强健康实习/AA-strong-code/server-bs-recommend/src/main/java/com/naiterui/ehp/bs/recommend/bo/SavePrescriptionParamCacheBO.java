package com.naiterui.ehp.bs.recommend.bo;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SavePrescriptionParamCacheBO implements Serializable {

    private static final long serialVersionUID = -3309151044856252751L;

    @ApiModelProperty("处方类型1：西药 2：中药")
    private Integer recommendType;

    @ApiModelProperty("西药开方参数")
    private RecomParamVO recomParamVO;

    @ApiModelProperty("中药开方参数")
    private ChineseMedicinePrescriptionAddVO chineseMedicinePrescriptionAddVO;

}
