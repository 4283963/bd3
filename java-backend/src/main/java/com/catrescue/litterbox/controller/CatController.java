package com.catrescue.litterbox.controller;

import com.catrescue.litterbox.entity.Cat;
import com.catrescue.litterbox.service.CatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cats")
public class CatController {

    private static final Logger log = LoggerFactory.getLogger(CatController.class);

    private final CatService catService;

    public CatController(CatService catService) {
        this.catService = catService;
    }

    @GetMapping
    public ResponseEntity<List<Cat>> getAllCats() {
        return ResponseEntity.ok(catService.getAllCats());
    }

    @GetMapping("/{chipId}")
    public ResponseEntity<Cat> getCatByChipId(@PathVariable String chipId) {
        return catService.getCatByChipId(chipId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Cat> createCat(@RequestBody Cat cat) {
        return ResponseEntity.ok(catService.saveCat(cat));
    }

    @PutMapping("/{chipId}/health-status")
    public ResponseEntity<Cat> updateHealthStatus(
            @PathVariable String chipId,
            @RequestParam String status) {
        return ResponseEntity.ok(catService.updateCatHealthStatus(chipId, status));
    }

    @DeleteMapping("/{chipId}")
    public ResponseEntity<Void> deleteCat(@PathVariable String chipId) {
        catService.deleteCat(chipId);
        return ResponseEntity.noContent().build();
    }
}
