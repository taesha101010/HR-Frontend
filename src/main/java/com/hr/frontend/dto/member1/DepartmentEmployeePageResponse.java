package com.hr.frontend.dto.member1;

import java.util.List;

public record DepartmentEmployeePageResponse(

        List<DepartmentEmployeeResponse> content,

        int currentPage,

        int totalPages,

        long totalElements,

        int pageSize,

        boolean first,

        boolean last

) {
}
