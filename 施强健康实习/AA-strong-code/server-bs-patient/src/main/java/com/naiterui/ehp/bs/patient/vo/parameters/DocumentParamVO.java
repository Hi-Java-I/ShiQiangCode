package com.naiterui.ehp.bs.patient.vo.parameters;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 患者档案参数

 * @version 2015年6月24日 下午2:15:31 by Amber
 */
public class DocumentParamVO implements Serializable {
    public static final int DOCUMENT_PARAM_TYPE_MED = 0;
    public static final int DOCUMENT_PARAM_TYPE_PAST = 1;
    public static final int DOCUMENT_PARAM_TYPE_FAM = 2;
    public static final int DOCUMENT_PARAM_TYPE_HER = 3;
    public static final int DOCUMENT_PARAM_TYPE_WINE = 4;
    public static final int[] DOCUMENT_PARAM_TYPES = { DOCUMENT_PARAM_TYPE_MED, DOCUMENT_PARAM_TYPE_PAST, DOCUMENT_PARAM_TYPE_FAM,
            DOCUMENT_PARAM_TYPE_HER, DOCUMENT_PARAM_TYPE_WINE, };
    /**
     * <简短描述>
     */
    private static final long serialVersionUID = -5065272992698087988L;
    /**
     * 默认过敏药物
     */
    private List<ParamVO> defMedications = new ArrayList<>();
    /**
     * 默认家族病
     */
    private List<ParamVO> defFamDisease = new ArrayList<>();
    /**
     * 默认既往病
     */
    private List<ParamVO> defPastDes = new ArrayList<>();
    /**
     * 默认酒类
     */
    private List<ParamVO> defWines = new ArrayList<>();

    public List<ParamVO> getDefMedications() {
        return this.defMedications;
    }

    public void setDefMedications(List<ParamVO> defMedications) {
        this.defMedications = defMedications;
    }

    public List<ParamVO> getDefFamDisease() {
        return this.defFamDisease;
    }

    public void setDefFamDisease(List<ParamVO> defFamDisease) {
        this.defFamDisease = defFamDisease;
    }

    public List<ParamVO> getDefPastDes() {
        return this.defPastDes;
    }

    public void setDefPastDes(List<ParamVO> defPastDes) {
        this.defPastDes = defPastDes;
    }

    public List<ParamVO> getDefWines() {
        return this.defWines;
    }

    public void setDefWines(List<ParamVO> defWines) {
        this.defWines = defWines;
    }

}
