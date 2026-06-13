package com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.strong.common.base.Page;
import com.drstrong.health.finance.model.request.DoctorIncomeSearchRequest;
import com.drstrong.health.finance.model.response.DoctorSunshineIncomeResponse;
import com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.model.SunshineIncomeDetailExcel;
import com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.remote.FinanceRemoteApiPlus;
import com.naiterui.ehp.bs.cms.modules.doctor.sunshineIncome.service.ISunshineIncomeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SunshineIncomeServiceImpl implements ISunshineIncomeService {

    @Resource
    private FinanceRemoteApiPlus financeRemoteApiPlus;

    @Override
    public List<SunshineIncomeDetailExcel> searchIncomeDetail(DoctorIncomeSearchRequest request) {
        //全部数据
        request.setPageSize(-1);
        Page<DoctorSunshineIncomeResponse> page = financeRemoteApiPlus.searchIncomeDetail(request);
        List<SunshineIncomeDetailExcel> detailExcels = new ArrayList<>();
        if (CollUtil.isNotEmpty(page.getDataList())) {
            page.getDataList().forEach(s -> {
                SunshineIncomeDetailExcel incomeDetailExcels = BeanUtil.copyProperties(s, SunshineIncomeDetailExcel.class);
                if (CollUtil.isNotEmpty(s.getCardNames())) {
                    incomeDetailExcels.setCardName(s.getCardNames().stream().collect(Collectors.joining("、")));
                }
                if (CollUtil.isNotEmpty(s.getPayTimes())) {
                    incomeDetailExcels.setPayTime(s.getPayTimes().stream().map(LocalDate::toString).collect(Collectors.joining("、")));
                }
                detailExcels.add(incomeDetailExcels);
            });
            return detailExcels;
        }
        return Collections.emptyList();
    }
}
