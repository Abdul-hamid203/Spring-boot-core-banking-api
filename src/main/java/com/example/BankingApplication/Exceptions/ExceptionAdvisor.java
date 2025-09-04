package com.example.BankingApplication.Exceptions;

import com.example.BankingApplication.Dto.Responses.DefaultResponse;
import com.example.BankingApplication.Exceptions.Runtimes.FileReaderException;
import com.example.BankingApplication.Exceptions.Runtimes.InsufficientFundException;
import com.example.BankingApplication.Exceptions.Runtimes.NotFoundException;
import jakarta.persistence.EntityExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class ExceptionAdvisor {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<?> NotFound(NotFoundException exception){

        DefaultResponse defaultResponse = new DefaultResponse(Instant.now().toString(), exception.getMessage(),null);
        return new ResponseEntity<>(defaultResponse,HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InsufficientFundException.class)
    public ResponseEntity<?> LowCapitalException(InsufficientFundException exception){

        DefaultResponse defaultResponse = new DefaultResponse(Instant.now().toString(), exception.getMessage(),null);
        return new ResponseEntity<>(defaultResponse,HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(FileReaderException.class)
    public ResponseEntity<?> ReaderException(FileReaderException exception){

        DefaultResponse defaultResponse = new DefaultResponse(Instant.now().toString(), exception.getMessage(),null);
        return new ResponseEntity<>(defaultResponse,HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @ExceptionHandler(EntityExistsException.class)
    public ResponseEntity<?> Exists(EntityExistsException exception){

        DefaultResponse defaultResponse = new DefaultResponse(Instant.now().toString(), exception.getMessage(),null);
        return new ResponseEntity<>(defaultResponse,HttpStatus.CONFLICT);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> Runtimes(RuntimeException exception){

        DefaultResponse defaultResponse = new DefaultResponse(Instant.now().toString(), exception.getMessage(),null);
        return new ResponseEntity<>(defaultResponse,HttpStatus.BAD_REQUEST);
    }
}
