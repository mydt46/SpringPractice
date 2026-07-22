package mydao.SpringPractice.web;

import jakarta.validation.Valid;
import mydao.SpringPractice.system.entity.DailyTask;
import mydao.SpringPractice.system.service.DailyTaskService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/daily-tasks")
public class DailyTaskController {

    private final DailyTaskService dailyTaskService;

    public DailyTaskController(DailyTaskService dailyTaskService) {
        this.dailyTaskService = dailyTaskService;
    }

    @PostMapping("/generate")
    public ResponseEntity<List<DailyTaskResponse>> generate(@RequestBody @Valid DailyTaskGenerateRequest request) {
        List<DailyTaskResponse> response = dailyTaskService.generate(request.userId(), request.taskDate()).stream()
                .map(DailyTaskResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<DailyTaskResponse>> findByUserAndDate(
            @RequestParam("userId") Long userId,
            @RequestParam(value = "taskDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate taskDate) {

        List<DailyTaskResponse> response = dailyTaskService.findByUserAndDate(userId, taskDate).stream()
                .map(DailyTaskResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{dailyTaskId}/status")
    public ResponseEntity<DailyTaskResponse> updateStatus(
            @PathVariable Long dailyTaskId,
            @RequestBody @Valid DailyTaskStatusRequest request) {

        DailyTask dailyTask = dailyTaskService.updateStatus(dailyTaskId, request.status());
        return ResponseEntity.ok(DailyTaskResponse.from(dailyTask));
    }
}
