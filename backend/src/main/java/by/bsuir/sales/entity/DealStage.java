package by.bsuir.sales.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "deal_stages")
@Getter
@Setter
public class DealStage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    @Column(name = "is_final", nullable = false)
    private Boolean isFinal = false;

    @Column(name = "is_success", nullable = false)
    private Boolean isSuccess = false;
}