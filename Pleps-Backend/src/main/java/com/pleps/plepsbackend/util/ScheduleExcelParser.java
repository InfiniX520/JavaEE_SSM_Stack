package com.pleps.plepsbackend.util;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 学校教务系统课表Excel解析工具
 * 支持解析江苏师范大学等高校教务系统导出的课表文件
 */
public class ScheduleExcelParser {

    // 预设颜色（新中式风格）
    private static final String[] PRESET_COLORS = {
        "#c45c4a",  // 朱砂红
        "#5d9c7c",  // 青玉绿
        "#4a6fa5",  // 靛蓝
        "#c9a86c",  // 琥珀金
        "#5a5a5a",  // 墨灰
        "#e8b4b8",  // 藕粉
        "#57c3c2",  // 松石绿
        "#7b5544"   // 紫檀
    };

    // 星期映射
    private static final Map<String, Integer> DAY_MAP = new HashMap<>();
    static {
        DAY_MAP.put("星期一", 1);
        DAY_MAP.put("星期二", 2);
        DAY_MAP.put("星期三", 3);
        DAY_MAP.put("星期四", 4);
        DAY_MAP.put("星期五", 5);
        DAY_MAP.put("星期六", 6);
        DAY_MAP.put("星期日", 7);
        DAY_MAP.put("周一", 1);
        DAY_MAP.put("周二", 2);
        DAY_MAP.put("周三", 3);
        DAY_MAP.put("周四", 4);
        DAY_MAP.put("周五", 5);
        DAY_MAP.put("周六", 6);
        DAY_MAP.put("周日", 7);
    }

    // 周次和节次解析正则: 1-12([周])[01-02节]
    private static final Pattern WEEK_SECTION_PATTERN = 
        Pattern.compile("([\\d,\\-]+)\\(\\[周\\]\\)\\[([\\d\\-]+)节\\]");
    
    // 学期解析正则
    private static final Pattern TERM_PATTERN = 
        Pattern.compile("(\\d{4})-(\\d{4})-(\\d)");

    /**
     * 解析结果类
     */
    public static class ParseResult {
        private String term;
        private List<ParsedCourse> courses = new ArrayList<>();
        private List<String> errors = new ArrayList<>();

        public String getTerm() { return term; }
        public void setTerm(String term) { this.term = term; }
        public List<ParsedCourse> getCourses() { return courses; }
        public List<String> getErrors() { return errors; }
    }

    /**
     * 解析出的课程信息
     */
    public static class ParsedCourse {
        private String name;
        private String teacher;
        private String location;
        private int dayOfWeek;
        private int startSection;
        private int endSection;
        private List<Integer> weeks;

        // Getter/Setter
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getTeacher() { return teacher; }
        public void setTeacher(String teacher) { this.teacher = teacher; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public int getDayOfWeek() { return dayOfWeek; }
        public void setDayOfWeek(int dayOfWeek) { this.dayOfWeek = dayOfWeek; }
        public int getStartSection() { return startSection; }
        public void setStartSection(int startSection) { this.startSection = startSection; }
        public int getEndSection() { return endSection; }
        public void setEndSection(int endSection) { this.endSection = endSection; }
        public List<Integer> getWeeks() { return weeks; }
        public void setWeeks(List<Integer> weeks) { this.weeks = weeks; }
    }

