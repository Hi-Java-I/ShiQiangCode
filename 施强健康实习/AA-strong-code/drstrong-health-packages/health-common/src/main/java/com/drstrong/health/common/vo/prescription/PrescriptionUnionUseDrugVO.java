package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/19 11:10
 * @ClassName: PrescriptionUnionUseDrugVO
 * @Description : 协定方联合用药VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PrescriptionUnionUseDrugVO {

    @ApiModelProperty("互联网医院ID")
    private Integer agencyId;

    @ApiModelProperty("联合用药信息")
    private List<UnionUseDrugVO> unionUseDrugVOList;

}
