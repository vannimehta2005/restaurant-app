package com.restaurant.restaurantmanagement.Service;

import com.restaurant.restaurantmanagement.DTO.table.CreateTableDto;
import com.restaurant.restaurantmanagement.DTO.table.TableResponseDto;
import com.restaurant.restaurantmanagement.DTO.table.UpdateTableDto;
import com.restaurant.restaurantmanagement.DTO.table.UpdateTableStatusDto;
import com.restaurant.restaurantmanagement.Exceptions.BadRequestException;
import com.restaurant.restaurantmanagement.Exceptions.ConflictException;
import com.restaurant.restaurantmanagement.Exceptions.NotFoundException;
import com.restaurant.restaurantmanagement.Mapper.DtoMapper;
import com.restaurant.restaurantmanagement.Model.DiningTable;
import com.restaurant.restaurantmanagement.Repo.IDiningTableRepo;
import com.restaurant.restaurantmanagement.Repo.IOrderRepo;
import com.restaurant.restaurantmanagement.Util.AppConstants.OrderStatus;
import com.restaurant.restaurantmanagement.Util.AppConstants.PaymentStatus;
import com.restaurant.restaurantmanagement.Util.AppConstants.TableStatus;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class DiningTableService {

    private static final Set<String> ALL_STATUSES =
            Set.of(TableStatus.AVAILABLE, TableStatus.OCCUPIED, TableStatus.RESERVED);

    // An order in one of these statuses is still being worked on.
    private static final List<String> RUNNING_ORDER_STATUSES =
            List.of(OrderStatus.PLACED, OrderStatus.ACCEPTED, OrderStatus.PREPARING, OrderStatus.READY);

    private final IDiningTableRepo tableRepo;
    private final IOrderRepo orderRepo;

    public DiningTableService(IDiningTableRepo tableRepo, IOrderRepo orderRepo) {
        this.tableRepo = tableRepo;
        this.orderRepo = orderRepo;
    }

    @Transactional
    public TableResponseDto createTable(CreateTableDto dto) {
        String tableNumber = dto.tableNumber.trim();
        if (tableRepo.existsByTableNumber(tableNumber)) {
            throw new ConflictException("Table number " + tableNumber + " already exists");
        }
        DiningTable table = new DiningTable();
        table.tableNumber = tableNumber;
        table.capacity = dto.capacity;
        table.tableStatus = TableStatus.AVAILABLE;
        table.createdAt = LocalDateTime.now();
        return DtoMapper.toTableDto(tableRepo.save(table));
    }

    @Transactional(readOnly = true)
    public List<TableResponseDto> listTables(String status) {
        if (status != null && !ALL_STATUSES.contains(status)) {
            throw new BadRequestException("status must be AVAILABLE, OCCUPIED or RESERVED");
        }
        List<DiningTable> tables = tableRepo.findAll(Sort.by("tableNumber"));
        return tables.stream()
                .filter(table -> status == null || status.equals(table.tableStatus))
                .map(DtoMapper::toTableDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TableResponseDto getTable(Long id) {
        return DtoMapper.toTableDto(findTable(id));
    }

    @Transactional
    public TableResponseDto updateTable(Long id, UpdateTableDto dto) {
        DiningTable table = findTable(id);
        String tableNumber = dto.tableNumber.trim();
        if (tableRepo.existsByTableNumberAndTableIdNot(tableNumber, id)) {
            throw new ConflictException("Table number " + tableNumber + " already exists");
        }
        table.tableNumber = tableNumber;
        table.capacity = dto.capacity;
        return DtoMapper.toTableDto(tableRepo.save(table));
    }

    @Transactional
    public TableResponseDto updateStatus(Long id, UpdateTableStatusDto dto) {
        DiningTable table = tableRepo.findWithLockByTableId(id)
                .orElseThrow(() -> new NotFoundException("Dining table not found with id " + id));

        // A table with running orders must stay OCCUPIED. (Orders free it themselves when done.)
        if (!TableStatus.OCCUPIED.equals(dto.tableStatus) && hasOpenOrders(id)) {
            throw new ConflictException("Table " + table.tableNumber
                    + " still has open orders, so it cannot be set to " + dto.tableStatus);
        }
        table.tableStatus = dto.tableStatus;
        return DtoMapper.toTableDto(tableRepo.save(table));
    }

    @Transactional
    public void deleteTable(Long id) {
        DiningTable table = findTable(id);
        if (orderRepo.existsByDiningTable_TableId(id)) {
            throw new ConflictException("Table " + table.tableNumber
                    + " has order history and cannot be deleted");
        }
        tableRepo.delete(table);
    }

    /**
     * True when the table still has an order that is being prepared or served, or an order that
     * was served but is not fully paid yet.
     */
    @Transactional(readOnly = true)
    public boolean hasOpenOrders(Long tableId) {
        return orderRepo.existsByDiningTable_TableIdAndOrderStatusIn(tableId, RUNNING_ORDER_STATUSES)
                || orderRepo.existsByDiningTable_TableIdAndOrderStatusAndPaymentStatusNot(
                tableId, OrderStatus.SERVED, PaymentStatus.PAID);
    }

    /**
     * Called when an order is cancelled or fully paid: the table becomes AVAILABLE again,
     * but only if no other order at that table is still open.
     */
    @Transactional
    public void releaseTableIfFree(Long tableId) {
        DiningTable table = tableRepo.findWithLockByTableId(tableId).orElse(null);
        if (table == null) {
            return;
        }
        if (TableStatus.OCCUPIED.equals(table.tableStatus) && !hasOpenOrders(tableId)) {
            table.tableStatus = TableStatus.AVAILABLE;
            tableRepo.save(table);
        }
    }

    private DiningTable findTable(Long id) {
        return tableRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Dining table not found with id " + id));
    }
}
