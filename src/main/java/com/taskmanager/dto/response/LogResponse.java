package com.taskmanager.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LogResponse(

    Long id,
    Long habitId,
    LocalDate completedDate,
    String note,
    LocalDateTime createdAt

) {}
