package br.com.audiopulse.exception.response;

import java.io.Serializable;
import java.time.LocalDateTime;

public record ExceptionResponse(String title,
                                String message,
                                Integer status,
                                LocalDateTime timestamp
) implements Serializable { }
