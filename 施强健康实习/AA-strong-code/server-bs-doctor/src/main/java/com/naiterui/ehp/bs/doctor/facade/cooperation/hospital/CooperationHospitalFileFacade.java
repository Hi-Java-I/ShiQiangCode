package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

/**
 * @author zws
 * 合作医院文件
 */
public interface CooperationHospitalFileFacade {

    String uploadPdfFileByHtml(String html, Long hospitalId);

    String uploadPdfFileByDefaultHtml(Long hospitalId, String hospitalName);

    String getAllPath(String path);

    String getOfficialAccountDocking();
}
