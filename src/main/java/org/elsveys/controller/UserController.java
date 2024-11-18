package org.elsveys.controller;

import org.elsveys.document.TaskClarification;
import org.elsveys.document.TaskReport;
import org.elsveys.document.UAL;
import org.elsveys.dto.TaskDTO;
import org.elsveys.dto.UserDTO;
import org.elsveys.dto.view.ActiveUserDTO;
import org.elsveys.dto.view.UserWorkloadDTO;
import org.elsveys.entity.Assignment;
import org.elsveys.entity.Task;
import org.elsveys.entity.User;
import org.elsveys.mapper.TaskDTOMapper;
import org.elsveys.mapper.UserDTOMapper;
import org.elsveys.service.mongo.TaskClarificationService;
import org.elsveys.service.mongo.TaskReportService;
import org.elsveys.service.mongo.UALService;
import org.elsveys.service.postgres.AssignmentService;
import org.elsveys.service.postgres.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final AssignmentService assignmentService;
    private final UALService ualService;
    private final TaskReportService taskReportService;
    private final TaskClarificationService taskClarificationService;
    private final UserDTOMapper userMapper;
    private final TaskDTOMapper taskMapper;

    public UserController(UserService userService, AssignmentService assignmentService,
                          UALService ualService, TaskReportService taskReportService,
                          TaskClarificationService taskClarificationService,
                          UserDTOMapper userMapper, TaskDTOMapper taskMapper){
        this.userService = userService;
        this.assignmentService = assignmentService;
        this.ualService = ualService;
        this.taskReportService = taskReportService;
        this.taskClarificationService = taskClarificationService;
        this.userMapper = userMapper;
        this.taskMapper = taskMapper;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDTO>> getAllUsers(){
        List<User> users = userService.getAllUsers();

        List<CompletableFuture<UserDTO>> futures = users.stream()
                .map(user -> CompletableFuture.supplyAsync(() -> {
                    List<UAL> uals = ualService.getUALbyUserId(user.getId());
                    List<Assignment> userAssignments = assignmentService.getAssignmentsOfUsers(user.getId());

                    List<CompletableFuture<TaskDTO>> taskFutures = userAssignments.stream()
                            .map(assignment -> CompletableFuture.supplyAsync(() -> {
                                Task task = assignment.getTask();
                                Integer taskId = task.getId();
                                List<Assignment> taskAssignments = assignmentService.getUserAssignments(taskId);
                                List<TaskReport> taskReports = taskReportService.getTaskReports(taskId);
                                List<TaskClarification> taskClarifications = taskClarificationService.getTaskClarifications(taskId);
                                return taskMapper.toTaskDTO(task, taskAssignments, taskReports, taskClarifications);
                            }))
                            .collect(Collectors.toList());

                    List<TaskDTO> taskDTOs = taskFutures.stream()
                            .map(CompletableFuture::join)
                            .collect(Collectors.toList());

                    return userMapper.toUserDTO(user, taskDTOs, uals);
                }))
                .collect(Collectors.toList());

        List<UserDTO> userDTOs = futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());

        return ResponseEntity.ok(userDTOs);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO> getUser(@PathVariable Integer id){
        User user = userService.getUser(id);
        List<Assignment> userAssignments = assignmentService.getAssignmentsOfUsers(id);
        List<UAL> uals = ualService.getUALbyUserId(id);
        List<CompletableFuture<TaskDTO>> taskFutures = userAssignments.stream()
                .map(assignment -> CompletableFuture.supplyAsync(() -> {
                    Task task = assignment.getTask();
                    Integer taskId = task.getId();
                    List<Assignment> taskAssignments = assignmentService.getUserAssignments(taskId);
                    List<TaskReport> taskReports = taskReportService.getTaskReports(taskId);
                    List<TaskClarification> taskClarifications = taskClarificationService.getTaskClarifications(taskId);
                    return taskMapper.toTaskDTO(task, taskAssignments, taskReports, taskClarifications);
                }))
                .collect(Collectors.toList());

        List<TaskDTO> taskDTOs = taskFutures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());

        return ResponseEntity.ok(userMapper.toUserDTO(user, taskDTOs, uals));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Integer id, @RequestBody UserDTO userDTO){
        userDTO.setId(id);
        User updatedUser = userService.updateUser(userMapper.toUser(userDTO));
        List<UAL> uals = ualService.getUALbyUserId(id);
        List<Assignment> userAssignments = assignmentService.getAssignmentsOfUsers(id);
        List<CompletableFuture<TaskDTO>> taskFutures = userAssignments.stream()
                .map(assignment -> CompletableFuture.supplyAsync(() -> {
                    Task task = assignment.getTask();
                    Integer taskId = task.getId();
                    List<Assignment> taskAssignments = assignmentService.getUserAssignments(taskId);
                    List<TaskReport> taskReports = taskReportService.getTaskReports(taskId);
                    List<TaskClarification> taskClarifications = taskClarificationService.getTaskClarifications(taskId);
                    return taskMapper.toTaskDTO(task, taskAssignments, taskReports, taskClarifications);
                }))
                .collect(Collectors.toList());

        List<TaskDTO> taskDTOs = taskFutures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());

        return ResponseEntity.ok(userMapper.toUserDTO(updatedUser, taskDTOs, uals));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> softDeleteUser(@PathVariable Integer id) {
        userService.softDeleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDTO> restoreUser(@PathVariable Integer id) {
        userService.restoreUser(id);
        User user = userService.getUser(id);
        List<UAL> uals = ualService.getUALbyUserId(id);
        List<Assignment> userAssignments = assignmentService.getAssignmentsOfUsers(id);
        List<CompletableFuture<TaskDTO>> taskFutures = userAssignments.stream()
                .map(assignment -> CompletableFuture.supplyAsync(() -> {
                    Task task = assignment.getTask();
                    Integer taskId = task.getId();
                    List<Assignment> taskAssignments = assignmentService.getUserAssignments(taskId);
                    List<TaskReport> taskReports = taskReportService.getTaskReports(taskId);
                    List<TaskClarification> taskClarifications = taskClarificationService.getTaskClarifications(taskId);
                    return taskMapper.toTaskDTO(task, taskAssignments, taskReports, taskClarifications);
                }))
                .collect(Collectors.toList());

        List<TaskDTO> taskDTOs = taskFutures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());

        return ResponseEntity.ok(userMapper.toUserDTO(user, taskDTOs, uals));
    }

    @GetMapping("/workload")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserWorkloadDTO>> getUserWorkload(){
        return ResponseEntity.ok(userService.getUserWorkload());
    }
    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ActiveUserDTO>> getActiveUsers(){
        return ResponseEntity.ok(userService.getActiveUsers());
    }
}