    /**
     * 解析Excel文件
     */
    public static ParseResult parse(MultipartFile file) throws IOException {
        ParseResult result = new ParseResult();
        String filename = file.getOriginalFilename();
        
        try (InputStream is = file.getInputStream()) {
            Workbook workbook;
            if (filename != null && filename.toLowerCase().endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(is);
            } else {
                workbook = new HSSFWorkbook(is);
            }

            Sheet sheet = workbook.getSheetAt(0);
            
            // 1. 解析学期信息
            result.setTerm(parseTerm(sheet));
            
            // 2. 找到课表矩阵的起始位置
            int[] matrixStart = findMatrixStart(sheet);
            if (matrixStart == null) {
                result.getErrors().add("无法找到课表数据区域");
                workbook.close();
                return result;
            }
            
            int headerRow = matrixStart[0];
            int startCol = matrixStart[1];
            
            // 3. 解析星期列映射
            Map<Integer, Integer> colToDayMap = parseHeaderRow(sheet.getRow(headerRow), startCol);
            
            // 4. 解析课程数据
            parseCourseCells(sheet, headerRow + 1, startCol, colToDayMap, result);
            
            workbook.close();
        }
        
        return result;
    }


    /**
     * 从表格中解析学期信息
     */
    private static String parseTerm(Sheet sheet) {
        // 遍历前10行查找学期信息
        for (int i = 0; i < Math.min(10, sheet.getLastRowNum()); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            for (Cell cell : row) {
                String value = getCellStringValue(cell);
                if (value != null) {
                    Matcher matcher = TERM_PATTERN.matcher(value);
                    if (matcher.find()) {
                        return matcher.group(1) + "-" + matcher.group(2) + "-" + matcher.group(3);
                    }
                }
            }
        }
        return null;
    }

    /**
     * 找到课表矩阵的起始位置（通过识别"星期一"等关键字）
     * @return [行号, 列号] 或 null
     */
    private static int[] findMatrixStart(Sheet sheet) {
        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            
            for (int j = 0; j < row.getLastCellNum(); j++) {
                Cell cell = row.getCell(j);
                String value = getCellStringValue(cell);
                if (value != null && (value.contains("星期一") || value.equals("周一"))) {
                    return new int[]{i, j};
                }
            }
        }
        return null;
    }

    /**
     * 解析表头行，获取列号到星期的映射
     */
    private static Map<Integer, Integer> parseHeaderRow(Row headerRow, int startCol) {
        Map<Integer, Integer> colToDayMap = new HashMap<>();
        if (headerRow == null) return colToDayMap;
        
        for (int col = startCol; col < headerRow.getLastCellNum(); col++) {
            Cell cell = headerRow.getCell(col);
            String value = getCellStringValue(cell);
            if (value != null) {
                for (Map.Entry<String, Integer> entry : DAY_MAP.entrySet()) {
                    if (value.contains(entry.getKey())) {
                        colToDayMap.put(col, entry.getValue());
                        break;
                    }
                }
            }
        }
        return colToDayMap;
    }

    /**
     * 解析课程单元格
     */
    private static void parseCourseCells(Sheet sheet, int startRow, int startCol,
                                         Map<Integer, Integer> colToDayMap, ParseResult result) {
        for (int rowNum = startRow; rowNum <= sheet.getLastRowNum(); rowNum++) {
            Row row = sheet.getRow(rowNum);
            if (row == null) continue;
            
            for (Map.Entry<Integer, Integer> entry : colToDayMap.entrySet()) {
                int col = entry.getKey();
                int dayOfWeek = entry.getValue();
                
                Cell cell = row.getCell(col);
                String cellValue = getCellStringValue(cell);
                
                if (cellValue != null && !cellValue.trim().isEmpty()) {
                    // 解析单元格中的课程（可能有多门，用*分隔）
                    List<ParsedCourse> courses = parseCellContent(cellValue, dayOfWeek);
                    result.getCourses().addAll(courses);
                }
            }
        }
    }

