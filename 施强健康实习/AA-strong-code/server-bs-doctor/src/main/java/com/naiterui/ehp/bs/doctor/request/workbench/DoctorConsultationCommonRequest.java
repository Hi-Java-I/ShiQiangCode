package com.naiterui.ehp.bs.doctor.request.workbench;

import lombok.Data;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

@Data
public class DoctorConsultationCommonRequest implements Serializable {

    /**
     * 开始日期
     */
    @NotEmpty(message = "开始日期不能为空")
    private String startDate;

    /**
     * 结束日期
     */
    @NotEmpty(message = "结束日期不能为空")
    private String endDate;

    /**
     * 部门id集合
     */
    private List<Long> deptIdList;

    /**
     * 所选择的bd用户id（之前前端参数传递的参数为ERP的userId，该参数前端不用传递）
     */
    private Long businessId;

    /**
     * 选择的ERP档案号参数
     */
    private String staffSn;

    /**
     * 当前是第几页
     */
    private Integer current;

    /**
     * 每页显示几条记录
     */
    private Integer limit;

}
