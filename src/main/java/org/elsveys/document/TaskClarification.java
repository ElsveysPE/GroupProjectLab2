package org.elsveys.document;

import org.elsveys.document.nested.AttachmentInfo;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.TextIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "task_clarifications")
@CompoundIndex(def = "{'taskId': 1, 'createdAt': -1}")
@CompoundIndex(def = "{'teamLeadId': 1, 'createdAt': -1}")
@CompoundIndex(def = "{'title': text, 'clarificationText': text")
public class TaskClarification {
    @Id
    private String id;
    @Indexed
    private Integer taskId;
    private Integer teamLeadId;
    @TextIndexed
    private String title;
    @TextIndexed
    private String clarificationText;
    @Indexed
    private LocalDateTime createdAt;
    private List<AttachmentInfo> attachments;
    public TaskClarification(){}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public Integer getTeamLeadId() {
        return teamLeadId;
    }

    public void setTeamLeadId(Integer teamLeadId) {
        this.teamLeadId = teamLeadId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getClarificationText() {
        return clarificationText;
    }

    public void setClarificationText(String clarificationText) {
        this.clarificationText = clarificationText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime completedAt) {
        this.createdAt = completedAt;
    }

    public List<AttachmentInfo> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<AttachmentInfo> attachments) {
        this.attachments = attachments;
    }
}
