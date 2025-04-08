package no.ntnu.aganBackend.model.entity.content;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import no.ntnu.aganBackend.model.entity.item.Item;

@Setter
@Getter
@Entity
@Table(name = "images")
public class Image {
    @Id
    @Schema(description = "The auto incremented id of the item image")
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Schema(description = "The filename of the image")
    @Column(name = "filename", nullable = false)
    private String filename;

    @Schema(description = "The file type of the image")
    @Column(name = "file_type", nullable = false)
    private String fileType;

    @Schema(description = "The size of the image")
    @Column(name = "size", nullable = false)
    private long size;

    @Schema(description = "The data of the image")
    @Column(name = "data", nullable = false, columnDefinition = "LONGBLOB")
    private byte[] data;

    @Schema(description = "Whether this is the primary image for the item")
    @Column(name = "is_primary", nullable = false)
    private boolean primary = false;

    @Schema(description = "The item the image belongs to")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    public Image() {
    }

    public Image(Long id, String filename, String fileType, long size, byte[] data, boolean primary, Item item) {
        this.id = id;
        this.filename = filename;
        this.fileType = fileType;
        this.size = size;
        this.data = data;
        this.primary = primary;
        this.item = item;
    }
}
