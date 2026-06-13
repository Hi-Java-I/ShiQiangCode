package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bs.patient.prodocl.MPatientDocument;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;

/**
 * <患者档案业务接口>

 * @version 2015年7月20日 上午11:39:10 by Amber
 */
public interface IPatientDocumentService {

    /**
     * <保存档案>
     * @param patientId 患者id
     * @param document 档案
     * @return void <返回值描述>
     * @History 2015年7月20日 下午1:33:05 by Amber
     */
    MPatientDocument saveDocument(Long patientId, MPatientDocument document) throws PatientBusinessException;

    /**
     * <获取患者档案详情>
     * @param patientId 患者id
     * @return PatientDocument <返回值描述>
     * @History 2015年7月20日 下午1:34:06 by Amber
     */
    MPatientDocument getDocument(Long patientId) throws PatientBusinessException;
}
