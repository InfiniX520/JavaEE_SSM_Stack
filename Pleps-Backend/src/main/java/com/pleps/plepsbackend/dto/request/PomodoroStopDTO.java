package com.pleps.plepsbackend.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * 结束番茄钟请求DTO
 */
public class PomodoroStopDTO {

    @NotBlank(message = "状态不能为空")
    private String status;          // COMPLETED 或 INTERRUPTED

    private String interruptReason; // 中断原因（中断时填写）
    private String note;            // 备注

    public PomodoroStopDTO() {}

    public PomodoroStopDTO(String status, String interruptReason, String note) {
        this.status = status;
        this.interruptReason = interruptReason;
        this.note = note;
    }

    // ==================== Getter/Setter ====================

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getInterruptReason() { return interruptReason; }
    public void setInterruptReason(String interruptReason) { this.interruptReason = interruptReason; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
