package no.ntnu.aganBackend.controller.item.operations;

import io.swagger.v3.oas.annotations.Operation;
import no.ntnu.aganBackend.persistence.exceptions.ItemNotFoundException;
import no.ntnu.aganBackend.service.item.operations.ReservedItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/reserve")
public class ReservedItemController {

  private final ReservedItemService reservedItemService;

  public ReservedItemController(ReservedItemService reservedItemService) {
    this.reservedItemService = reservedItemService;
  }

  @Operation(summary = "Reserve an item", description = "Reserves an item for a user")
  @PostMapping("/{id}")
  public ResponseEntity<String> reserveItem(@PathVariable("id") Long id,
                                            @RequestParam("userId") Long userId) throws ItemNotFoundException {
    boolean success = reservedItemService.reserveItem(id, userId);
    if (success) {
      return ResponseEntity.ok("Item reserved successfully");
    }
    return ResponseEntity.badRequest().body("Failed to reserve item");
  }

  @Operation(summary = "Cancel a reservation", description = "Cancels a reservation and makes the item available again")
  @PostMapping("/{id}/cancelReservation")
  public ResponseEntity<String> cancelReservation(@PathVariable("id") Long id) {
    boolean success = reservedItemService.cancelReservation(id);
    if (success) {
      return ResponseEntity.ok("Reservation canceled successfully");
    }
    return ResponseEntity.badRequest().body("Failed to cancel reservation");
  }
}
