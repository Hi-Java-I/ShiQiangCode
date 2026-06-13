package com.naiterui.ehp.bs.patient.prodocl.resverse;

import java.io.Serializable;
import java.util.List;

public class SynReserveBase implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 5975234196230856125L;

    private Long doctorId;

    private List<SynReserveInfo> reserveInfo;

    private Long version;

    public Long getDoctorId() {
        return this.doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public List<SynReserveInfo> getReserveInfo() {
        return this.reserveInfo;
    }

    public void setReserveInfo(List<SynReserveInfo> reserveInfo) {
        this.reserveInfo = reserveInfo;
    }

    public Long getVersion() {
        return this.version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

}
