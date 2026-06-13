package com.naiterui.ehp.bs.doctor.request.cooperation.hospital;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class SearchDoctorInfoRequest implements Serializable {

    @NotNull(message = "区域id不能为空")
    private Long areaId;

    @NotNull(message = "医院id不能为空")
    private Long hospitalId;

    /**
     * 科室id
     */
    private Long departmentId;

    /**
     * 搜索关键字
     */
    private String searchDoctorKeyWord;
}