    /**
     * 解析单元格内容，提取课程信息
     * 单元格格式：
     * 课程名称
     * 教师姓名
     * 周次([周])[节次]
     * 教室地点
     * 班级
     * *
     * (下一门课程...)
     */
    private static List<ParsedCourse> parseCellContent(String content, int dayOfWeek) {
        List<ParsedCourse> courses = new ArrayList<>();
        
        // 按*分隔多门课程
        String[] courseBlocks = content.split("\\*");
        
        for (String block : courseBlocks) {
            block = block.trim();
            if (block.isEmpty()) continue;
            
            // 按换行分隔各行
            String[] lines = block.split("\\n");
            List<String> validLines = new ArrayList<>();
            for (String line : lines) {
                line = line.trim();
                if (!line.isEmpty()) {
                    validLines.add(line);
                }
            }
            
            if (validLines.size() < 3) continue;
            
            ParsedCourse course = new ParsedCourse();
            course.setDayOfWeek(dayOfWeek);
            
            // 第一行：课程名称
            course.setName(validLines.get(0));
            
            // 第二行：教师姓名
            course.setTeacher(validLines.get(1));
            
            // 查找周次节次行和地点行
            for (int i = 2; i < validLines.size(); i++) {
                String line = validLines.get(i);
                
                // 尝试匹配周次节次格式
                Matcher matcher = WEEK_SECTION_PATTERN.matcher(line);
                if (matcher.find()) {
                    // 解析周次
                    String weeksStr = matcher.group(1);
                    course.setWeeks(parseWeeks(weeksStr));
                    
                    // 解析节次
                    String sectionsStr = matcher.group(2);
                    int[] sections = parseSections(sectionsStr);
                    course.setStartSection(sections[0]);
                    course.setEndSection(sections[1]);
                }
                // 识别地点（包含#或楼）
                else if (line.contains("#") || line.contains("楼") || 
                         line.contains("室") || line.contains("场")) {
                    course.setLocation(line);
                }
                // 跳过班级信息（匹配如23zf71格式）
            }
            
            // 验证必要字段
            if (course.getName() != null && course.getWeeks() != null && 
                !course.getWeeks().isEmpty() && course.getStartSection() > 0) {
                courses.add(course);
            }
        }
        
        return courses;
    }


    /**
     * 解析周次字符串
     * 支持格式：1-12, 5, 5-10,12-13
     */
    private static List<Integer> parseWeeks(String weeksStr) {
        List<Integer> weeks = new ArrayList<>();
        
        // 按逗号分隔
        String[] parts = weeksStr.split(",");
        for (String part : parts) {
            part = part.trim();
            if (part.contains("-")) {
                // 范围格式：1-12
                String[] range = part.split("-");
                if (range.length == 2) {
                    try {
                        int start = Integer.parseInt(range[0].trim());
                        int end = Integer.parseInt(range[1].trim());
                        for (int i = start; i <= end; i++) {
                            weeks.add(i);
                        }
                    } catch (NumberFormatException ignored) {}
                }
            } else {
                // 单个数字
                try {
                    weeks.add(Integer.parseInt(part));
                } catch (NumberFormatException ignored) {}
            }
        }
        
        return weeks.stream().distinct().sorted().toList();
    }

    /**
     * 解析节次字符串
     * 支持格式：01-02, 03-04-05, 10
     * @return [startSection, endSection]
     */
    private static int[] parseSections(String sectionsStr) {
        String[] parts = sectionsStr.split("-");
        if (parts.length == 0) return new int[]{0, 0};
        
        try {
            int start = Integer.parseInt(parts[0].trim());
            int end = Integer.parseInt(parts[parts.length - 1].trim());
            return new int[]{start, end};
        } catch (NumberFormatException e) {
            return new int[]{0, 0};
        }
    }

    /**
     * 获取单元格字符串值
     */
    private static String getCellStringValue(Cell cell) {
        if (cell == null) return null;
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    try {
                        return String.valueOf(cell.getNumericCellValue());
                    } catch (Exception e2) {
                        return null;
                    }
                }
            default:
                return null;
        }
    }

    /**
     * 获取预设颜色
     */
    public static String getPresetColor(int index) {
        return PRESET_COLORS[index % PRESET_COLORS.length];
    }

    /**
     * 获取预设颜色数组
     */
    public static String[] getPresetColors() {
        return PRESET_COLORS;
    }
}
