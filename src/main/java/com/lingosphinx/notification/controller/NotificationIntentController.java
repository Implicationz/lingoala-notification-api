package com.lingosphinx.notification.controller;

import com.lingosphinx.notification.dto.NotificationIntentDto;
import com.lingosphinx.notification.service.CreateResult;
import com.lingosphinx.notification.service.NotificationIntentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notification-intent")
@RequiredArgsConstructor
@Tag(name = "NotificationIntent API")
public class NotificationIntentController {

    private final NotificationIntentService intentService;

    @PostMapping
    public ResponseEntity<NotificationIntentDto> create(
            @RequestBody @Valid NotificationIntentDto dto) {
        CreateResult<NotificationIntentDto> result = intentService.findOrCreate(dto);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(result.value());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationIntentDto> readById(@PathVariable Long id) {
        return ResponseEntity.ok(intentService.readById(id));
    }

    @GetMapping
    public ResponseEntity<List<NotificationIntentDto>> readAll() {
        return ResponseEntity.ok(intentService.readAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotificationIntentDto> update(
            @PathVariable Long id, @RequestBody @Valid NotificationIntentDto dto) {
        return ResponseEntity.ok(intentService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        intentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
