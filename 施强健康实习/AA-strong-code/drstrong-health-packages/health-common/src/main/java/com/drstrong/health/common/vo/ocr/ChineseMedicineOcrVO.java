package com.drstrong.health.common.vo.ocr;

import com.drstrong.health.common.vo.ChineseMedicineVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ChineseMedicineOcrVO {

    @ApiModelProperty("全部中药材列表")
    private List<ChineseMedicineVO> commonChineseMedicineList;

}
