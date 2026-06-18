package com.taskmanager.mapper;

import com.taskmanager.dto.response.LogResponse;
import com.taskmanager.entity.HabitLog;

public class LogMapper {

    private LogMapper() {}

    public static LogResponse toResponse(HabitLog log) {
        return new LogResponse(
                log.getId(),
                log.getHabit().getId(),
                log.getCompletedDate(),
                log.getNote(),
                log.getCreatedAt()
        );
    }
}
