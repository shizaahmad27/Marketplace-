package no.ntnu.aganBackend.controller.item.operations;

  import io.swagger.v3.oas.annotations.Operation;
  import io.swagger.v3.oas.annotations.responses.ApiResponse;
  import io.swagger.v3.oas.annotations.responses.ApiResponses;
  import io.swagger.v3.oas.annotations.tags.Tag;
  import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
  import no.ntnu.aganBackend.service.item.operations.ReservedItemService;
  import org.slf4j.Logger;
  import org.slf4j.LoggerFactory;
  import org.springframework.http.ResponseEntity;
  import org.springframework.web.bind.annotation.*;


  @Tag(name = "Reservations", description = "Endpoints for managing item reservations")
  @RestController
  @RequestMapping("/api/reserve")
  public class ReservedItemController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ReservedItemController.class);

    private final ReservedItemService reservedItemService;

    public ReservedItemController(ReservedItemService reservedItemService) {
      this.reservedItemService = reservedItemService;
    }

    @Operation(summary = "Reserve an item", description = "Reserves an item for a user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Item reserved successfully"),
        @ApiResponse(responseCode = "400", description = "Failed to reserve item"),
        @ApiResponse(responseCode = "404", description = "Item or user not found")
    })
    @PostMapping("/{id}")
    public ResponseEntity<String> reserveItem(@PathVariable("id") Long id,
                                             @RequestParam("userId") Long userId) throws NotFoundException {
      LOGGER.info("Reserving item with ID: {} for user ID: {}", id, userId);
      boolean success = reservedItemService.reserveItem(id, userId);
      if (success) {
        return ResponseEntity.ok("Item reserved successfully");
      }
      LOGGER.error("Failed to reserve item with ID: {} for user ID: {}", id, userId);
      return ResponseEntity.badRequest().body("Failed to reserve item");
    }

    @Operation(summary = "Cancel a reservation", description = "Cancels a reservation and makes the item available again")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reservation canceled successfully"),
        @ApiResponse(responseCode = "400", description = "Failed to cancel reservation")
    })
    @PostMapping("/{id}/cancelReservation")
    public ResponseEntity<String> cancelReservation(@PathVariable("id") Long id) {
      LOGGER.info("Canceling reservation for item with ID: {}", id);
      boolean success = reservedItemService.cancelReservation(id);
      if (success) {
        return ResponseEntity.ok("Reservation canceled successfully");
      }
      LOGGER.error("Failed to cancel reservation for item with ID: {}", id);
      return ResponseEntity.badRequest().body("Failed to cancel reservation");
    }
  }