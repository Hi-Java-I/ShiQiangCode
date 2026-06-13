package com.naiterui.ehp.bs.recommend.vo;

import lombok.Data;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/12/18 10:22
 */
@Data
public class DiagnosticDrugsVO {
    private boolean diagnosticDrugsFlag;

    private boolean diagnosticDrugsTagFlag;

    /**
     * 协定方标签展示
     */
    private boolean protocolPrescriptionFlag;

}
