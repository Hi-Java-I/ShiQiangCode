package com.naiterui.ehp.bs.recommend.service.impl;

/**
 * @author guoyongxiang
 * @date 2019-06-24 19:51
 * @since 1.0.0
 */

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.storage.client.StorageClient;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.util.SealImageUtil;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author guoyongxiang
 * @date 2019-06-24 15:13
 * @since 1.0.0
 */
@Service
@Slf4j
public class PrescriptionFileService {

    @Autowired
    private StorageClient storageClient;

    private static final String BATH_PATH = ConfigUtil.getString("sys.static.resources.base.path");

    private static final Logger LOGGER = LoggerFactory.getLogger(PrescriptionFileService.class);

    //医院章地址
    private static final String IMG_URL = ConfigUtil.getString("img.url");

    private static final String HOSPITAL_SEAL_PATH = ConfigUtil.getString("prescription.hospital.seal.path");

    private static final int MAX_SKU_QUANTITY = 5;

    BaseFont bfChinese = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
    BaseFont bfEnglish = BaseFont.createFont(BaseFont.HELVETICA, "", BaseFont.NOT_EMBEDDED);


    Font firsetTitleFont = new Font(bfChinese, 22, Font.BOLD, BaseColor.BLACK); // 一级标题

    Font secondTitleFont = new Font(bfChinese, 15, Font.BOLD, BaseColor.BLACK); // 二级标题

    Font thirdTitleFont = new Font(bfChinese, 12, Font.BOLD, BaseColor.BLACK); // 二级标题

    Font secondTitleFontEn = new Font(bfEnglish, 15, Font.BOLD, BaseColor.BLACK); // 二级标题-EN

    Font fontContent = new Font(bfChinese, 10, Font.NORMAL, BaseColor.BLACK);

    Font fontContent2 = new Font(bfChinese, 9, Font.NORMAL, BaseColor.DARK_GRAY);

    Font fontContentBOLD = new Font(bfChinese, 10, Font.BOLD, BaseColor.BLACK);

    Font fontContentEn = new Font(bfEnglish, 10, Font.NORMAL, BaseColor.BLACK);

    LineSeparator line = new LineSeparator(1f, 100, BaseColor.GRAY, Element.ALIGN_CENTER, -3f);

    LineSeparator line2 = new LineSeparator(1f, 95, new BaseColor(238, 238, 238), Element.ALIGN_CENTER, -2f);

    public PrescriptionFileService() throws IOException, DocumentException {
    }

    /**
     * 生成PDF文件
     *
     * @param path
     * @throws IOException
     * @throws DocumentException
     */
    public void generatePDF(String path, PrescriptionInfo prescriptionInfo, Integer agencyId, BigDecimal prescriptionFee) throws IOException, DocumentException {
        long start = System.currentTimeMillis();
        File file = new File(path);
        FileUtils.forceMkdirParent(file);
        FileOutputStream fos = new FileOutputStream(path);
        this.generatePDF(fos, prescriptionInfo, agencyId, prescriptionFee);
        fos.close();

        // 将文件上传到七牛云,上传路径首字符不能是/
        String uploadPath = path.replace(BATH_PATH + "/", "");
        try {
            LOGGER.info("处方：上传七牛云 uploadPath:{},处方信息：{}", uploadPath, prescriptionInfo);
            String result = storageClient.upload(uploadPath, file);
            LOGGER.info("处方：上传七牛云 result:{}", result);
        } catch (Exception e) {
            LOGGER.error("处方：上传七牛云异常 uploadPath:{},处方信息：{}", uploadPath, prescriptionInfo, e);
        }
        LOGGER.info("处方PDF生成完成 cost:{}ms, serialNumber:{}, path:{}", System.currentTimeMillis() - start, prescriptionInfo.getSerialNumber(), path);
    }

