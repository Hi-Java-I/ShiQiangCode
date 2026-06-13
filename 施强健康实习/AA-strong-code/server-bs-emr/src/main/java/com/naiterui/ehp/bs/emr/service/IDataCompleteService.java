package com.naiterui.ehp.bs.emr.service;

import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.emr.vo.DataCompleteVO;

import java.util.List;

public interface IDataCompleteService {
    List<DataCompleteVO> listDataCompleteLog(DataAnalyseRequest request);

    PageResult<DataCompleteVO> pageDataCompleteLog(DataAnalyseRequest request);
}
