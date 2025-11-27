package org.elsveys.service.mongo;

import org.elsveys.document.TaskReport;
import org.elsveys.repository.mongo.TaskReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskReportServiceTest {

    @Mock
    private TaskReportRepository taskReportRepository;

    @InjectMocks
    private TaskReportService taskReportService;

    private TaskReport testReport;

    @BeforeEach
    void setUp() {
        testReport = new TaskReport();
        testReport.setId("report-456");
        testReport.setTaskId(1);
        testReport.setUserId(2);
        testReport.setShortReport("Short report summary");
        testReport.setFullReportText("Full detailed report text");
        testReport.setStatus("IN_PROGRESS");
        testReport.setCompletedAt(LocalDateTime.now());
    }

    @Test
    void getTaskReports_ShouldReturnList() {
        when(taskReportRepository.findByTaskId(1)).thenReturn(Arrays.asList(testReport));

        List<TaskReport> result = taskReportService.getTaskReports(1);

        assertEquals(1, result.size());
        assertEquals("Short report summary", result.get(0).getShortReport());
    }

    @Test
    void getTaskReports_WhenNone_ShouldReturnEmptyList() {
        when(taskReportRepository.findByTaskId(99)).thenReturn(Arrays.asList());

        List<TaskReport> result = taskReportService.getTaskReports(99);

        assertTrue(result.isEmpty());
    }

    @Test
    void createTaskReport_ShouldSaveAndReturn() {
        when(taskReportRepository.save(any(TaskReport.class))).thenReturn(testReport);

        TaskReport result = taskReportService.createTaskReport(testReport);

        assertNotNull(result);
        assertEquals("Short report summary", result.getShortReport());
        verify(taskReportRepository, times(1)).save(testReport);
    }

    @Test
    void getTaskReportsByText_ShouldReturnMatches() {
        when(taskReportRepository.searchByText("report")).thenReturn(Arrays.asList(testReport));

        List<TaskReport> result = taskReportService.getTaskReportsByText("report");

        assertEquals(1, result.size());
    }

    @Test
    void createTaskReport_WithDoneStatus_ShouldPersist() {
        testReport.setStatus("DONE");
        when(taskReportRepository.save(any(TaskReport.class))).thenReturn(testReport);

        TaskReport result = taskReportService.createTaskReport(testReport);

        assertEquals("DONE", result.getStatus());
    }
}
