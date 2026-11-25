package dev.dafc.tareas.server.controller;

import dev.dafc.api.model.Task;
import dev.dafc.api.model.TaskStatus;
import dev.dafc.api.server.TasksApi;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class TareasController implements TasksApi {
    private final Map<Long, Task> tasks = new LinkedHashMap<>();

    public TareasController() {
        tasks.put(1L, new Task(1L).title("Comprar leche").status(TaskStatus.PENDING));
        tasks.put(2L, new Task(2L).title("Pagar luz").status(TaskStatus.COMPLETED));
    }

    @Override
    public ResponseEntity<Task> createTask(Task task) {
        long nextId = tasks.keySet().stream().mapToLong(Long::longValue).max().orElse(0L) + 1;
        // id es readOnly: se asigna en el constructor generado.
        Task saved = new Task(nextId).title(task.getTitle()).status(task.getStatus());
        tasks.put(nextId, saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @Override
    public ResponseEntity<Void> deleteTask(Long id) {
        return tasks.remove(id) == null
                ? ResponseEntity.status(HttpStatus.NOT_FOUND).build()
                : ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Override
    public ResponseEntity<Task> getTaskById(Long id) {
        Task task = tasks.get(id);
        return task == null
                ? ResponseEntity.status(HttpStatus.NOT_FOUND).build()
                : ResponseEntity.status(HttpStatus.OK).body(task);
    }

    @Override
    public ResponseEntity<List<Task>> getTasks() {
        return ResponseEntity.status(HttpStatus.OK).body(new ArrayList<>(tasks.values()));
    }

    @Override
    public ResponseEntity<Task> updateTask(Long id, Task task) {
        if (!tasks.containsKey(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Task saved = new Task(id).title(task.getTitle()).status(task.getStatus());
        tasks.put(id, saved);
        return ResponseEntity.status(HttpStatus.OK).body(saved);
    }
}
