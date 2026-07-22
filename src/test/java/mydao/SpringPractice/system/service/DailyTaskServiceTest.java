package mydao.SpringPractice.system.service;

import mydao.SpringPractice.system.common.ActionType;
import mydao.SpringPractice.system.common.TaskStatus;
import mydao.SpringPractice.system.common.TaskType;
import mydao.SpringPractice.system.entity.CurrTask;
import mydao.SpringPractice.system.entity.CurrTime;
import mydao.SpringPractice.system.entity.DailyTask;
import mydao.SpringPractice.system.repository.CurrTaskRepository;
import mydao.SpringPractice.system.repository.DailyTaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DailyTaskServiceTest {

    @Mock
    private CurrTaskRepository currTaskRepository;

    @Mock
    private DailyTaskRepository dailyTaskRepository;

    @InjectMocks
    private DailyTaskService dailyTaskService;

    @Test
    void generate_UserWeeklyTaskMatchingMonday_CreatesSnapshotDailyTask() {
        LocalDate monday = LocalDate.of(2026, 6, 8);
        CurrTask currTask = new CurrTask("Clean kitchen", "Deep clean", 1L, TaskType.WEEKLY, TaskStatus.READY, 3);
        currTask.setTaskId(10L);
        CurrTime currTime = new CurrTime(currTask, null, TaskStatus.READY, ActionType.MONDAY);
        currTime.setTimesId(20L);
        currTask.replaceCurrTimes(List.of(currTime));

        when(currTaskRepository.findByUserIdAndStatus(1L, TaskStatus.READY)).thenReturn(List.of(currTask));
        when(dailyTaskRepository.existsByUserIdAndTaskIdAndTimesIdAndTaskDate(1L, 10L, 20L, monday)).thenReturn(false);
        when(dailyTaskRepository.save(any(DailyTask.class))).thenAnswer(invocation -> invocation.getArgument(0));

        List<DailyTask> result = dailyTaskService.generate(1L, monday);

        ArgumentCaptor<DailyTask> captor = ArgumentCaptor.forClass(DailyTask.class);
        verify(dailyTaskRepository).save(captor.capture());
        DailyTask saved = captor.getValue();
        assertThat(result).hasSize(1);
        assertThat(saved.getTitle()).isEqualTo("Clean kitchen");
        assertThat(saved.getDescription()).isEqualTo("Deep clean");
        assertThat(saved.getType()).isEqualTo(TaskType.WEEKLY);
        assertThat(saved.getTaskDate()).isEqualTo(monday);
    }

    @Test
    void generate_DailyTaskAlreadyExists_DoesNotCreateDuplicate() {
        LocalDate monday = LocalDate.of(2026, 6, 8);
        CurrTask currTask = new CurrTask("Clean kitchen", "Deep clean", 1L, TaskType.WEEKLY, TaskStatus.READY, 3);
        currTask.setTaskId(10L);
        CurrTime currTime = new CurrTime(currTask, null, TaskStatus.READY, ActionType.MONDAY);
        currTime.setTimesId(20L);
        currTask.replaceCurrTimes(List.of(currTime));

        when(currTaskRepository.findByUserIdAndStatus(1L, TaskStatus.READY)).thenReturn(List.of(currTask));
        when(dailyTaskRepository.existsByUserIdAndTaskIdAndTimesIdAndTaskDate(1L, 10L, 20L, monday)).thenReturn(true);

        List<DailyTask> result = dailyTaskService.generate(1L, monday);

        verify(dailyTaskRepository, never()).save(any(DailyTask.class));
        assertThat(result).isEmpty();
    }
}
