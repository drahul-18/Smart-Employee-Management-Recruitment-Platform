package com.quillance.smart_hr_recruitment_platform.repository;

import com.quillance.smart_hr_recruitment_platform.entity.TaskItem;
import com.quillance.smart_hr_recruitment_platform.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskItemRepository extends JpaRepository<TaskItem, Long> {
    List<TaskItem> findByAssignedToIdOrderByDueDateAsc(Long employeeId);
    List<TaskItem> findAllByOrderByDueDateAsc();
    long countByStatus(TaskStatus status);
}