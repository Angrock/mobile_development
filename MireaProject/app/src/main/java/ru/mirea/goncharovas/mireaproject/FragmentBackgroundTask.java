package ru.mirea.goncharovas.mireaproject;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.work.*;

import java.util.UUID;

public class FragmentBackgroundTask extends Fragment {

    private static final String UNIQUE_WORK_NAME = "mirea_background_task";
    private static final String KEY_WORK_ID = "work_id"; // для сохранения состояния

    private Button btnStartTask;
    private Button btnCancelTask;
    private ProgressBar progressBar;
    private TextView tvStatus;

    private UUID workId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_background_task, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Инициализация UI-элементов
        btnStartTask = view.findViewById(R.id.btnStartTask);
        btnCancelTask = view.findViewById(R.id.btnCancelTask);
        progressBar = view.findViewById(R.id.progressBar);
        tvStatus = view.findViewById(R.id.tvStatus);

        // Обработчики кнопок
        btnStartTask.setOnClickListener(v -> startBackgroundTask());
        btnCancelTask.setOnClickListener(v -> cancelBackgroundTask());

        // Восстанавливаем workId после поворота экрана
        if (savedInstanceState != null && savedInstanceState.containsKey(KEY_WORK_ID)) {
            workId = UUID.fromString(savedInstanceState.getString(KEY_WORK_ID));
            observeWorkStatus(); // восстанавливаем наблюдение
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (workId != null) {
            outState.putString(KEY_WORK_ID, workId.toString());
        }
    }

    private void startBackgroundTask() {
        // Входные данные для Worker
        Data inputData = new Data.Builder()
                .putString(BackgroundTaskWorker.KEY_INPUT_MESSAGE, "Запуск из Fragment")
                .build();

        // Настраиваем запрос на выполнение
        OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(BackgroundTaskWorker.class)
                .setInputData(inputData)
                .addTag("mirea_task")
                .build();

        workId = workRequest.getId(); // ✅ Сначала присваиваем workId

        // Запускаем с уникальным именем
        WorkManager.getInstance(requireContext())
                .enqueueUniqueWork(
                        UNIQUE_WORK_NAME,
                        ExistingWorkPolicy.KEEP,
                        workRequest
                );

        observeWorkStatus(); // ✅ Теперь вызываем наблюдение, workId не null

        // Обновляем UI
        tvStatus.setText("Статус: Задача запущена...");
        progressBar.setIndeterminate(true);
        btnStartTask.setEnabled(false);
    }

    private void cancelBackgroundTask() {
        if (workId != null) {
            WorkManager.getInstance(requireContext()).cancelWorkById(workId);
            tvStatus.setText("Статус: Отмена...");
        }
    }

    private void observeWorkStatus() {
        if (workId == null) return; // ✅ Защита: не наблюдаем, если workId ещё не задан

        WorkManager.getInstance(requireContext())
                .getWorkInfoByIdLiveData(workId)
                .observe(getViewLifecycleOwner(), new Observer<WorkInfo>() {
                    @Override
                    public void onChanged(@Nullable WorkInfo workInfo) {
                        if (workInfo == null) return;

                        switch (workInfo.getState()) {
                            case ENQUEUED:
                                tvStatus.setText("Статус: В очереди...");
                                break;
                            case RUNNING:
                                tvStatus.setText("Статус: Выполняется...");
                                progressBar.setIndeterminate(true);
                                break;
                            case SUCCEEDED:
                                tvStatus.setText("Статус: ✓ Успешно завершено");
                                progressBar.setIndeterminate(false);
                                progressBar.setProgress(100);
                                btnStartTask.setEnabled(true);

                                String result = workInfo.getOutputData()
                                        .getString(BackgroundTaskWorker.KEY_OUTPUT_RESULT);
                                if (result != null) {
                                    Toast.makeText(requireContext(), result, Toast.LENGTH_SHORT).show();
                                }
                                break;
                            case FAILED:
                                tvStatus.setText("Статус: ✗ Ошибка");
                                progressBar.setIndeterminate(false);
                                btnStartTask.setEnabled(true);
                                break;
                            case CANCELLED:
                                tvStatus.setText("Статус: Отменено");
                                progressBar.setIndeterminate(false);
                                btnStartTask.setEnabled(true);
                                break;
                            case BLOCKED:
                                tvStatus.setText("Статус: Ожидание условий...");
                                break;
                        }
                    }
                });
    }
}