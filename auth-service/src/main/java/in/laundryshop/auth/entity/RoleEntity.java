package in.laundryshop.auth.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "roles", nullable = false, unique = true, length = 50)
    private String roles; // SUPER_ADMIN, ADMIN, STAFF, DELIVERY_AGENT

    @Column(nullable = false)
    private String description;
}
