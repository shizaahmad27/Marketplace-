package no.ntnu.aganBackend.controller;

import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.service.ArchivedItemService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ArchivedItemController.class)
@WithMockUser
public class ArchivedItemControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private ArchivedItemService archivedItemService;

  @Nested
  @DisplayName("Archive Item Endpoint Tests")
  class ArchiveItemTests {

    @Test
    @DisplayName("Positive: Successfully archives an item")
    public void archiveItemSuccess() throws Exception {
      Long itemId = 1L;
      when(archivedItemService.archiveItem(itemId)).thenReturn(true);

      mockMvc.perform(post("/api/archive/items/{id}", itemId)
                      .with(SecurityMockMvcRequestPostProcessors.csrf()))
              .andExpect(status().isOk())
              .andExpect(content().string("Item archived successfully"));
    }

    @Test
    @DisplayName("Negative: Fails to archive an item")
    public void archiveItemFailure() throws Exception {
      Long itemId = 1L;
      when(archivedItemService.archiveItem(itemId)).thenReturn(false);

      mockMvc.perform(post("/api/archive/items/{id}", itemId)
                      .with(SecurityMockMvcRequestPostProcessors.csrf()))
              .andExpect(status().isBadRequest())
              .andExpect(content().string("Failed to archive item"));
    }
  }

  @Nested
  @DisplayName("Unarchive Item Endpoint Tests")
  class UnarchiveItemTests {

    @Test
    @DisplayName("Positive: Successfully unarchives an item")
    public void unarchiveItemSuccess() throws Exception {
      Long itemId = 1L;
      when(archivedItemService.unarchiveItem(itemId)).thenReturn(true);

      mockMvc.perform(post("/api/archive/items/{id}/restore", itemId)
                      .with(SecurityMockMvcRequestPostProcessors.csrf()))
              .andExpect(status().isOk())
              .andExpect(content().string("Item unarchived successfully"));
    }

    @Test
    @DisplayName("Negative: Fails to unarchive an item")
    public void unarchiveItemFailure() throws Exception {
      Long itemId = 1L;
      when(archivedItemService.unarchiveItem(itemId)).thenReturn(false);

      mockMvc.perform(post("/api/archive/items/{id}/restore", itemId)
                      .with(SecurityMockMvcRequestPostProcessors.csrf()))
              .andExpect(status().isBadRequest())
              .andExpect(content().string("Failed to unarchive item"));
    }
  }

  @Nested
  @DisplayName("Get Archived Items By Seller Endpoint Tests")
  class GetArchivedItemsBySellerTests {

    @Test
    @DisplayName("Positive: Returns list of archived items for seller")
    public void getArchivedItemsBySellerSuccess() throws Exception {
      Long sellerId = 1L;
      // Create dummy items.
      Item item1 = new Item();
      item1.setId(1L);
      Item item2 = new Item();
      item2.setId(2L);
      List<Item> items = Arrays.asList(item1, item2);

      when(archivedItemService.getArchivedItemsBySellerId(sellerId)).thenReturn(items);

      mockMvc.perform(get("/api/archive/items/seller/{sellerId}", sellerId)
                      .contentType(MediaType.APPLICATION_JSON))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$.length()").value(items.size()))
              .andExpect(jsonPath("$[0].id").value(1))
              .andExpect(jsonPath("$[1].id").value(2));
    }
  }

  @Nested
  @DisplayName("Get Archived Item By ID Endpoint Tests")
  class GetArchivedItemByIdTests {

    @Test
    @DisplayName("Positive: Returns archived item when found")
    public void getArchivedItemByIdFound() throws Exception {
      Long itemId = 1L;
      Item item = new Item();
      item.setId(itemId);

      when(archivedItemService.getArchivedItemById(itemId)).thenReturn(item);

      mockMvc.perform(get("/api/archive/items/{id}", itemId)
                      .contentType(MediaType.APPLICATION_JSON))
              .andExpect(status().isOk())
              .andExpect(jsonPath("$.id").value(itemId));
    }

    @Test
    @DisplayName("Negative: Returns 404 when archived item not found")
    public void getArchivedItemByIdNotFound() throws Exception {
      Long itemId = 1L;
      when(archivedItemService.getArchivedItemById(itemId)).thenReturn(null);

      mockMvc.perform(get("/api/archive/items/{id}", itemId)
                      .contentType(MediaType.APPLICATION_JSON))
              .andExpect(status().isNotFound());
    }
  }
}
