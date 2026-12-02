package teccr.justdoitcloud.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import teccr.justdoitcloud.data.Task;
import teccr.justdoitcloud.data.User;
import teccr.justdoitcloud.service.TaskService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/users/{userId}/tasks")
public class TasksController {

    private final TaskService taskService;

    public TasksController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<List<Task>> getTasksForUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal User authenticatedUser) {

        if (!userId.equals(authenticatedUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                taskService.getTasksForUser(authenticatedUser)
        );
    }

    @PostMapping
    public ResponseEntity<Task> addTaskToUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal User authenticatedUser,
            @RequestBody(required = false) Task task,
            @RequestParam(name = "autogenerate", required = false)
            String autogenerate) {

        if (!userId.equals(authenticatedUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        boolean auto = autogenerate != null &&
                (autogenerate.isEmpty() ||
                        autogenerate.equalsIgnoreCase("true"));

        if (auto) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(taskService.autogenerateTaskForUser(authenticatedUser));
        }

        if (task == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.addTaskToUser(authenticatedUser, task));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(
            @PathVariable Long userId,
            @PathVariable Long id,
            @AuthenticationPrincipal User authenticatedUser) {

        if (!userId.equals(authenticatedUser.getId())) {
            return ResponseEntity.notFound().build();
        }

        Optional<Task> taskOptional =
                taskService.getTaskById(id, authenticatedUser.getId());

        if (taskOptional.isPresent()) {
            return ResponseEntity.ok(taskOptional.get());
        }

        return ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable Long userId,
            @PathVariable Long id,
            @RequestBody Task task,
            @AuthenticationPrincipal User authenticatedUser) {

        if (!userId.equals(authenticatedUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Optional<Task> updatedTask =
                taskService.updateTaskFields(
                        id,
                        authenticatedUser.getId(),
                        task
                );

        if (updatedTask.isPresent()) {
            return ResponseEntity.ok(updatedTask.get());
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long userId,
            @PathVariable Long id,
            @AuthenticationPrincipal User authenticatedUser) {

        if (!userId.equals(authenticatedUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        boolean deleted = taskService.deleteTaskById(
                id,
                authenticatedUser.getId()
        );

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.noContent().build();
    }
}