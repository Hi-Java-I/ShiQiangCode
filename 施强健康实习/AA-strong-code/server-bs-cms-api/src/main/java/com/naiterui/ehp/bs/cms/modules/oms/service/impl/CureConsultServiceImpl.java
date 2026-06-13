package com.naiterui.ehp.bs.cms.modules.oms.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.ConsultSourceEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.enums.AgencyEnum;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.handle.PatientProfileHandler;
import com.naiterui.ehp.bs.cms.modules.oms.dto.ConsultQueryDTO;
import com.naiterui.ehp.bs.cms.modules.oms.entity.CureConsult;
import com.naiterui.ehp.bs.cms.modules.oms.enums.CreatorTypeEnum;
import com.naiterui.ehp.bs.cms.modules.oms.mapper.CureConsultMapper;
import com.naiterui.ehp.bs.cms.modules.oms.service.ICureConsultService;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ConsultExcelVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ConsultListVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CureConsultServiceImpl extends ServiceImpl<CureConsultMapper, CureConsult> implements ICureConsultService {

    @Autowired
    private PatientProfileHandler patientProfileHandler;

    private static Map<Integer, String> consultStatusMap = new HashMap<>();
    /**
     * 支付状态：1待支付，2已支付，3支付失败，4支付中，5订单已关闭，6退款
     */
    private final String[] PAY_STATUS_STR = new String[]{ "", "待支付", "已支付", "支付失败", "支付中", "订单已关闭", "退款"};

    private final String[] CHANNEL_TYPE_STR = new String[]{"", "微信", "宁波银行", "支付宝", "支付宝"};

    static {
        /**
         * 待支付：0待支付
         * 待接诊：5待接诊
         * 已拒诊：22医生拒诊
         * 进行中：1进行中
         * 已结束：2问诊自动结束、21医生主动关闭
         * 已取消：4医生手动取消、3超时自动取消、23医生超时未接诊
         */
        consultStatusMap.put(0, "待支付");
        consultStatusMap.put(1, "进行中");
        consultStatusMap.put(2, "已结束");
        consultStatusMap.put(21, "已结束");
        consultStatusMap.put(22, "已拒诊");
        consultStatusMap.put(23, "已取消");
        consultStatusMap.put(3, "已取消");
        consultStatusMap.put(4, "已取消");
        consultStatusMap.put(5, "待接诊");
    }
    @Autowired
    CureConsultMapper consultMapper;

    @Override
    public PageResult<ConsultListVO> pageConsult(Integer current, Integer size, ConsultQueryDTO queryDTO) {
        // 处理时间参数
        handleTimeParams(queryDTO);

        // 处理就诊人 搜索  这里直接在xml中处理
        IPage<ConsultListVO> iPage = consultMapper.pageConsult(new Page<>(current, size), queryDTO);
        List<ConsultListVO> records = iPage.getRecords();
        for (ConsultListVO consultListVO : records) {
            Integer consultStatus = consultListVO.getOrderStatus();
            consultListVO.setOrderStatusDesc(consultStatusMap.getOrDefault(consultStatus, ""));
            // 已取消
            if (consultStatus == 3 || consultStatus == 4 || consultStatus == 23) {
                consultListVO.setOrderStatus(51);
            }
            // 已结束
            if (consultStatus == 21 || consultStatus == 22 ) {
                consultListVO.setOrderStatus(50);
            }

            if (AgencyEnum.isHaiNan(consultListVO.getAgencyId())){
                consultListVO.setNetHospitalName("海南施强互联网医院");
            }else {
                consultListVO.setNetHospitalName("桐庐施强互联网医院");
            }
            consultListVO.setConsultSourceString(ConsultSourceEnum.getCmsDescByValue(consultListVO.getConsultSource()));
            consultListVO.setCreatorTypeString(CreatorTypeEnum.getStatusById(consultListVO.getCreatorType()));
            BigDecimal shouldPayAmount = consultListVO.getShouldPayAmount();
            if (shouldPayAmount != null) {
                consultListVO.setShouldPayAmount(shouldPayAmount.divide(new BigDecimal(100),2, BigDecimal.ROUND_HALF_UP));
            }
            BigDecimal discountAmount = consultListVO.getDiscountAmount();
            if (discountAmount != null) {
                consultListVO.setDiscountAmount(discountAmount.divide(new BigDecimal(100),2, BigDecimal.ROUND_HALF_UP));
            }
            //免费问诊 诊费调0
            if(consultListVO.getFree()==0){
                consultListVO.setShouldPayAmount(BigDecimal.ZERO);
            }
        }

        // 处理就诊人  列表
        List<Long> ucPatientIds = records.stream().map(ConsultListVO::getUcPatientId).distinct().collect(Collectors.toList());
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileHandler.listPatientProfileCommonBatch(null, ucPatientIds);
        records.forEach(s -> {
            s.setPatientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS));
            if (s.getPatientProfileCommonVO() != null) {
                s.setPatientProfileName(s.getPatientProfileCommonVO().getPatientProfileName());
            }
        });

        return new PageResult<>(records, (int) iPage.getTotal(), size, current);
    }

    @Override
    public void exportExcelConsult(NewPageParamsVO pageParamsVO, ConsultQueryDTO queryDTO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException {
        // size为-1表示不分页
        PageResult<ConsultListVO> pageResult = pageConsult(1, -1, queryDTO);
        List<ConsultListVO> consultList = Optional.ofNullable(pageResult).map(PageResult::getList).orElse(Collections.emptyList());
        List<ConsultExcelVO> resultList = consultList.stream().map(consultListVO -> {
            ConsultExcelVO consultExcelVO = new ConsultExcelVO();
            BeanUtils.copyProperties(consultListVO, consultExcelVO);
            consultExcelVO.setStatusStr(consultListVO.getOrderStatusDesc());
            consultExcelVO.setPayStatusStr(PAY_STATUS_STR[consultListVO.getPayStatus()==null ? 0 : consultListVO.getPayStatus()]);
            // 优惠金额显示负数
            BigDecimal discount = BigDecimal.ZERO;
            if (consultListVO.getDiscountAmount() != null) {
                discount = consultListVO.getDiscountAmount().multiply(BigDecimal.valueOf(-1));
            }
            consultExcelVO.setDiscountAmount(discount);

            // 实付金额
            BigDecimal real = BigDecimal.ZERO;
            if (consultListVO.getShouldPayAmount() != null) {
                real = consultListVO.getShouldPayAmount().add(discount);
            }
            consultExcelVO.setRealPayAmount(real);
            return consultExcelVO;
        }).collect(Collectors.toList());

        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("问诊记录", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), ConsultExcelVO.class).sheet("问诊记录").doWrite(resultList);
    }

    @Override
    public ConsultListVO detailMyConsults(Long id) {
        ConsultListVO consultListVO = consultMapper.detailMyConsults(id);
        Integer consultStatus = consultListVO.getOrderStatus();
        consultListVO.setOrderStatusDesc(consultStatusMap.getOrDefault(consultStatus, ""));
        // 已取消
        if (consultStatus == 3 || consultStatus == 4 || consultStatus == 23) {
            consultListVO.setOrderStatus(51);
        }
        // 已结束
        if (consultStatus == 21 || consultStatus == 22 ) {
            consultListVO.setOrderStatus(50);
        }
        // 进行中的问诊置空问诊结束时间
        if(consultStatus==0||consultStatus==1||consultStatus==5){
            consultListVO.setEndTIme(null);
        }

        if (AgencyEnum.isHaiNan(consultListVO.getAgencyId())){
            consultListVO.setNetHospitalName("海南施强互联网医院");
        }else {
            consultListVO.setNetHospitalName("桐庐施强互联网医院");
        }
        consultListVO.setConsultSourceString(ConsultSourceEnum.getCmsDescByValue(consultListVO.getConsultSource()));
        consultListVO.setCreatorTypeString(CreatorTypeEnum.getStatusById(consultListVO.getCreatorType()));
        if(consultListVO.getChannelType()!=null){
            consultListVO.setChannelType(CHANNEL_TYPE_STR[Integer.valueOf(consultListVO.getChannelType())]);
        }
        BigDecimal shouldPayAmount = consultListVO.getShouldPayAmount();
        if (shouldPayAmount != null) {
            consultListVO.setShouldPayAmount(shouldPayAmount.divide(new BigDecimal(100),2, BigDecimal.ROUND_HALF_UP));
        }
        BigDecimal discountAmount = consultListVO.getDiscountAmount();
        if (discountAmount != null) {
            consultListVO.setDiscountAmount(discountAmount.divide(new BigDecimal(100),2, BigDecimal.ROUND_HALF_UP));
        }

        // 处理就诊人  详情
        consultListVO.setPatientProfileCommonVO(patientProfileHandler.selectAndGetPatientProfileCommonVO(consultListVO.getUcPatientId(), consultListVO.getPatientProfileId(), null));
        return consultListVO;
    }

    /**
     * 处理时间参数
     *
     * @param queryDTO 查询dto
     */
    private void handleTimeParams(ConsultQueryDTO queryDTO) {
        String defaultBeginTime = "2019-01-01 00:00:00";
        String defaultEndTime = "2099-01-01 00:00:00";
        String beginTimeSuffix = " 00:00:00";
        String endTimeSuffix = " 23:59:59";
        String createdStartTime = queryDTO.getCreatedStartTime();
        String createdEndTime = queryDTO.getCreatedEndTime();
        String payStartTime = queryDTO.getPayStartTime();
        String payEndTime = queryDTO.getPayEndTime();

        String refundStartTime = queryDTO.getRefundStartTime();
        String refundEndTime = queryDTO.getRefundEndTime();

        if (!StringUtils.isBlank(createdStartTime)) {
            queryDTO.setCreatedStartTime(createdStartTime + beginTimeSuffix);
        }else {
            queryDTO.setCreatedStartTime(defaultBeginTime);
        }
        if (!StringUtils.isBlank(createdEndTime)) {
            queryDTO.setCreatedEndTime(createdEndTime + endTimeSuffix);
        }else {
            queryDTO.setCreatedEndTime(defaultEndTime);
        }
        if (!StringUtils.isBlank(payStartTime)) {
            queryDTO.setPayStartTime(payStartTime + beginTimeSuffix);
        }else {
            queryDTO.setPayStartTime(defaultBeginTime);
        }
        if (!StringUtils.isBlank(payEndTime)) {
            queryDTO.setPayEndTime(payEndTime + endTimeSuffix);
        }else {
            queryDTO.setPayEndTime(defaultEndTime);
        }

        if (!StringUtils.isBlank(refundStartTime)) {
            queryDTO.setRefundStartTime(refundStartTime + beginTimeSuffix);
        }else {
            queryDTO.setRefundStartTime(defaultBeginTime);
        }
        if (!StringUtils.isBlank(refundEndTime)) {
            queryDTO.setRefundEndTime(refundEndTime + endTimeSuffix);
        }else {
            queryDTO.setRefundEndTime(defaultEndTime);
        }

        if (!StringUtils.isBlank(createdStartTime) || !StringUtils.isBlank(createdEndTime)) {
            queryDTO.setCreateTimeNotNUllFlag("yes");
        }
        if (!StringUtils.isBlank(payStartTime) || !StringUtils.isBlank(payEndTime)) {
            queryDTO.setPayTimeNotNUllFlag("yes");
        }
        if (!StringUtils.isBlank(refundStartTime) || !StringUtils.isBlank(refundEndTime)) {
            queryDTO.setRefundTimeNotNUllFlag("yes");
        }
    }
}
