package com.naiterui.ehp.bs.cms.modules.report.vo.secretRegular;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/5/5
 * @Description:
 */
@Data
public class SecretBussinessDoctorVO extends SecretDoctorInfoVO {
    private static final long serialVersionUID = -7846027504196255597L;
    
    @Excel(name = "大区")
    private String egion;
    @Excel(name = "代表", orderNum = "1")
    private String businessName;
}