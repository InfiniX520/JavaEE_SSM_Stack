package com.pleps.plepsbackend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * 任务状态更新请求DTO
 */
public class TaskStatusDTO {

    @NotNull(message = "状态不能为空")
    @Pattern(regexp = "TODO|DOING|DONE", message = "状态只能是 TODO、DOING 或 DONE")
    private String status;

    // ==================== Getter/Setter ====================

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
