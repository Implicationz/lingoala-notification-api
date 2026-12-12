package com.lingosphinx.notification.controller;

import com.lingosphinx.notification.dto.NotificationEndpointDto;
import com.lingosphinx.notification.service.CreateResult;
import com.lingosphinx.notification.service.NotificationEndpointService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notification-endpoint")
@RequiredArgsConstructor
@Tag(name = "NotificationEndpoint API")
public class NotificationEndpointController {

    private final NotificationEndpointService endpointService;

    @PostMapping
    public ResponseEntity<NotificationEndpointDto> create(@RequestBody @Valid NotificationEndpointDto dto) {
        CreateResult<NotificationEndpointDto> result = endpointService.findOrCreate(dto);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(result.value());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationEndpointDto> readById(@PathVariable Long id) {
        return ResponseEntity.ok(endpointService.readById(id));
    }

    @GetMapping
    public ResponseEntity<List<NotificationEndpointDto>> readAll() {
        return ResponseEntity.ok(endpointService.readAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotificationEndpointDto> update(
            @PathVariable Long id, @RequestBody @Valid NotificationEndpointDto dto) {
        return ResponseEntity.ok(endpointService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        endpointService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
