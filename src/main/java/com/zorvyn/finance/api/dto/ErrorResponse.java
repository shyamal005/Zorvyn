package com.zorvyn.finance.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ErrorResponse {
    String message;
    String code;
    Map<String, List<String>> fieldErrors;

    /** When the error happened — handy when screenshots get forwarded around. */
    Instant timestamp;
}
