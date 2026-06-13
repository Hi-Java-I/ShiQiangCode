package com.naiterui.ehp.bs.cms.modules.evaluation.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.evaluation.remote.domain.dto.PennantRewardRecordSearchDTO;
import com.drstrong.health.evaluation.remote.domain.vo.PennantRewardRecordListVO;
import com.naiterui.ehp.bs.cms.modules.evaluation.entity.PennantRewardRecord;
import com.naiterui.ehp.bs.cms.modules.evaluation.mapper.PennantRewardRecordMapper;
import com.naiterui.ehp.bs.cms.modules.evaluation.service.IPennantRewardRecordService;
import com.naiterui.ehp.bs.cms.modules.evaluation.vo.PennantRewardRecordExcelVO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 赠送锦旗记录表 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2022-08-08
 */
@Service
public class PennantRewardRecordServiceImpl extends ServiceImpl<PennantRewardRecordMapper, PennantRewardRecord>
        implements IPennantRewardRecordService {

    @Autowired
    private PennantRewardRecordMapper pennantRewardRecordMapper;

    @Override
    public void exportPennantRewardRecordList(PennantRewardRecordSearchDTO dto, HttpServletRequest request, HttpServletResponse response) {
        // 查询数据 可能会非常多  没有分页  查询从库
        List<PennantRewardRecordListVO> vos = pennantRewardRecordMapper.listPennantRewardRecordWithoutPage(dto);
        AssertUtils.notTrue(CollectionUtils.isEmpty(vos), "导出数据为空，无法导出");

        // vo转成写excel的vo
        List<PennantRewardRecordExcelVO> excelVOS = vos.stream().map(this::pennantRewardRecordVOToExcelVO).collect(Collectors.toList());

        // 写入数据
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        try {
            String fileName = URLEncoder.encode("患者赠送锦旗记录", "UTF-8");
            response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
            EasyExcel.write(response.getOutputStream(), PennantRewardRecordExcelVO.class).sheet("患者赠送锦旗记录").doWrite(excelVOS);
        } catch (IOException ignored) {
        }
    }

    private PennantRewardRecordExcelVO pennantRewardRecordVOToExcelVO(PennantRewardRecordListVO vo) {
        PennantRewardRecordExcelVO excelVO = new PennantRewardRecordExcelVO();
        excelVO.setDoctorId(vo.getDoctorId());
        excelVO.setDoctorName(vo.getDoctorName());
        excelVO.setOrderNo(vo.getOrderNo());
        excelVO.setPayTime(vo.getPayTime());
        excelVO.setTradeNo(vo.getTradeNo());
        excelVO.setPennantRewardRecordId(vo.getPennantRewardRecordId());
        excelVO.setRewardName(vo.getRewardName());
        excelVO.setPennantAmountString(new BigDecimal(vo.getPennantAmount())
                .divide(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_DOWN));
        excelVO.setAgencyName(vo.getAgencyId() == 1 ? "海南互联网医院": "桐庐互联网医院");

        return excelVO;
    }
}
