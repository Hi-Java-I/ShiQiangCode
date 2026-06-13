package com.naiterui.ehp.bs.patient.prodocl;

import com.naiterui.ehp.bs.patient.vo.index.RecordIndexVo;

public class PatienCaseDTO {
    /** 添加或者删除操作 */
    public static final int ADD_OR_UPDATE = 0;
    /** 删除操作 */
    public static final int DEL = 1;

    public RecordIndexVo recordIndex;

    public Integer type;

    public RecordIndexVo getRecordIndex() {
        return recordIndex;
    }

    public void setRecordIndex(RecordIndexVo recordIndex) {
        this.recordIndex = recordIndex;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

}
