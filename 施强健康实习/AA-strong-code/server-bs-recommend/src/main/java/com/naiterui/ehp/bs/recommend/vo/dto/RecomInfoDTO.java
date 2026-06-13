/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo.dto;

import java.util.List;

import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;

import lombok.Builder;
import lombok.Data;

/**
 * 推荐处方信息VO
 * @author guoyongxiang
 * @since 2.9.0
 */
@Builder
@Data
public class RecomInfoDTO {

    /** 推荐信息 */
    private DrMedicationRecomInfo recomInfo;

    /** 签署单号列表 */
    private List<String> eSignSerial;

    /**
     * 电子签名-签署页链接
     */
    private String eSignLink;

}
