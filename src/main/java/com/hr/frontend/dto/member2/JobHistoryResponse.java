package com.hr.frontend.dto.member2;

import java.time.LocalDate;

public record JobHistoryResponse(
        long srNo,
        LocalDate startDate,
        LocalDate endDate,
        String jobTitle,
        String departmentName) {
}
