package com.naiterui.ehp.bs.recommend.gb21;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@AllArgsConstructor
public class GB21ChineseDiagnosis {

    private String gb95DiagnosisCode;
    private String gb95DiagnosisName;
    private String gb21DiagnosisCode;
    private String gb21DiagnosisName;
    private String gb21Alias;
    private String gb21DiagnosisCodeTwo;
    private String gb21DiagnosisNameTwo;
    private String gb21AliasTwo;
    private String remark;
    private String ifExist;
}
