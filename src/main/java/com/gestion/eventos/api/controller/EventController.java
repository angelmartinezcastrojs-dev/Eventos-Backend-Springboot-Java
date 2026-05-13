package com.gestion.eventos.api.controller;

// --- IMPORTS ---
// Se importan las capas de Domain (Entidades), DTOs (Data Transfer Objects),
// Mappers (Traducción) y el Service (Lógica de Negocio).
import com.gestion.eventos.api.domain.Event;
import com.gestion.eventos.api.dto.EventRequestDto;
import com.gestion.eventos.api.dto.EventResponseDto;
import com.gestion.eventos.api.mapper.EventMapper;
import com.gestion.eventos.api.service.IEventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @RestController: Define que esta clase es un controlador de Spring donde
 * los métodos devuelven datos (JSON) directamente al cuerpo de la respuesta HTTP.
 *
 * @RequestMapping: Establece la ruta base (URL) para todos los endpoints de este controlador.
 * El uso de "/api/v1/..." es una excelente práctica de versionamiento.
 *
 * @RequiredArgsConstructor: Anotación de Lombok que crea el constructor para los
 * campos finales (final), permitiendo la Inyección de Dependencias por constructor.
 */
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    // Dependencias inyectadas: Se usan interfaces (IEventService) para mantener
    // el bajo acoplamiento, cumpliendo con estándares de calidad como ISO 29110.
    private final IEventService eventService;
    private final EventMapper eventMapper;

    /**
     * @GetMapping: Maneja peticiones HTTP GET para obtener recursos.
     * Propósito: Recuperar la lista completa de eventos.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<List<EventResponseDto>> getAllEvents() {

        List<Event> events = eventService.findAll();
        List<EventResponseDto> responseDtos = eventMapper.toEventResponseDtoList(events);

        return ResponseEntity.ok(responseDtos);
    }

    /**
     * @PostMapping: Maneja peticiones HTTP POST para crear recursos.
     * @RequestBody: Le dice a Spring que el JSON que viene en el cuerpo de la petición
     * debe convertirse automáticamente en un objeto Java (EventRequestDto).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<EventResponseDto> createEvent(@Valid @RequestBody EventRequestDto requestDto){
        // 1. Traducir el DTO de entrada (lo que mandó el usuario) a una Entidad de JPA.
        Event eventToSave = eventMapper.toEntity(requestDto);

        // 2. Pasar la Entidad al Service para que aplique lógica y la guarde en PostgreSQL.
        Event eventSaved = eventService.save(eventToSave);

        // 3. Traducir la Entidad guardada (que ya tiene ID y fechas de sistema) a un DTO de respuesta.
        EventResponseDto responseDto = eventMapper.toResponseDto(eventSaved);

        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<EventResponseDto> getEventById(@PathVariable Long id) {
        Event event = eventService.findById(id);
        EventResponseDto responseDto = eventMapper.toResponseDto(event);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<EventResponseDto> updateEvent(@PathVariable Long id, @Valid @RequestBody EventRequestDto requestDto ){

        Event eventToUpdate = eventService.findById(id);
        eventMapper.updateEventFromDto(requestDto, eventToUpdate);

        Event updateEvent = eventService.save(eventToUpdate);

        return ResponseEntity.ok(eventMapper.toResponseDto(updateEvent));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        eventService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}