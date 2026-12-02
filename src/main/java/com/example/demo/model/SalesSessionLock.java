package com.example.demo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sales_session_locks")
public class SalesSessionLock {

    @Id
    private Integer id = 1;

    @Column(name = "active_session_id")
    private Long activeSessionId;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Long getActiveSessionId() { return activeSessionId; }
    public void setActiveSessionId(Long activeSessionId) { this.activeSessionId = activeSessionId; }
}
