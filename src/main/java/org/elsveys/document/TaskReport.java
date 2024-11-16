package org.elsveys.document;


import org.elsveys.document.nested.AttachmentInfo;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "task_reports")
@CompoundIndex(def = "{'userId': 1, 'completedAt': -1}")
@CompoundIndex(def = "{'taskId': 1, 'completedAt': -1}")
@CompoundIndex(def = "{'shortReport': text, 'fullReportText': text}")
public class TaskReport {
    @Id
    private String id;
    private Integer userId;
    @Indexed
    private Integer taskId;

    @TextIndexed
    private String shortReport;

    @TextIndexed
    private String fullReportText;

    @Indexed
    private LocalDateTime completedAt;

    private String status;
    private List<AttachmentInfo> attachments;

    public TaskReport(){}

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public String getShortReport() {
        return shortReport;
    }

    public void setShortReport(String shortReport) {
        this.shortReport = shortReport;
    }

    public String getFullReportText() {
        return fullReportText;
    }

    public void setFullReportText(String fullReportText) {
        this.fullReportText = fullReportText;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<AttachmentInfo> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<AttachmentInfo> attachments) {
        this.attachments = attachments;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
