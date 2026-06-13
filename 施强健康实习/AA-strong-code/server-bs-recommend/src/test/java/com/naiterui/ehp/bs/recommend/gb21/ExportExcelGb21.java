package com.naiterui.ehp.bs.recommend.gb21;

import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;

import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class ExportExcelGb21 {
    // 显示的导出表的标题
    private String title;
    // 导出表的列名
    private String[] rowName;
    private List<GB21ChineseDiagnosis> dataList;

    // 构造函数，传入要导出的数据
    public ExportExcelGb21(String title, String[] rowName, List<GB21ChineseDiagnosis> dataList) {
        this.dataList = dataList;
        this.rowName = rowName;
        this.title = title;
    }
    // 导出数据
    public void export(FileOutputStream out) throws Exception {
        try {
            //创建一个表
            //创建HSSFWorkbook对象(excel的文档对象)
            HSSFWorkbook workbook = new HSSFWorkbook();
            //建立新的sheet对象（excel的表单）
            HSSFSheet sheet = workbook.createSheet(title);
            //在sheet里创建第一行，参数为行索引(excel的行)，可以是0～65535之间的任何一个
            // 产生表格标题行
            HSSFRow rowm = sheet.createRow(0);
            //创建单元格（excel的单元格，参数为列索引，可以是0～255之间的任何一个
            HSSFCell cellTitle = rowm.createCell(0);

            //sheet样式定义【】
            HSSFCellStyle columnTopStyle = this.getColumnTopStyle(workbook);
            HSSFCellStyle style = this.getStyle(workbook);
            //单元格合并                CellRangeAddress(int firstRow, int lastRow, int firstCol, int lastCol)
            sheet.addMergedRegion(new CellRangeAddress(0, 1, 0, (rowName.length - 1)));
            cellTitle.setCellStyle(columnTopStyle);
            cellTitle.setCellValue(title);

            // 定义所需列数
            int columnNum = rowName.length;
            HSSFRow rowRowName = sheet.createRow(2);

            //创建列头
            //将列头设置到sheet的单元格中
            for (int i = 0;  i< columnNum; i++) {
                HSSFCell cellRowName = rowRowName.createCell(i);
                cellRowName.setCellType(HSSFCell.CELL_TYPE_STRING);
                HSSFRichTextString text = new HSSFRichTextString(rowName[i]);
                System.out.println("text = "+ text);
                cellRowName.setCellValue(text);
                cellRowName.setCellStyle(columnTopStyle);
            }
            // 将查询到的数据设置到sheet对应的单元格中
            for (int i = 0; i < dataList.size(); i++) {
                GB21ChineseDiagnosis chineseDiagnosis = dataList.get(i);// 遍历每个对象
                HSSFRow row = sheet.createRow(i + 3);// 创建所需的行数
//                HSSFCell cell = null;
                row.createCell(0,HSSFCell.CELL_TYPE_STRING).setCellValue(chineseDiagnosis.getGb95DiagnosisCode());
                row.createCell(1,HSSFCell.CELL_TYPE_STRING).setCellValue(chineseDiagnosis.getGb95DiagnosisName());
                row.createCell(2,HSSFCell.CELL_TYPE_STRING).setCellValue(chineseDiagnosis.getGb21DiagnosisCode());
                row.createCell(3,HSSFCell.CELL_TYPE_STRING).setCellValue(chineseDiagnosis.getGb21DiagnosisName());
                row.createCell(4,HSSFCell.CELL_TYPE_STRING).setCellValue(chineseDiagnosis.getGb21Alias());
                row.createCell(5,HSSFCell.CELL_TYPE_STRING).setCellValue(chineseDiagnosis.getGb21DiagnosisCodeTwo());
                row.createCell(6,HSSFCell.CELL_TYPE_STRING).setCellValue(chineseDiagnosis.getGb21DiagnosisNameTwo());
                row.createCell(7,HSSFCell.CELL_TYPE_STRING).setCellValue(chineseDiagnosis.getGb21AliasTwo());
                row.createCell(8,HSSFCell.CELL_TYPE_STRING).setCellValue(chineseDiagnosis.getRemark());
                row.createCell(9,HSSFCell.CELL_TYPE_STRING).setCellValue(chineseDiagnosis.getIfExist());
            }
            // 让列宽随着导出的列长自动适应
            for (int colNum = 0; colNum < columnNum; colNum++) {
                int columnWidth = sheet.getColumnWidth(colNum) / 256;
                for (int rowNum = 0; rowNum < sheet.getLastRowNum(); rowNum++) {
                    HSSFRow currentRow;
                    if (sheet.getRow(rowNum) == null) {
                        currentRow = sheet.createRow(rowNum);
                    } else {
                        currentRow = sheet.getRow(rowNum);
                    }
                    if (currentRow.getCell(colNum) != null) {
                        HSSFCell currentCell = currentRow.getCell(colNum);
                        if (currentCell.getCellType() == HSSFCell.CELL_TYPE_STRING) {
                            int length = currentCell.getStringCellValue().getBytes().length;
                            if (columnWidth < length) {
                                columnWidth = length;
                            }
                        }
                    }
                }
                if (colNum == 0) {
                    sheet.setColumnWidth(colNum, (columnWidth - 2) * 256);
                } else {
                    sheet.setColumnWidth(colNum, (columnWidth + 4) * 256);
                }
            }

            if (workbook != null) {
                try {
                    workbook.write(out);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /*
     * 列头单元格样式
     */
    public HSSFCellStyle getColumnTopStyle(HSSFWorkbook workbook) {
        // 设置字体
        HSSFFont font = workbook.createFont();
        // 设置字体大小
        font.setFontHeightInPoints((short) 11);
        // 字体加粗
        font.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
        // 设置字体名字
        font.setFontName("Courier New");
        // 设置样式
        HSSFCellStyle style = workbook.createCellStyle();
        // 设置低边框
        style.setBorderBottom(HSSFCellStyle.BORDER_THIN);
        // 设置低边框颜色
        style.setBottomBorderColor(HSSFColor.BLACK.index);
        // 设置右边框
        style.setBorderRight(HSSFCellStyle.BORDER_THIN);
        // 设置顶边框
        style.setTopBorderColor(HSSFColor.BLACK.index);
        // 设置顶边框颜色
        style.setTopBorderColor(HSSFColor.BLACK.index);
        // 在样式中应用设置的字体
        style.setFont(font);
        // 设置自动换行
        style.setWrapText(false);
        // 设置水平对齐的样式为居中对齐；
        style.setAlignment(HSSFCellStyle.ALIGN_CENTER);
        style.setVerticalAlignment(HSSFCellStyle.VERTICAL_CENTER);
        return style;
    }

    public HSSFCellStyle getStyle(HSSFWorkbook workbook) {
        // 设置字体
        HSSFFont font = workbook.createFont();
        // 设置字体大小
        font.setFontHeightInPoints((short) 10);
        // 字体加粗
        font.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
        // 设置字体名字
        font.setFontName("Courier New");
        // 设置样式;
        HSSFCellStyle style = workbook.createCellStyle();
        // 设置底边框;
        style.setBorderBottom(HSSFCellStyle.BORDER_THIN);
        // 设置底边框颜色;
        style.setBottomBorderColor(HSSFColor.BLACK.index);
        // 设置左边框;
        style.setBorderLeft(HSSFCellStyle.BORDER_THIN);
        // 设置左边框颜色;
        style.setLeftBorderColor(HSSFColor.BLACK.index);
        // 设置右边框;
        style.setBorderRight(HSSFCellStyle.BORDER_THIN);
        // 设置右边框颜色;
        style.setRightBorderColor(HSSFColor.BLACK.index);
        // 设置顶边框;
        style.setBorderTop(HSSFCellStyle.BORDER_THIN);
        // 设置顶边框颜色;
        style.setTopBorderColor(HSSFColor.BLACK.index);
        // 在样式用应用设置的字体;
        style.setFont(font);
        // 设置自动换行;
        style.setWrapText(false);
        // 设置水平对齐的样式为居中对齐;
        style.setAlignment(HSSFCellStyle.ALIGN_CENTER);
        // 设置垂直对齐的样式为居中对齐;
        style.setVerticalAlignment(HSSFCellStyle.VERTICAL_CENTER);
        return style;
    }

    public static List<GB21ChineseDiagnosis> parseWorkbookGb21(Workbook wb) {
        Sheet sheet = wb.getSheetAt(0);
        // 获取文件的总行数(长度)
        int rowLength = sheet.getLastRowNum();
        List<GB21ChineseDiagnosis> list = new ArrayList<>(100000);
        // 迭代文件，读取文件内容
        for (int rowNum = 3; rowNum <= rowLength; rowNum++) {
            Row row = sheet.getRow(rowNum);
            Cell gb95DiagnosisCodeCell = row.getCell(0);
            Cell gb95DiagnosisNameCell = row.getCell(1);
            Cell gb21DiagnosisCodeCell = row.getCell(2);
            Cell gb21DiagnosisNameCell = row.getCell(3);
            Cell gb21AliasCell = row.getCell(4);
            Cell gb21DiagnosisCodeTwoCell = row.getCell(5);
            Cell gb21DiagnosisNameTwoCell = row.getCell(6);
            Cell gb21AliasTwoCell = row.getCell(7);
            Cell remarkCell = row.getCell(8);
            System.out.println("第"+rowNum +"行");
            String gb95DiagnosisCode = gb95DiagnosisCodeCell.getStringCellValue().trim();
            String gb95DiagnosisName = gb95DiagnosisNameCell.getStringCellValue().trim();
            String gb21DiagnosisCode = gb21DiagnosisCodeCell.getStringCellValue().trim();
            String gb21DiagnosisName = gb21DiagnosisNameCell.getStringCellValue().trim();
            String gb21Alias = gb21AliasCell.getStringCellValue().trim();
            String gb21DiagnosisCodeTwo = gb21DiagnosisCodeTwoCell.getStringCellValue().trim();
            String gb21DiagnosisNameTwo = gb21DiagnosisNameTwoCell.getStringCellValue().trim();
            String gb21AliasTwo = gb21AliasTwoCell.getStringCellValue().trim();
            String remark = remarkCell.getStringCellValue().trim();

            list.add(new GB21ChineseDiagnosis(
                    gb95DiagnosisCode,
                    gb95DiagnosisName,
                    gb21DiagnosisCode,
                    gb21DiagnosisName,
                    gb21Alias,
                    gb21DiagnosisCodeTwo,
                    gb21DiagnosisNameTwo,
                    gb21AliasTwo,
                    remark,"是"));
        }
        return list;
    }
}
