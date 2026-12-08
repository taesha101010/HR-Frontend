
package com.hr.frontend.dto;

import java.util.List;

public record EmployeeManagerPageResponse(

        List<EmployeeManagerResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last

) {
}
