package com.naiterui.ehp.bs.recommend.util;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExcelLoad {

    public static void main(String[] args) {
        List<Map<String, Object>> list = loadExcel("D:\\myself\\xlsx\\中医病症库2.xlsx", 0);
        System.out.println();
    }


    public static List<Map<String, Object>> loadExcel(String filepath, int count) {
        //创建Excel工作簿文件的引用
        XSSFWorkbook wookbook = null;
        try {
            wookbook = new XSSFWorkbook(new FileInputStream(filepath));//根据路劲创建引用
        } catch (FileNotFoundException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        //在excel文档中，第一个工作表的缺省索引是0
        XSSFSheet sheet = wookbook.getSheetAt(count);
        //获取到excel文件中的所有行数
        int rows = sheet.getPhysicalNumberOfRows();
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 1; i < rows; i++) {
            XSSFRow row = sheet.getRow(i);
            if (row != null) {
                //获取文件中的所有列
                int cells = row.getPhysicalNumberOfCells();
                String value = "";
                //遍历列

                Map<String, Object> map = new HashMap<>();
                for (int j = 0; j < cells; j++) {
                    XSSFCell cell = row.getCell((short) j);
                    value = getCellValue(cell);
                    switch (j){
                        case 0:
                            map.put("code",value);
                            break;
                        case 1:
                            map.put("name",value);
                            break;
                        default:
                            break;
                    }
                }
                list.add(map);
            }
        }
        return list;
    }


    /**
     * 获取合并单元格的值
     *
     * @param sheet
     * @param row
     * @return
     */
    public static String getMergedRegionValue(Sheet sheet, int row) {
        int sheetMergeCount = sheet.getNumMergedRegions();

        for (int i = 0; i < sheetMergeCount; i++) {
            org.apache.poi.ss.util.CellRangeAddress ca = sheet.getMergedRegion(i);
            int firstColumn = ca.getFirstColumn();
            int lastColumn = ca.getLastColumn();
            int firstRow = ca.getFirstRow();
            int lastRow = ca.getLastRow();
            if (row >= firstRow && row <= lastRow) {
                Row fRow = sheet.getRow(firstRow);
                Cell fCell = fRow.getCell(firstColumn);
                return getCellValue(fCell);
            }
        }
        return null;
    }

    /**
     * 获取单元格的值
     *
     * @param cell
     * @return
     */
    public static String getCellValue(Cell cell) {

        if (cell == null) return "";

        if (cell.getCellType() == Cell.CELL_TYPE_STRING) {

            return cell.getStringCellValue();

        } else if (cell.getCellType() == Cell.CELL_TYPE_BOOLEAN) {

            return String.valueOf(cell.getBooleanCellValue());

        } else if (cell.getCellType() == Cell.CELL_TYPE_FORMULA) {

            return cell.getCellFormula();

        } else if (cell.getCellType() == Cell.CELL_TYPE_NUMERIC) {
            cell.setCellType(Cell.CELL_TYPE_STRING);
            return String.valueOf(cell.getStringCellValue());

        }
        return "";
    }
}
