package com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.service;

import com.drstrong.health.finance.model.request.DoctorIncomeSearchRequest;
import com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.model.SunshineIncomeDetailExcel;

import java.util.List;

public interface ISunshineIncomeService {

    List<SunshineIncomeDetailExcel> searchIncomeDetail(DoctorIncomeSearchRequest request);
}
