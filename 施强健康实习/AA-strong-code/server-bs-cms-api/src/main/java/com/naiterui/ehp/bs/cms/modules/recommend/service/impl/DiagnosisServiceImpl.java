package com.naiterui.ehp.bs.cms.modules.recommend.service.impl;

import com.alibaba.excel.EasyExcel;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.DiagnosisMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.IntelligenceRecomMapper;
import com.naiterui.ehp.bs.cms.modules.recommend.request.DiagnosisRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.request.IntelligenceRecomRequest;
import com.naiterui.ehp.bs.cms.modules.recommend.service.IDiagnosisService;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.IntelligenceRecomExcelVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.IntelligenceRecomVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DiagnosisServiceImpl implements IDiagnosisService {

    @Autowired
    private DiagnosisMapper diagnosisMapper;

    @Autowired
    private IntelligenceRecomMapper intelligenceRecomMapper;

    @Override
    public List<DiagnosisRecomVO> getDiagnosisListByRecomType(DiagnosisRequest request) {
        List<DiagnosisRecomVO> reList = new ArrayList<>();
        if (Objects.equals(request.getRecomType(), DiagnosisConstant.RECOM_TYPE_DR)) {
            reList = diagnosisMapper.getDrDiagnosisList(request.getSearchKey(), Diagnosis.WESTERN_LAST_DATA_VERSION);
        } else if (Objects.equals(request.getRecomType(), DiagnosisConstant.RECOM_TYPE_CN)) {
            reList = diagnosisMapper.getCnDiagnosisList(request.getSearchKey());
        }
        return reList;
    }

    @Override
    public List<IntelligenceRecomVO> queryIntelligenceRecomList(IntelligenceRecomRequest request) {
        List<IntelligenceRecomVO> reList = diagnosisMapper.queryRecomInfoByDiagnosisIds(request);
        if (!reList.isEmpty()) {
            Set<Long> recomIds = reList.stream().map(IntelligenceRecomVO::getRecomId).collect(Collectors.toSet());
            request.setRecomIdList(recomIds);
            List<IntelligenceRecomVO> recomInfoList = intelligenceRecomMapper.queryIntelligenceRecomList(request);
            reList = copyRecomInfo(recomInfoList, reList);
            dataListSalesDeal(reList);
            reList.sort(Comparator.comparing(IntelligenceRecomVO::getDiagnosisId).reversed().thenComparing(IntelligenceRecomVO::getRecomId));
            //处理汇总数据
            reList = summaryData(reList);
        }
        return reList;
    }

    @Override
    public void exportntelligenceRecomList(IntelligenceRecomRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) throws IOException, BusinessException {
        httpResponse.setContentType("application/vnd.ms-excel");
        httpResponse.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("智能处方分析列表", "UTF-8");
        httpResponse.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<IntelligenceRecomVO> reList = diagnosisMapper.queryRecomInfoByDiagnosisIds(request);
        if (!reList.isEmpty()) {
            Set<Long> recomIds = reList.stream().map(IntelligenceRecomVO::getRecomId).collect(Collectors.toSet());
            request.setRecomIdList(recomIds);
            List<IntelligenceRecomVO> recomInfoList = intelligenceRecomMapper.queryIntelligenceRecomList(request);
            reList = copyRecomInfo(recomInfoList, reList);
            dataListSalesDeal(reList);
            reList.sort(Comparator.comparing(IntelligenceRecomVO::getDiagnosisId).reversed().thenComparing(IntelligenceRecomVO::getRecomId));
            //处理汇总数据
            reList = summaryData(reList);
            EasyExcel.write(httpResponse.getOutputStream(), IntelligenceRecomExcelVO.class).sheet("智能处方分析列表").doWrite(reList);
        } else {
            throw new BusinessException("数据为空，无法导出");
        }
    }

    private List<IntelligenceRecomVO> copyRecomInfo(List<IntelligenceRecomVO> source, List<IntelligenceRecomVO> target) {
        target = target.stream().map(m -> {
            m.setRecomNum(DiagnosisConstant.DEFAULT_NUM);
            m.setRecomUnmodifyNum(DiagnosisConstant.DEFAULT_NUM);
            m.setRecomModifyNum(DiagnosisConstant.DEFAULT_NUM);
            m.setRecomBuyNum(DiagnosisConstant.DEFAULT_NUM);
            m.setRecomBuyUnmodifyNum(DiagnosisConstant.DEFAULT_NUM);
            m.setRecomBuyModifyNum(DiagnosisConstant.DEFAULT_NUM);
            m.setRecomSale(DiagnosisConstant.ZERO);
            m.setRecomUnmodifySale(DiagnosisConstant.ZERO);
            m.setRecomModifySale(DiagnosisConstant.ZERO);
            m.setRecomBuySale(DiagnosisConstant.ZERO);
            m.setRecomBuyUnmodifySale(DiagnosisConstant.ZERO);
            m.setRecomBuyModifySale(DiagnosisConstant.ZERO);
            source.stream().filter(m2 -> Objects.equals(m.getRecomId(), m2.getRecomId())).forEach(s -> {
                m.setRecomNum(s.getRecomNum());
                m.setRecomUnmodifyNum(s.getRecomUnmodifyNum());
                m.setRecomModifyNum(s.getRecomModifyNum());
                m.setRecomBuyNum(s.getRecomBuyNum());
                m.setRecomBuyUnmodifyNum(s.getRecomBuyUnmodifyNum());
                m.setRecomBuyModifyNum(s.getRecomBuyModifyNum());
                m.setRecomSale(s.getRecomSale());
                m.setRecomUnmodifySale(s.getRecomUnmodifySale());
                m.setRecomModifySale(s.getRecomModifySale());
                m.setRecomBuySale(s.getRecomBuySale());
                m.setRecomBuyUnmodifySale(s.getRecomBuyUnmodifySale());
                m.setRecomBuyModifySale(s.getRecomBuyModifySale());
            });
            return m;
        }).collect(Collectors.toList());
        return target;
    }

    private void dataListSalesDeal(List<IntelligenceRecomVO> reList) {
        reList.forEach(l -> {
            l.setRecomName(l.getRecomName() + "(" + l.getRecomId() + ")");
            l.setRecomSale(l.getRecomSale().divide(DiagnosisConstant.DIVIDE_NUM, DiagnosisConstant.SCALE_TWO, RoundingMode.HALF_UP));
            l.setRecomUnmodifySale(l.getRecomUnmodifySale().divide(DiagnosisConstant.DIVIDE_NUM, DiagnosisConstant.SCALE_TWO, RoundingMode.HALF_UP));
            l.setRecomModifySale(l.getRecomModifySale().divide(DiagnosisConstant.DIVIDE_NUM, DiagnosisConstant.SCALE_TWO, RoundingMode.HALF_UP));
            l.setRecomBuySale(l.getRecomBuySale().divide(DiagnosisConstant.DIVIDE_NUM, DiagnosisConstant.SCALE_TWO, RoundingMode.HALF_UP));
            l.setRecomBuyUnmodifySale(l.getRecomBuyUnmodifySale().divide(DiagnosisConstant.DIVIDE_NUM, DiagnosisConstant.SCALE_TWO, RoundingMode.HALF_UP));
            l.setRecomBuyModifySale(l.getRecomBuyModifySale().divide(DiagnosisConstant.DIVIDE_NUM, DiagnosisConstant.SCALE_TWO, RoundingMode.HALF_UP));
        });
    }

    private List<IntelligenceRecomVO> summaryData(List<IntelligenceRecomVO> reList) {
        IntelligenceRecomVO vo = new IntelligenceRecomVO();
        vo.setDiagnosisName("总计");
        if(CollectionUtils.isEmpty(reList)){
            vo.setRecomNum(DiagnosisConstant.DEFAULT_NUM);
            vo.setRecomUnmodifyNum(DiagnosisConstant.DEFAULT_NUM);
            vo.setRecomModifyNum(DiagnosisConstant.DEFAULT_NUM);
            vo.setRecomBuyNum(DiagnosisConstant.DEFAULT_NUM);
            vo.setRecomBuyUnmodifyNum(DiagnosisConstant.DEFAULT_NUM);
            vo.setRecomBuyModifyNum(DiagnosisConstant.DEFAULT_NUM);
            vo.setRecomSale(DiagnosisConstant.ZERO);
            vo.setRecomUnmodifySale(DiagnosisConstant.ZERO);
            vo.setRecomModifySale(DiagnosisConstant.ZERO);
            vo.setRecomBuySale(DiagnosisConstant.ZERO);
            vo.setRecomBuyUnmodifySale(DiagnosisConstant.ZERO);
            vo.setRecomBuyModifySale(DiagnosisConstant.ZERO);
            return Collections.singletonList(vo);
        }
        Long recomNum = DiagnosisConstant.DEFAULT_NUM;
        Long recomUnmodifyNum = DiagnosisConstant.DEFAULT_NUM;
        Long recomModifyNum = DiagnosisConstant.DEFAULT_NUM;
        Long recomBuyNum = DiagnosisConstant.DEFAULT_NUM;
        Long recomBuyUnmodifyNum = DiagnosisConstant.DEFAULT_NUM;
        Long recomBuyModifyNum = DiagnosisConstant.DEFAULT_NUM;
        BigDecimal recomSale = DiagnosisConstant.ZERO;
        BigDecimal recomUnmodifySale = DiagnosisConstant.ZERO;
        BigDecimal recomModifySale = DiagnosisConstant.ZERO;
        BigDecimal recomBuySale = DiagnosisConstant.ZERO;
        BigDecimal recomBuyUnmodifySale = DiagnosisConstant.ZERO;
        BigDecimal recomBuyModifySale = DiagnosisConstant.ZERO;
        for (IntelligenceRecomVO intelligenceRecomVo : reList) {
            recomNum += intelligenceRecomVo.getRecomNum();
            recomUnmodifyNum += intelligenceRecomVo.getRecomUnmodifyNum();
            recomModifyNum += intelligenceRecomVo.getRecomModifyNum();
            recomBuyNum += intelligenceRecomVo.getRecomBuyNum();
            recomBuyUnmodifyNum += intelligenceRecomVo.getRecomBuyUnmodifyNum();
            recomBuyModifyNum += intelligenceRecomVo.getRecomBuyModifyNum();
            recomSale = recomSale.add(intelligenceRecomVo.getRecomSale());
            recomUnmodifySale = recomUnmodifySale.add(intelligenceRecomVo.getRecomUnmodifySale());
            recomModifySale = recomModifySale.add(intelligenceRecomVo.getRecomModifySale());
            recomBuySale = recomBuySale.add(intelligenceRecomVo.getRecomBuySale());
            recomBuyUnmodifySale = recomBuyUnmodifySale.add(intelligenceRecomVo.getRecomBuyUnmodifySale());
            recomBuyModifySale = recomBuyModifySale.add(intelligenceRecomVo.getRecomBuyModifySale());
        }
        vo.setRecomNum(recomNum);
        vo.setRecomUnmodifyNum(recomUnmodifyNum);
        vo.setRecomModifyNum(recomModifyNum);
        vo.setRecomBuyNum(recomBuyNum);
        vo.setRecomBuyUnmodifyNum(recomBuyUnmodifyNum);
        vo.setRecomBuyModifyNum(recomBuyModifyNum);
        vo.setRecomSale(recomSale);
        vo.setRecomUnmodifySale(recomUnmodifySale);
        vo.setRecomModifySale(recomModifySale);
        vo.setRecomBuySale(recomBuySale);
        vo.setRecomBuyUnmodifySale(recomBuyUnmodifySale);
        vo.setRecomBuyModifySale(recomBuyModifySale);
        List<IntelligenceRecomVO> newList = new ArrayList<>(reList.size() + 1);
        newList.add(vo);
        newList.addAll(reList);
        return newList;
    }

}
