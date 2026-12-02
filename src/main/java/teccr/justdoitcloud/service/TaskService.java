package teccr.justdoitcloud.service;

import org.springframework.stereotype.Service;
import teccr.justdoitcloud.data.Task;
import teccr.justdoitcloud.data.User;
import teccr.justdoitcloud.repository.TaskRepository;
import teccr.justdoitcloud.service.external.taskgenerator.TaskGenerator;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskGenerator taskGenerator;

    public TaskService(TaskRepository taskRepository,
                       TaskGenerator taskGenerator) {
        this.taskRepository = taskRepository;
        this.taskGenerator = taskGenerator;
    }

    public List<Task> getTasksForUser(User user) {
        return taskRepository.findByUserId(user.getId());
    }

    public Task addTaskToUser(User user, Task task) {
        task.setUserId(user.getId());
        task.setCreatedAt(LocalDateTime.now());
        return taskRepository.save(task);
    }

    public Task autogenerateTaskForUser(User user) {
        Task task = taskGenerator.generateTask();
        if (task == null) {
            throw new RuntimeException("No se pudo generar la tarea automáticamente");
        }

        task.setUserId(user.getId());
        task.setCreatedAt(LocalDateTime.now());

        return taskRepository.save(task);
    }

    public Optional<Task> getTaskById(Long id, Long userId) {
        if (id == null || id < 0 || userId == null) {
            return Optional.empty();
        }

        Optional<Task> taskOptional = taskRepository.findById(id);

        if (taskOptional.isEmpty()){
            return Optional.empty();
        }

        Task task = taskOptional.get();

        if (!userId.equals(task.getUserId())) {
            return Optional.empty();
        }
        return Optional.of(task);
    }

    public Optional<Task> updateTaskFields(
            Long id, Long userId, Task updatedTask) {

        Optional<Task> taskOptional = taskRepository.findById(id);

        if (taskOptional.isEmpty()) {
            return Optional.empty();
        }

        Task existingTask = taskOptional.get();

        if (!userId.equals(existingTask.getUserId())) {
            return Optional.empty();
        }

        if (updatedTask.getDescription() != null &&
                !updatedTask.getDescription().trim().isEmpty()) {

            existingTask.setDescription(
                    updatedTask.getDescription().trim()
            );
        }

        if (updatedTask.getStatus() != null) {
            existingTask.setStatus(updatedTask.getStatus());
        }

        return Optional.of(taskRepository.save(existingTask));
    }

    public boolean deleteTaskById(Long id, Long userId) {

        Optional<Task> taskOptional = taskRepository.findById(id);

        if (taskOptional.isEmpty()) {
            return false;
        }

        Task task = taskOptional.get();

        if (!userId.equals(task.getUserId())) {
            return false;
        }

        taskRepository.deleteById(id);

        return true;
    }

}
