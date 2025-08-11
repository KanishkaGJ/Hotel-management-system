package org.example.hotelms.controllers;

import org.example.hotelms.dto.RoomDto;
import org.example.hotelms.models.Room;
import org.example.hotelms.service.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService service;

    public RoomController(RoomService service) {
        this.service = service;
    }

    @GetMapping
    public List<Room> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Room> get(@PathVariable String id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Room> create(@Validated @RequestBody RoomDto dto) {
        Room r = toEntity(dto);
        service.save(r);
        return ResponseEntity.created(URI.create("/api/rooms/" + r.getId())).body(r);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Room> update(@PathVariable String id, @Validated @RequestBody RoomDto dto) {
        dto.setId(id); // enforce path id
        Room r = toEntity(dto);
        service.save(r);
        return ResponseEntity.ok(r);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private static Room toEntity(RoomDto dto) {
        Room r = new Room();
        r.setId(dto.getId());
        r.setTypeId(dto.getTypeId());
        r.setCapacity(dto.getCapacity());
        r.setBaseRate(dto.getBaseRate());
        r.setActive(dto.getActive() != null ? dto.getActive() : Boolean.TRUE);
        return r;
    }
}
