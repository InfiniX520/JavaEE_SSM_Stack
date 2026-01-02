package com.pleps.plepsbackend.dto.response;

import java.util.ArrayList;
import java.util.List;

/**
 * 课表导入结果VO
 */
public class CourseImportResultVO {

    private int totalRows;
    private int successCount;
    private int failCount;
    private String term;
    private List<CourseVO> courses;
    private List<ImportError> errors;

    public CourseImportResultVO() {
        this.courses = new ArrayList<>();
        this.errors = new ArrayList<>();
    }

    /**
     * 导入错误信息
     */
    public static class ImportError {
        private int row;
        private String message;

        public ImportError() {}

        public ImportError(int row, String message) {
            this.row = row;
            this.message = message;
        }

        public int getRow() { return row; }
        public void setRow(int row) { this.row = row; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    // Getter/Setter
    public int getTotalRows() { return totalRows; }
    public void setTotalRows(int totalRows) { this.totalRows = totalRows; }

    public int getSuccessCount() { return successCount; }
    public void setSuccessCount(int successCount) { this.successCount = successCount; }

    public int getFailCount() { return failCount; }
    public void setFailCount(int failCount) { this.failCount = failCount; }

    public String getTerm() { return term; }
    public void setTerm(String term) { this.term = term; }

    public List<CourseVO> getCourses() { return courses; }
    public void setCourses(List<CourseVO> courses) { this.courses = courses; }

    public List<ImportError> getErrors() { return errors; }
    public void setErrors(List<ImportError> errors) { this.errors = errors; }

    public void addError(int row, String message) {
        this.errors.add(new ImportError(row, message));
    }
}
