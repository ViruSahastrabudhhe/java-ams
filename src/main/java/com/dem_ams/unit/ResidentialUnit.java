package com.dem_ams.unit;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name="residential_units")
@DiscriminatorValue("RESIDENTIAL")
@NoArgsConstructor
@SQLDelete(sql = "UPDATE residential_units SET deleted_at = NOW() WHERE id = ?")
public class ResidentialUnit extends Unit {
    @Id
    @Getter
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter
    @Setter
    private String unitNumber;
    @Getter
    @Setter
    private Integer floor;
    @Getter
    @Setter
    private Integer bedroomQuantity;
    @Getter
    @Setter
    private Integer bathroomQuantity;
}
