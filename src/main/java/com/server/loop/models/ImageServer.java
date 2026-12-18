package com.server.loop.models;

import java.util.ArrayList;
import java.util.List;

import com.server.loop.common.entity.MasterData;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "image_server")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode(callSuper = true)
public class ImageServer extends MasterData {

    @Column(name = "storage_bucket", length = 100)
    private String storageBucket;

    @Column(name = "img1")
    private String image1;

    @Column(name = "img2")
    private String image2;

    @Column(name = "img3")
    private String image3;

    @Column(name = "img4")
    private String image4;

    @Column(name = "img5")
    private String image5;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "image_server_urls", joinColumns = @JoinColumn(name = "image_server_id"))
    @Column(name = "image_url", nullable = false)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<String> imageUrls = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by_user_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User uploadedBy;

    @PrePersist
    @PreUpdate
    public void syncSlotColumns() {
        List<String> urls = imageUrls != null ? imageUrls : List.of();
        this.image1 = urls.size() > 0 ? urls.get(0) : null;
        this.image2 = urls.size() > 1 ? urls.get(1) : null;
        this.image3 = urls.size() > 2 ? urls.get(2) : null;
        this.image4 = urls.size() > 3 ? urls.get(3) : null;
        this.image5 = urls.size() > 4 ? urls.get(4) : null;
    }
}