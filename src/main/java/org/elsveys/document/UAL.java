package org.elsveys.document;

import org.elsveys.enums.Action;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.TimeSeries;

import java.time.LocalDateTime;

@Document(collection = "user_activity_log")
@CompoundIndex(def = "'action': 1, 'timestamp': -1")
@CompoundIndex(def = "'userId': 1, 'timestamp': -1")

public class UAL {
    @Indexed
    private Integer userId;
    private Action action;
    @Indexed
    private LocalDateTime timestamp;
    public UAL(){}

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Action getAction() {
        return action;
    }

    public void setAction(Action action) {
        this.action = action;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
