package com.sms.main.shared.util;

import com.sms.main.shared.dto.PageResponse;
import org.springframework.data.domain.Page;

public class PageResponseUtil {

    public static <T> PageResponse<T> fromPage(Page<T> page) {
        PageResponse<T> response = new PageResponse<>();
        response.setContent(page.getContent());
        response.setPageNumber(page.getNumber());
        response.setPageSize(page.getSize());
        response.setTotalElements(page.getTotalElements());
        response.setTotalPages(page.getTotalPages());
        return response;
    }
    
}