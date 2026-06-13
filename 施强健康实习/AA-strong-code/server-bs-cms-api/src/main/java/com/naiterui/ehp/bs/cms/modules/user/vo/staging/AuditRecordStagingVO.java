package com.naiterui.ehp.bs.cms.modules.user.vo.staging;

import lombok.Data;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/13
 */
@Data
public class AuditRecordStagingVO {

    private DoctorVO doctorVO;

    private DoctorAuthVO doctorAuthVO;

    private DrRecordInfoVO record;

    private List<String> dataList;

}
