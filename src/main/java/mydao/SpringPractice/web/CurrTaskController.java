package mydao.SpringPractice.web;

import jakarta.validation.Valid;
import mydao.SpringPractice.system.common.TaskStatus;
import mydao.SpringPractice.system.entity.CurrTask;
import mydao.SpringPractice.system.entity.CurrTime;
import mydao.SpringPractice.system.service.CurrTaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/curr-tasks")
public class CurrTaskController {

    private final CurrTaskService currTaskService;

    public CurrTaskController(CurrTaskService currTaskService) {
        this.currTaskService = currTaskService;
    }

    @PostMapping
    public ResponseEntity<CurrTaskResponse> create(@RequestBody @Valid CurrTaskRequest request) {
        CurrTask currTask = currTaskService.create(toCurrTask(request));
        return ResponseEntity.ok(CurrTaskResponse.from(currTask));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<CurrTaskResponse> update(@PathVariable Long taskId, @RequestBody @Valid CurrTaskRequest request) {
        CurrTask currTask = currTaskService.update(taskId, toCurrTask(request));
        return ResponseEntity.ok(CurrTaskResponse.from(currTask));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> delete(@PathVariable Long taskId) {
        currTaskService.delete(taskId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<CurrTaskResponse>> findAll(@RequestParam(value = "userId", required = false) Long userId) {
        List<CurrTaskResponse> response = currTaskService.findAll(userId).stream()
                .map(CurrTaskResponse::from)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<CurrTaskResponse> findById(@PathVariable Long taskId) {
        return ResponseEntity.ok(CurrTaskResponse.from(currTaskService.findById(taskId)));
    }

    private CurrTask toCurrTask(CurrTaskRequest request) {
        CurrTask currTask = new CurrTask(
                request.title(),
                request.description(),
                request.userId(),
                request.type(),
                request.status() == null ? TaskStatus.READY : request.status(),
                request.expectedTimes()
        );

        if (request.currTimes() != null) {
            request.currTimes().forEach(currTimeRequest -> currTask.addCurrTime(new CurrTime(
                    currTask,
                    currTimeRequest.expectedDay(),
                    currTimeRequest.status() == null ? TaskStatus.READY : currTimeRequest.status(),
                    currTimeRequest.actionType()
            )));
        }

        return currTask;
    }
}
