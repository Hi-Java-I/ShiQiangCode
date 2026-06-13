package com.naiterui.ehp.bs.doctor.vo.record;

import cn.hutool.core.collection.CollUtil;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.doctor.vo.DoctorAuthVO;
import com.naiterui.ehp.bs.doctor.vo.DoctorVO;
import com.naiterui.ehp.bs.doctor.vo.DrRecordInfoVO;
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

    public List<String> getDataList() {
        return CollUtil.isNotEmpty(dataList) ? dataList : Lists.newArrayList();
    }
}
