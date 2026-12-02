package com.restaurant.restaurantmanagement.Controller;

import com.restaurant.restaurantmanagement.DTO.common.MessageResponseDto;
import com.restaurant.restaurantmanagement.DTO.table.CreateTableDto;
import com.restaurant.restaurantmanagement.DTO.table.TableResponseDto;
import com.restaurant.restaurantmanagement.DTO.table.UpdateTableDto;
import com.restaurant.restaurantmanagement.DTO.table.UpdateTableStatusDto;
import com.restaurant.restaurantmanagement.Service.DiningTableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** C. Tables - manager manages, waiters (and managers) can view. */
@RestController
@RequestMapping("/api/tables")
public class DiningTableController {

    private final DiningTableService tableService;

    public DiningTableController(DiningTableService tableService) {
        this.tableService = tableService;
    }

    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    public TableResponseDto create(@Valid @RequestBody CreateTableDto dto) {
        return tableService.createTable(dto);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','WAITER')")
    public List<TableResponseDto> list(@RequestParam(required = false) String status) {
        return tableService.listTables(status);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER','WAITER')")
    public TableResponseDto get(@PathVariable Long id) {
        return tableService.getTable(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public TableResponseDto update(@PathVariable Long id, @Valid @RequestBody UpdateTableDto dto) {
        return tableService.updateTable(id, dto);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public TableResponseDto updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateTableStatusDto dto) {
        return tableService.updateStatus(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public MessageResponseDto delete(@PathVariable Long id) {
        tableService.deleteTable(id);
        return new MessageResponseDto("Table deleted");
    }
}
