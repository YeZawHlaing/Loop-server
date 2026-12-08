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

    // Flexible list of uploaded image URLs/keys in addition to img1..img5
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "image_server_urls", joinColumns = @JoinColumn(name = "image_server_id"))
    @Column(name = "image_url", nullable = false)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<String> imageUrls = new ArrayList<>();

    // User who uploaded the images (regular user on post or page admin on product)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by_user_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User uploadedBy;
}