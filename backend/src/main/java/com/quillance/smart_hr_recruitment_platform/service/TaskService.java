package com.quillance.smart_hr_recruitment_platform.service;

import com.quillance.smart_hr_recruitment_platform.dto.TaskCreateRequest;
import com.quillance.smart_hr_recruitment_platform.entity.Employee;
import com.quillance.smart_hr_recruitment_platform.entity.TaskItem;
import com.quillance.smart_hr_recruitment_platform.entity.TaskPriority;
import com.quillance.smart_hr_recruitment_platform.entity.TaskStatus;
import com.quillance.smart_hr_recruitment_platform.repository.EmployeeRepository;
import com.quillance.smart_hr_recruitment_platform.repository.TaskItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskItemRepository taskRepository;
    private final EmployeeRepository employeeRepository;
    private final NotificationService notificationService;

    @Transactional
    public TaskItem createTask(TaskCreateRequest request, String assignerEmail) {
        Employee assignee = employeeRepository.findById(request.assignedToEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Assigned employee not found"));

        TaskItem task = TaskItem.builder()
                .title(request.title().trim())
                .description(request.description())
                .assignedTo(assignee)
                .assignedBy(assignerEmail)
                .priority(request.priority() != null ? request.priority() : TaskPriority.MEDIUM)
                .status(TaskStatus.PENDING)
                .startDate(request.startDate() != null ? request.startDate() : LocalDate.now())
                .dueDate(request.dueDate())
                .build();

        TaskItem saved = taskRepository.save(task);

        notificationService.notifyUser(
                assignee.getEmail(),
                "New Task Assigned: " + saved.getTitle(),
                "You have been assigned '" + saved.getTitle() + "' (Priority: " + saved.getPriority()
                        + (saved.getDueDate() != null ? ", Due: " + saved.getDueDate() : "") + ").",
                "TASK"
        );

        return saved;
    }

    public List<TaskItem> getMyTasks(String currentUserEmail) {
        Employee employee = employeeRepository.findByEmail(currentUserEmail.toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("Employee profile not found"));
        List<TaskItem> tasks = taskRepository.findByAssignedToIdOrderByDueDateAsc(employee.getId());
        tasks.forEach(this::flagIfOverdue);
        return tasks;
    }

    public List<TaskItem> getAllTasks() {
        List<TaskItem> tasks = taskRepository.findAllByOrderByDueDateAsc();
        tasks.forEach(this::flagIfOverdue);
        return tasks;
    }

    @Transactional
    public TaskItem updateTaskStatus(Long id, TaskStatus status) {
        TaskItem task = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));
        task.setStatus(status);
        return taskRepository.save(task);
    }

    private void flagIfOverdue(TaskItem task) {
        if (task.getStatus() != TaskStatus.COMPLETED
                && task.getDueDate() != null
                && task.getDueDate().isBefore(LocalDate.now())) {
            task.setStatus(TaskStatus.OVERDUE);
        }
    }
}