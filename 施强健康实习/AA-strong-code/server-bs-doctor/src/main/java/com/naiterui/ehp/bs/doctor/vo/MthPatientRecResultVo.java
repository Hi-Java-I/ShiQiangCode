package com.naiterui.ehp.bs.doctor.vo;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description 按照月份返回患者病历档案的结果

 * @version 2015年9月10日 上午11:51:39 by chenlin
 */
public class MthPatientRecResultVo {

    // 每日患者病历档案
    private List<MthPatientRecordVo> monthRecods = new ArrayList<>();

    public List<MthPatientRecordVo> getMonthRecods() {
        return this.monthRecods;
    }

    public void setMonthRecods(List<MthPatientRecordVo> monthRecods) {
        this.monthRecods = monthRecods;
    }

}
