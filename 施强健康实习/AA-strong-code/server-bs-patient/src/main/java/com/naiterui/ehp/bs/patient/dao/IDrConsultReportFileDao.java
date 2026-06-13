package com.naiterui.ehp.bs.patient.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.DrConsultReportFile;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IDrConsultReportFileDao extends IEntityDao<DrConsultReportFile,Long> {

    List<DrConsultReportFile> findAllByReportId(Long reportId);

}