    private void generatePDF(OutputStream ouput, PrescriptionInfo prescriptionInfo, Integer agencyId, BigDecimal prescriptionFee) throws DocumentException, IOException {
        log.info("处方pdf文件构建prescriptionInfo:{}", JSONObject.toJSONString(prescriptionInfo));
        // 页面大小
        Rectangle rect = new Rectangle(PageSize.A4);
        Document document = new Document(rect);
        // 创建PdfWriter对象
        PdfWriter writer = PdfWriter.getInstance(document, ouput);
        // 打开文档
        document.open();
        // 页边空白
        document.setMargins(20, 20, 30, 40);
        String hospitalPath = IMG_URL + AgencyNewContant.getTongLuPrescriptionHistoryUrl(prescriptionInfo.getCreatedAt());

        /**
         * 2024.3.6 海南监管改造 桐庐的才按原流程，海南的pdf中去掉盖章，改为调用爱签的方式加盖
         */
        LOGGER.info("agencyId = :{}", agencyId);
        if (AgencyNewContant.TONGLU_AGENCY.equals(agencyId)) {
            // 设置医院图章
            File file = new File(hospitalPath);
            if (!file.exists()) {
                LOGGER.warn("图片不存在，七牛云下载");

                String fileName = AgencyNewContant.getTongLuPrescriptionHistoryUrl(prescriptionInfo.getCreatedAt());
                String path = IMG_URL + fileName;
                SealImageUtil.downLoadFromUrl(path, fileName, HOSPITAL_SEAL_PATH);
            }
            try {
                Image image = Image.getInstance(hospitalPath);
                //image.setAbsolutePosition(400, 680);
                Rectangle pageSize = document.getPageSize();
                image.setAbsolutePosition(pageSize.getRight() - image.getWidth() + 200, pageSize.getBottom());
                image.scaleToFit(150, 150);
                document.add(image);
            } catch (Exception e) {
                LOGGER.warn("医院签章获取失败，e:{}", e.getMessage());
            }
        }
        // title
        Paragraph titleRow = new Paragraph(prescriptionInfo.getHospitalName() + "处方笺", firsetTitleFont);
        titleRow.setAlignment(PdfContentByte.ALIGN_CENTER);
        titleRow.setSpacingAfter(20);
        document.add(titleRow);

        // 分割线
        Paragraph lineParagraph = new Paragraph();
        lineParagraph.add(line);
        lineParagraph.setSpacingAfter(20);
        document.add(lineParagraph);

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm");
        String prescriptionTime = dateFormat.format(prescriptionInfo.getCreatedAt());

        // 第一行
        Phrase sn = this.buildPhrase("编号：", prescriptionInfo.getSerialNumber(), fontContent, fontContent);
        Phrase time = this.buildPhrase("时间：", prescriptionTime, fontContent, fontContentEn);
        document.add(this.buildTable(new float[]{0.7f, 0.3f}, 95, 0, 0, sn, time));

        // 第二行
        Phrase name = this.buildPhrase("姓名：", prescriptionInfo.getPatientName(), fontContent, fontContent);
        Phrase age = this.buildPhrase("年龄：", prescriptionInfo.getPatientAge() + prescriptionInfo.getPatientAgeUnit(), fontContent, fontContent);
        document.add(this.buildTable(new float[]{0.7f, 0.3f}, 95, 0, 0, name, age));

        String genderStr = prescriptionInfo.getPatientGender() == 0 ? "女" : "男";
        // 第三行
        Phrase gender = this.buildPhrase("性别：", genderStr, fontContent, fontContent);
        document.add(this.buildTable(new float[]{1f}, 95, 0, 0, gender));

        // 第四行
        Phrase department = this.buildPhrase("科室：", prescriptionInfo.getDepartmentName(), fontContent, fontContent);
        document.add(this.buildTable(new float[]{1f}, 95, 0, 0, department));

        if (ObjectUtil.isNotNull(prescriptionInfo.getBusinessType()) && ObjectUtil.equals(prescriptionInfo.getBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            if(StrUtil.isNotEmpty(prescriptionInfo.getWesternDiagnosis())){
                Phrase westernDiagnosis = this.buildPhrase("诊断：", prescriptionInfo.getWesternDiagnosis(), fontContent, fontContent);
                document.add(this.buildTable(new float[]{1f}, 95, 0, 0, westernDiagnosis));
            }
            Phrase chineseDiagnosis = this.buildPhrase("中医证型：", prescriptionInfo.getChineseDiagnosis(), fontContent, fontContent);
            document.add(this.buildTable(new float[]{1f}, 95, 0, 0, chineseDiagnosis));
            Phrase remark = this.buildPhrase("备注：", prescriptionInfo.getRemark(), fontContent, fontContent);
            document.add(this.buildTable(new float[]{1f}, 95, 0, 0, remark));
        } else {
            Phrase remark = this.buildPhrase("备注：", prescriptionInfo.getRemark(), fontContent, fontContent);
            document.add(this.buildTable(new float[]{1f}, 95, 0, 0, remark));
            Paragraph diagnosisTitle;
            if (prescriptionInfo.getSummation() == null) {
                diagnosisTitle = new Paragraph("临床诊断", secondTitleFont);
            } else {
                diagnosisTitle = new Paragraph("中医证型", secondTitleFont);
            }
            diagnosisTitle.setAlignment(PdfContentByte.ALIGN_CENTER);
            diagnosisTitle.setSpacingAfter(20);
            document.add(diagnosisTitle);
            Paragraph diagnosisContent = new Paragraph(prescriptionInfo.getDiagnosis(), fontContent);
            // 第六行-诊断内容
            document.add(this.buildTable(new float[]{1f}, 95, 0, 0, diagnosisContent));
            document.add(line);
        }

        // 第七行-RP
        Paragraph rp = new Paragraph("Rp:", secondTitleFontEn);
        rp.setSpacingBefore(20);
        rp.setIndentationLeft(15);
        document.add(rp);

        // 药品分割线
        Phrase line2Phrase = new Phrase();
        line2Phrase.add(line2);
        line2Phrase.setLeading(5);
        //西药药品列表
        if (ObjectUtil.equals(prescriptionInfo.getRecomType(), MedicationRecom.RECOM_TYPE_WESTERN)) {
            //西药Rp区
            generateWesternRp(prescriptionInfo, document, line2Phrase);
        } else if (ObjectUtil.equals(prescriptionInfo.getBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            //协定Rp区
            generateXdfRp(prescriptionInfo, document, line2Phrase);
        } else {
            //中药Rp区
            generateChineseRp(prescriptionInfo, document, line2Phrase, prescriptionFee);
        }
        Phrase dr = this.buildPhrase("医生：", prescriptionInfo.getDoctorName(), fontContent, fontContent);
        PdfPTable pdfPTable1 = this.buildTable(new float[]{1f}, 95, 5, 0, dr);
        document.add(pdfPTable1);
        document.add(line);
        document.add(new Paragraph(" "));
        String pharmacistName = StringUtils.isBlank(prescriptionInfo.getPharmacistName()) ? " " : prescriptionInfo.getPharmacistName();
        Phrase pharmacist = this.buildPhrase("审核调配：", pharmacistName, fontContent, fontContent);
        Phrase check = this.buildPhrase("核对发药：", " ", fontContent, fontContent);
        PdfPTable table2 = this.buildTable(new float[]{0.7f, 0.3f}, 95, 0, 0, pharmacist, check);
        document.add(table2);
        document.add(line);
        Paragraph tips = new Paragraph("注:本处方三天内有效", fontContent2);
        tips.setIndentationLeft(16);
        document.add(tips);

        document.close();
    }

    private void generateWesternRp(PrescriptionInfo prescriptionInfo, Document document, Phrase line2Phrase) throws DocumentException {
        // 药品列表
        for (int i = 0; i < MAX_SKU_QUANTITY; i++) {
            List<PrescriptionSku> skus = prescriptionInfo.getSkus();
            if (skus.size() > i) {
                PrescriptionSku skuObj = skus.get(i);
                // {药品名称}  X{数量}
                Phrase sku = this.buildPhrase(skuObj.getName(), " ", fontContent, fontContent);
                Phrase quantity = this.buildPhrase("X ", skuObj.getQuantity() + "", fontContent, fontContent);
                document.add(this.buildTable(new float[]{0.9f, 0.1f}, 90, 20, 0, sku, quantity));

                // 用法用量
                Paragraph useges = new Paragraph(skuObj.getUseges() + " " + skuObj.getBackup(), fontContent2);
                useges.setIndentationLeft(28);
                document.add(useges);
                // 药品分割线
                document.add(line2Phrase);

            } else {
                // 占位
                Phrase sku = this.buildPhrase(" ", " ", fontContent, fontContent);
                Phrase quantity = this.buildPhrase(" ", " ", fontContent, fontContent);
                document.add(this.buildTable(new float[]{0.9f, 0.1f}, 90, 20, 0, sku, quantity));
                Paragraph useges = new Paragraph(" ", fontContent2);
                useges.setIndentationLeft(28);
                document.add(useges);
            }
        }
        // 嘱托
        Phrase exhortation = this.buildPhrase("嘱托：", prescriptionInfo.getExhortation(), fontContent, fontContent);
        document.add(this.buildTable(new float[]{1f}, 95, 0, 0, exhortation));
        // 换行
        document.add(Chunk.NEWLINE);
        // 页脚
        Paragraph lineParagraph1 = new Paragraph(" ");
        lineParagraph1.setSpacingAfter(180);
        document.add(lineParagraph1);
    }

    private void generateChineseRp(PrescriptionInfo prescriptionInfo, Document document, Phrase line2Phrase, BigDecimal prescriptionFee) throws DocumentException {
        //中药药品列表
        List<PrescriptionSku> skus = prescriptionInfo.getSkus();
        for (PrescriptionSku skuObj : skus) {
            // {药品名称}  X{数量}
            Phrase sku = this.buildPhrase(skuObj.getName(), " ", fontContent, fontContent);
            Phrase quantity = this.buildPhrase(" ", skuObj.getGram().toString() + "克", fontContent, fontContent);
            document.add(this.buildTable(new float[]{0.9f, 0.1f}, 90, 20, 0, sku, quantity));
            // 药品分割线
            document.add(line2Phrase);
        }
        // 小计
        Summation summation = prescriptionInfo.getSummation();
        Phrase sku1 = this.buildPhrase("", "", fontContent, fontContent);
        StringBuilder contentBuilder = new StringBuilder();
        contentBuilder.append(summation.getNum()).append("味，").append(summation.getGrams()).append("克");
        if (BooleanUtil.isTrue(prescriptionInfo.getShowPrice())) {
            contentBuilder.append("，").append(summation.getPrices()).append("元");
        }
        String content = contentBuilder.toString();
        Phrase quantity1 = this.buildPhrase("小计：", content, fontContent, fontContent);
        document.add(this.buildTable(new float[]{0.6f, 0.19f}, 90, 20, 0, sku1, quantity1));
        // 帖数
/*        Phrase sku2 = this.buildPhrase("帖数：", " ", fontContent, fontContent);
        content = prescriptionInfo.getUsage().getPostsNum() + "帖";
        Phrase quantity2 = this.buildPhrase(" ", content, fontContent, fontContent);
        document.add(this.buildTable(new float[]{0.9f, 0.1f}, 90, 20, 0, sku2, quantity2));

        if (BooleanUtil.isTrue(prescriptionInfo.getShowPrice())) {
            // 合计
            Phrase sku2 = this.buildPhrase("合计：", " ", fontContent, fontContent);
            content = summation.getPrices().multiply(BigDecimal.valueOf(prescriptionInfo.getUsage().getPostsNum())).setScale(2, BigDecimal.ROUND_HALF_UP) + "元";
            Phrase quantity2 = this.buildPhrase(" ", content, fontContent, fontContent);
            document.add(this.buildTable(new float[]{0.9f, 0.1f}, 90, 20, 0, sku2, quantity2));
        }*/

        //中药处方价格加上医生自设服务费
        if (Objects.nonNull(prescriptionFee)) {
            //summation.setPrices(prescriptionFee.add(summation.getPrices()));
            summation.setPrices(prescriptionFee);
        }

        Phrase sku2 = this.buildPhrase("合计：", " ", fontContent, fontContent);
        //content = summation.getPrices().multiply(BigDecimal.valueOf(prescriptionInfo.getUsage().getPostsNum())).setScale(2, BigDecimal.ROUND_HALF_UP) + "元";
        content = summation.getPrices().setScale(2, BigDecimal.ROUND_HALF_UP) + "元";
        Phrase quantity2 = this.buildPhrase(" ", content, fontContent, fontContent);
        document.add(this.buildTable(new float[]{0.9f, 0.1f}, 90, 20, 0, sku2, quantity2));

        // 用法用量
        Phrase sku3 = this.buildPhrase("用法用量：", " ", thirdTitleFont, thirdTitleFont);
        Phrase quantity3 = this.buildPhrase(" ", " ", thirdTitleFont, thirdTitleFont);
        document.add(this.buildTable(new float[]{0.9f, 0.1f}, 90, 20, 0, sku3, quantity3));
        // 用药方式
        sku3 = this.buildPhrase("用药方式：", " ", fontContent, fontContent);
        quantity3 = this.buildPhrase(" ", prescriptionInfo.getUsage().getMode() + prescriptionInfo.getUsage().getUsageMethodRemark(), fontContent, fontContent);
        document.add(this.buildTable(new float[]{0.9f, 0.1f}, 90, 20, 0, sku3, quantity3));
        // 帖数
/*        sku3 = this.buildPhrase("帖数：", " ", fontContent, fontContent);
        quantity3 = this.buildPhrase(" ", prescriptionInfo.getUsage().getPostsNum() + "帖", fontContent, fontContent);
        document.add(this.buildTable(new float[]{0.9f, 0.1f}, 90, 20, 0, sku3, quantity3));*/
        // 服用方式
        sku3 = this.buildPhrase("服用方式：", " ", fontContent, fontContent);
        quantity3 = this.buildPhrase(" ", prescriptionInfo.getUsage().getTakeMode(), fontContent, fontContent);
        document.add(this.buildTable(new float[]{0.8f, 0.2f}, 90, 20, 0, sku3, quantity3));
        // 服用时间
        sku3 = this.buildPhrase("服用时间：", " ", fontContent, fontContent);
        quantity3 = this.buildPhrase(" ", prescriptionInfo.getUsage().getTakeTime() + prescriptionInfo.getUsage().getUsageTimeRemark(), fontContent, fontContent);
        document.add(this.buildTable(new float[]{0.85f, 0.15f}, 90, 20, 0, sku3, quantity3));
//        // 服用禁忌
//        sku3 = this.buildPhrase("服用禁忌：", " ", fontContent, fontContent);
//        quantity3 = this.buildPhrase(" ", prescriptionInfo.getTaboo(), fontContent, fontContent);
//        document.add(this.buildTable(new float[]{0.6f, 0.4f}, 90, 20, 0, sku3, quantity3));
//        // 医嘱
//        sku3 = this.buildPhrase("医嘱：", " ", fontContent, fontContent);
//        quantity3 = this.buildPhrase(" ", prescriptionInfo.getAdvice(), fontContent, fontContent);
//        document.add(this.buildTable(new float[]{0.6f, 0.4f}, 90, 20, 0, sku3, quantity3));

        // 嘱托
        if (PrescriptionConstant.useModeList.contains(prescriptionInfo.getUsage().getMode().trim())) {
            sku3 = this.buildPhrase("用药说明：", " ", fontContent, fontContent);
            quantity3 = this.buildPhrase(" ", prescriptionInfo.getExhortation(), fontContent, fontContent);
            document.add(this.buildTable(new float[]{0.6f, 0.4f}, 90, 20, 0, sku3, quantity3));
        } else {
            sku3 = this.buildPhrase("嘱托：", " ", fontContent, fontContent);
            quantity3 = this.buildPhrase(" ", prescriptionInfo.getExhortation(), fontContent, fontContent);
            document.add(this.buildTable(new float[]{0.6f, 0.4f}, 90, 20, 0, sku3, quantity3));
        }

        // 换行
        document.add(Chunk.NEWLINE);

        // 页脚
        Paragraph lineParagraph1 = new Paragraph(" ");
        lineParagraph1.setSpacingAfter(40);
        document.add(lineParagraph1);
    }

    private void generateXdfRp(PrescriptionInfo prescriptionInfo, Document document, Phrase line2Phrase) throws DocumentException{
        //协定方名称
        Phrase prescriptionName = this.buildPhrase("", prescriptionInfo.getPrescriptionName(), fontContent, fontContent);
        document.add(this.buildTable(new float[]{1f}, 95, 10, 0, prescriptionName));
//        document.add(line2Phrase);

        //数量-合计金额
        Phrase sku = this.buildPhrase("数量：", StrUtil.toString(prescriptionInfo.getPrescriptionNum()), fontContent, fontContent);
        Phrase price = this.buildPhrase("合计：", NumberUtil.toStr(prescriptionInfo.getTotalAmount()) + "元", fontContent, fontContent);
        if (ObjectUtil.isNull(prescriptionInfo.getShowPrice()) || BooleanUtil.isTrue(prescriptionInfo.getShowPrice())) {
            document.add(this.buildTable(new float[]{0.7f, 0.3f}, 95, 0, 0, sku, price));
        } else {
            document.add(this.buildTable(new float[]{1f}, 95, 0, 0, sku));
        }
        document.add(line2Phrase);

        // 用法用量
        Phrase sku3 = this.buildPhrase("用法用量：", " ", thirdTitleFont, thirdTitleFont);
        Phrase quantity3 = this.buildPhrase(" ", " ", thirdTitleFont, thirdTitleFont);
        document.add(this.buildTable(new float[]{1f}, 95, 10, 0, sku3, quantity3));
        Usage usage = Optional.ofNullable(prescriptionInfo.getUsage()).orElse(new Usage());
        // 用药方式
        Phrase mode = this.buildPhrase("用药方式：", usage.getMode() + usage.getUsageMethodRemark(), fontContent, fontContent);
        document.add(this.buildTable(new float[]{1f}, 95, 0, 0, mode));
        // 服用方式
        Phrase takeMode = this.buildPhrase("服用方式：", usage.getTakeMode(), fontContent, fontContent);
        document.add(this.buildTable(new float[]{1f}, 95, 0, 0, takeMode));
        // 服用时间
        Phrase takeTime = this.buildPhrase("服用时间：", usage.getTakeTime() + usage.getUsageTimeRemark(), fontContent, fontContent);
        document.add(this.buildTable(new float[]{1f}, 95, 0, 0, takeTime));
        // 用药周期
        Phrase cycle = this.buildPhrase("疗程：", usage.getCycle() + usage.getCycleUnit(), fontContent, fontContent);
        document.add(this.buildTable(new float[]{1f}, 95, 0, 0, cycle));
        // 嘱托

        if (PrescriptionConstant.useModeList.contains(usage.getMode().trim())) {
            Phrase exhortation = this.buildPhrase("用药说明：", prescriptionInfo.getExhortation(), fontContent, fontContent);
            document.add(this.buildTable(new float[]{1f}, 95, 0, 0, exhortation));
        } else {
            Phrase exhortation = this.buildPhrase("嘱托：", prescriptionInfo.getExhortation(), fontContent, fontContent);
            document.add(this.buildTable(new float[]{1f}, 95, 0, 0, exhortation));
        }

        // 页脚
        Paragraph lineParagraph1 = new Paragraph(" ");
        lineParagraph1.setSpacingAfter(40);
        document.add(lineParagraph1);
    }


    private Phrase buildPhrase(String title, String content, Font titleFont, Font contentFont) {
        Phrase phrase = new Phrase();
        Chunk chunkTitle = new Chunk(title, titleFont);
        Chunk chunkContent = new Chunk(content, contentFont);
        phrase.add(chunkTitle);
        phrase.add(chunkContent);
        return phrase;
    }


    private PdfPCell buildCell(Phrase phrase) {
        PdfPCell pdfPCell = new PdfPCell(phrase);
        pdfPCell.disableBorderSide(Rectangle.TOP); // 隐藏单元格周边的上边框
        pdfPCell.disableBorderSide(Rectangle.BOTTOM);// 隐藏单元格周边的下边框
        pdfPCell.disableBorderSide(Rectangle.LEFT); // 隐藏单元格周边的左边框
        pdfPCell.disableBorderSide(Rectangle.RIGHT);// 隐藏单元格周边的右框
        return pdfPCell;
    }


    private PdfPTable buildTable(float[] relativeWidths, int widthPercentage, int pacingBefore, int pacingAfter,
                                 Phrase... phrases) {
        PdfPTable pdfPTable = new PdfPTable(relativeWidths);
        pdfPTable.setWidthPercentage(widthPercentage);
        for (Phrase phrase : phrases) {
            pdfPTable.addCell(this.buildCell(phrase));
        }
        pdfPTable.setSpacingBefore(pacingBefore);
        pdfPTable.setSpacingAfter(pacingAfter);
        return pdfPTable;
    }

    @Data
    public static class PrescriptionInfo {

        /**
         * 处方实例编号
         */
        private String serialNumber;
        /**
         * 诊断
         */
        private String diagnosis;
        /**
         * 医生姓名
         */
        private String doctorName;
        /**
         * 患者姓名
         */
        private String patientName;
        /**
         * 患者年龄
         */
        private Integer patientAge;
        /**
         * 患者年龄单位
         */
        private String patientAgeUnit;
        /**
         * 患者性别
         */
        private Integer patientGender;
        /**
         * 医生医院
         */
        private String hospitalName;
        /**
         * 医生科室
         */
        private String departmentName;
        /**
         * 药师姓名
         */
        private String pharmacistName;
        /**
         * 提示
         */
        private String tips;
        /**
         * 开方时间
         */
        private Date createdAt;
        /**
         * 药品列表
         */
        private List<PrescriptionSku> skus;
        //以下为中医处方使用属性
        @ApiModelProperty(value = "小计")
        private Summation summation;
        @ApiModelProperty(value = "用法用量")
        private Usage usage;
        @ApiModelProperty(value = "服用禁忌")
        private String taboo;
        @ApiModelProperty(value = "医嘱")
        private String advice;
        /**
         * 互联网医院Id,1海南，2桐庐
         */
        private Integer agencyId;

        /**
         * 中医诊断
         */
        private String chineseDiagnosis;

        /**
         * 西医诊断
         */
        private String westernDiagnosis;

        /**
         * 1西药处方 2中药处方
         */
        private Integer recomType;

        /**
         * 1协定方
         */
        private Integer businessType;

        /**
         * 备注
         */
        private String remark = StrUtil.EMPTY;

        /**
         * 处方名称
         */
        private String prescriptionName;

        /**
         * 处方数量
         */
        private Integer prescriptionNum;

        /**
         * 处方金额
         */
        private BigDecimal totalAmount;

        /**
         * 嘱托
         */
        private String exhortation;

        /**
         * 是否显示价格（新收入模式不处方笺不展示价格）
         */
        private Boolean showPrice;


        public void setExhortation() {
            if (StrUtil.isEmpty(advice) && StrUtil.isEmpty(taboo)) {
                this.exhortation = "无";
                return;
            }
            if (StrUtil.isEmpty(taboo)) {
                this.exhortation = advice;
            } else if (StrUtil.isEmpty(advice)) {
                this.exhortation = taboo;
            } else {
                this.exhortation = String.format("%s;%s", taboo, advice);
            }
        }
    }

    @Builder
    @Data
    public static class PrescriptionSku {
        /**
         * 商品名(厂商 通用名 规格)
         */
        private String name;
        /**
         * 数量
         */
        private Integer quantity;
        /**
         * 克数
         */
        private BigDecimal gram;
        /**
         * 用法用量
         */
        private String useges;
        /**
         * 备注
         */
        private String backup;
    }

}
