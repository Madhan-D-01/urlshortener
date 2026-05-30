package com.example.urlshortener.entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "click_analytics")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClickAnalytics {
	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(name = "browser", length = 100)
	    private String browser;

	    @Column(name = "device", length = 100)
	    private String device;

	    @Column(name = "clicked_at")
	    private LocalDateTime clickedAt;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "url_mapping_id", nullable = false)
	    private UrlMapping urlMapping;

	    @PrePersist
	    public void prePersist() {
	        this.clickedAt = LocalDateTime.now();
	    }
	
}
